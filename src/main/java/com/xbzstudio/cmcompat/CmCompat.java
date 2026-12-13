package com.xbzstudio.cmcompat;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pers.solid.mishang.uc.blockentity.CmCompatWallSignBlockEntity;

/** Compatibility bootstrap: lets Mishang Urban Construction edit Citymod road signs. */
public final class CmCompat implements ModInitializer {
    public static final String MOD_ID = "cmcompat";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Identifier EDIT_SIGN_PACKET = new Identifier("mishanguc", "edit_sign");
    public static final Identifier REQUEST_EDIT_PACKET = new Identifier(MOD_ID, "request_edit");

    @Override public void onInitialize() {
        CmCompatBlockEntities.init();

        ServerPlayNetworking.registerGlobalReceiver(REQUEST_EDIT_PACKET, (server, player, handler, buf, responseSender) -> {
            // The handler runs on the netty thread: never trust the payload length, and hop to the server thread
            // before touching the world.
            if (buf.readableBytes() < 8) return;
            BlockPos pos = buf.readBlockPos();
            server.execute(() -> openEditor(player, pos));
        });
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
            BlockPos pos = hitResult.getBlockPos();
            if (!CitymodRoadSigns.isEditable(world.getBlockState(pos).getBlock())) return ActionResult.PASS;

            if (world.isClient) {
                PacketByteBuf buf = PacketByteBufs.create(); buf.writeBlockPos(pos);
                net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(REQUEST_EDIT_PACKET, buf);
                return ActionResult.SUCCESS;
            }
            if (player instanceof ServerPlayerEntity server) openEditor(server, pos);
            return ActionResult.SUCCESS;
        });

        LOGGER.info("MishangUC detected; Citymod 2.5.0 sign compatibility enabled.");
    }

    private static void openEditor(ServerPlayerEntity player, BlockPos pos) {
        var world = player.getServerWorld();
        if (world == null || player.isSpectator() || !player.canModifyBlocks()
                || player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) > 64
                || !world.isChunkLoaded(pos)
                || !CitymodRoadSigns.isEditable(world.getBlockState(pos).getBlock())) return;
        // IMMEDIATE uses the vanilla BlockEntityProvider path, also for existing signs in old saves.
        var entity = world.getWorldChunk(pos).getBlockEntity(pos,
                net.minecraft.world.chunk.WorldChunk.CreationType.IMMEDIATE);
        if (!(entity instanceof CmCompatWallSignBlockEntity sign)) return;
        sign.checkEditorValidity();
        if (sign.waxed || (sign.getEditor() != null && sign.getEditor() != player)) return;
        sign.setEditor(player);
        // Ensure the client has this metal/sign block's text entity before MishangUC opens its screen.
        var update = sign.toUpdatePacket();
        if (update != null) player.networkHandler.sendPacket(update);
        PacketByteBuf out = PacketByteBufs.create();
        out.writeBlockPos(pos);
        ServerPlayNetworking.send(player, EDIT_SIGN_PACKET, out);
    }
}
