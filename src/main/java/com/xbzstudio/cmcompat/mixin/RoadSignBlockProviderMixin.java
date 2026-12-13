package com.xbzstudio.cmcompat.mixin;
import com.xbzstudio.citymod.block.genericblocks.GenericSignBlock;
import com.xbzstudio.cmcompat.CitymodRoadSigns;
import net.minecraft.block.BlockState; import net.minecraft.block.entity.BlockEntity; import net.minecraft.block.BlockEntityProvider; import net.minecraft.util.math.BlockPos; import org.spongepowered.asm.mixin.Mixin; import pers.solid.mishang.uc.blockentity.CmCompatWallSignBlockEntity;
@Mixin(GenericSignBlock.class) public abstract class RoadSignBlockProviderMixin implements BlockEntityProvider { public BlockEntity createBlockEntity(BlockPos p, BlockState s) { return CitymodRoadSigns.isEditable((GenericSignBlock)(Object)this) ? new CmCompatWallSignBlockEntity(p,s) : null; } }
