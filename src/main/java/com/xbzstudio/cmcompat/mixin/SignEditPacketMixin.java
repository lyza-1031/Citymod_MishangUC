package com.xbzstudio.cmcompat.mixin;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pers.solid.mishang.uc.blockentity.BlockEntityWithText;

/**
 * MishangUC's finish handler only accepts the packet when the stored editor is the exact same
 * {@link net.minecraft.entity.player.PlayerEntity} instance as the sender, and it clears the editor the
 * moment the first packet arrives. Every rejoin (new PlayerEntity instance) or duplicated finish packet
 * therefore silently drops the edited text. Re-claim the editor as the sender right before the original
 * handler runs, so a finished edit from the player who is actually editing is never thrown away.
 */
@Mixin(BlockEntityWithText.PacketHandler.class)
public class SignEditPacketMixin {
    @Inject(method = "lambda$receive$0", at = @At("HEAD"), remap = false)
    private static void cmcompat$claimEditor(ServerPlayerEntity player, BlockPos pos, NbtCompound nbt, CallbackInfo ci) {
        // Only claim the edit when the sender is actually standing next to the sign and is allowed to modify
        // blocks, otherwise any client could overwrite the text of every sign on the server.
        if (player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) > 64
                || !player.canModifyBlocks()
                || !(player.getWorld().getBlockEntity(pos) instanceof BlockEntityWithText blockEntity)) {
            return;
        }
        blockEntity.setEditor(player);
    }
}
