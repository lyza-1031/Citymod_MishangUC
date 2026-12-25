package com.xbzstudio.cmcompat.mixin;

import com.xbzstudio.cmcompat.AutoSignBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pers.solid.mishang.uc.blockentity.BlockEntityWithText;
import pers.solid.mishang.uc.blockentity.CmCompatWallSignBlockEntity;

/** Respect wax and the editor session; leave MishangUC's own entities unchanged. */
@Mixin(BlockEntityWithText.PacketHandler.class)
public class SignEditPacketMixin {
    @Inject(method = "lambda$receive$0", at = @At("HEAD"), remap = false, cancellable = true)
    private static void cmcompat$validateEdit(ServerPlayerEntity player, BlockPos pos, NbtCompound nbt, CallbackInfo ci) {
        if (!(player.getWorld().getBlockEntity(pos) instanceof CmCompatWallSignBlockEntity sign)) return;
        if (sign.getCachedState().getBlock() instanceof AutoSignBlock) {
            if (!sign.ownsEditSession(player)) {
                ci.cancel();
                return;
            }
            sign.endEditSession();
        }
        if (sign.waxed
                || (sign.getEditor() != null && sign.getEditor() != player) || player.isSpectator()
                || !player.canModifyBlocks()
                || player.squaredDistanceTo(net.minecraft.util.math.Vec3d.ofCenter(pos)) > 64) {
            if (sign.getEditor() == player) sign.setEditor(null);
            ci.cancel();
            return;
        }
        // Keep the editor marker until MishangUC's packet handler processes the save.
        sign.setEditor(player);
    }
}

