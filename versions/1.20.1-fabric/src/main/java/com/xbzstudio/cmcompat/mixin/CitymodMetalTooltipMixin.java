package com.xbzstudio.cmcompat.mixin;

import com.xbzstudio.citymod.block.genericblocks.GenericMetalBlock;
import com.xbzstudio.cmcompat.CitymodRoadSigns;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/** Adds a hint to Citymod road sign items telling the player that Mishang Urban Construction can edit them. */
@Mixin(GenericMetalBlock.class)
public abstract class CitymodMetalTooltipMixin {
  @Inject(method = "appendTooltip", at = @At("TAIL"))
  private void cmcompat$appendEditHint(ItemStack stack, BlockView world, List<Text> tooltip, TooltipContext context, CallbackInfo ci) {
    if (CitymodRoadSigns.isEditable((GenericMetalBlock) (Object) this)) {
      tooltip.add(Text.translatable("tooltip.cmcompat.mishanguc"));
    }
  }
}

