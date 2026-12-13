package com.xbzstudio.cmcompat.mixin;

import com.xbzstudio.cmcompat.CitymodRoadSigns;
import com.xbzstudio.cmcompat.CmCompatBlockEntities;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Resolve our supported signs after all mods have registered their blocks. */
@Mixin(BlockEntityType.class)
public abstract class CompatEntityTypeMixin {
    @Inject(method = "supports", at = @At("HEAD"), cancellable = true)
    private void cmcompat$supports(BlockState state, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this == CmCompatBlockEntities.CITYMOD_ROAD_SIGN) {
            cir.setReturnValue(CitymodRoadSigns.isEditable(state.getBlock()));
        }
    }
}
