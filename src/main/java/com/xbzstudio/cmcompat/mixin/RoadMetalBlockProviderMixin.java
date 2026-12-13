package com.xbzstudio.cmcompat.mixin;
import com.xbzstudio.citymod.block.genericblocks.GenericMetalBlock;
import com.xbzstudio.cmcompat.CitymodRoadSigns;
import net.minecraft.block.BlockState; import net.minecraft.block.entity.BlockEntity; import net.minecraft.block.BlockEntityProvider; import net.minecraft.util.math.BlockPos; import org.spongepowered.asm.mixin.Mixin; import pers.solid.mishang.uc.blockentity.CmCompatWallSignBlockEntity;
@Mixin(GenericMetalBlock.class) public abstract class RoadMetalBlockProviderMixin implements BlockEntityProvider { public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return CitymodRoadSigns.isEditable((GenericMetalBlock)(Object)this) ? new CmCompatWallSignBlockEntity(p,s) : null; } }
