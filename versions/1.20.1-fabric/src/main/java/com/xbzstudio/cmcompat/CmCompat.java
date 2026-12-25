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
        AutoSigns.init();
        CmCompatBlockEntities.init();

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            // Sneaking keeps the normal use action (block placing, sign dyeing, ...) and never opens the editor.
            if (player.isSneaking()) return ActionResult.PASS;
            BlockPos pos = hitResult.getBlockPos();
            var block = world.getBlockState(pos).getBlock();
            if (block instanceof AutoSignBlock) {
                if (!player.getStackInHand(hand).isOf(AutoSigns.TEXT_EDIT_TOOL)) return ActionResult.PASS;
            } else if (hand != Hand.MAIN_HAND || !CitymodRoadSigns.isEditable(block)) {
                return ActionResult.PASS;
            }

            if (world.isClient) {
                // SUCCESS lets Fabric send the vanilla interaction packet. Do not also
                // send a custom request: that would toggle honeycomb twice per click.
                return ActionResult.SUCCESS;
            }
            if (player instanceof ServerPlayerEntity server) openEditor(server, pos);
            return ActionResult.SUCCESS;
        });

        LOGGER.info("MishangUC detected; Citymod 2.5.6 sign compatibility enabled.");
    }

    private static void openEditor(ServerPlayerEntity player, BlockPos pos) {
        var world = player.getServerWorld();
        if (world == null || player.isSpectator() || player.isSneaking() || !player.canModifyBlocks()
                || player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) > 64
                || !world.isChunkLoaded(pos)
                || !CitymodRoadSigns.isEditable(world.getBlockState(pos).getBlock())) return;
        // IMMEDIATE uses the vanilla BlockEntityProvider path, also for existing signs in old saves.
        var entity = world.getWorldChunk(pos).getBlockEntity(pos,
                net.minecraft.world.chunk.WorldChunk.CreationType.IMMEDIATE);
        if (!(entity instanceof CmCompatWallSignBlockEntity sign)) return;
        sign.checkEditorValidity();
        if (!(sign.getCachedState().getBlock() instanceof AutoSignBlock) && SignItemInteractions.apply(player, sign)) return;
        if (sign.getEditor() != null && sign.getEditor() != player) return;
        sign.beginEditSession(player);
        if (sign.isAutoSign() && net.fabricmc.loader.api.FabricLoader.getInstance().isDevelopmentEnvironment()) {
            LOGGER.info("Autosign editor at {}: {} saved line(s), default Z={}", pos, sign.textContexts.size(), sign.createDefaultTextContext().offsetZ);
        }
        // Ensure the client has this metal/sign block's text entity before MishangUC opens its screen.
        var update = sign.toUpdatePacket();
        if (update != null) player.networkHandler.sendPacket(update);
        PacketByteBuf out = PacketByteBufs.create();
        out.writeBlockPos(pos);
        ServerPlayNetworking.send(player, EDIT_SIGN_PACKET, out);
    }
}



