package com.xbzstudio.cmcompat;

import net.minecraft.item.GlowInkSacItem;
import net.minecraft.item.Items;
import net.minecraft.item.InkSacItem;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.WorldEvents;
import pers.solid.mishang.uc.blockentity.BlockEntityWithText;
import pers.solid.mishang.uc.blockentity.CmCompatWallSignBlockEntity;

/** The same honeycomb/ink rules as MishangUC WallSignBlock, limited to our entities. */
public final class SignItemInteractions {
    private SignItemInteractions() {}

    public static boolean apply(ServerPlayerEntity player, CmCompatWallSignBlockEntity sign) {
        ItemStack stack = player.getMainHandStack();
        var world = player.getServerWorld();
        var pos = sign.getPos();
        if (stack.isOf(Items.HONEYCOMB)) {
            if (!sign.waxed) {
                sign.waxed = true;
                sign.setEditor(null);
                sign.endEditSession();
                player.sendMessage(BlockEntityWithText.MESSAGE_WAX_ON, true);
                world.syncWorldEvent(null, WorldEvents.BLOCK_WAXED, pos, 0);
                sign.markDirtyAndUpdate();
                if (!player.isCreative()) stack.decrement(1);
                return true;
            } else if (player.isCreative()) {
                sign.waxed = false;
                player.sendMessage(BlockEntityWithText.MESSAGE_WAX_OFF, true);
                world.syncWorldEvent(null, WorldEvents.WAX_REMOVED, pos, 0);
                sign.markDirtyAndUpdate();
                return true;
            }
        }
        if (sign.waxed) {
            world.playSound(null, pos, SoundEvents.BLOCK_SIGN_WAXED_INTERACT_FAIL, SoundCategory.BLOCKS);
            return true;
        }
        boolean enable = stack.isOf(Items.GLOW_INK_SAC);
        boolean disable = stack.isOf(Items.INK_SAC);
        if ((enable && !sign.glowing) || (disable && sign.glowing)) {
            sign.glowing = enable;
            player.sendMessage(enable ? BlockEntityWithText.MESSAGE_GLOW_ON : BlockEntityWithText.MESSAGE_GLOW_OFF, true);
            world.playSound(null, pos, enable ? SoundEvents.ITEM_GLOW_INK_SAC_USE : SoundEvents.ITEM_INK_SAC_USE,
                    SoundCategory.BLOCKS, 1.0f, 1.0f);
            sign.markDirtyAndUpdate();
            if (!player.isCreative()) stack.decrement(1);
            return true;
        }
        // Ink sacs are sign interactions even when the requested state is already active;
        // consume the click so it never falls through to the text editor.
        if (enable || disable) return true;
        return false;
    }
}

