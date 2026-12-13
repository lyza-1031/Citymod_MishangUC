package pers.solid.mishang.uc.blockentity;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;
import pers.solid.mishang.uc.text.TextContext;
public final class CmCompatWallSignBlockEntity extends WallSignBlockEntity {
  @Override public TextContext createDefaultTextContext() {
    TextContext context = super.createDefaultTextContext();
    context.offsetZ = 1.5f;
    return context;
  }
  public CmCompatWallSignBlockEntity(BlockPos pos, BlockState state) { super(com.xbzstudio.cmcompat.CmCompatBlockEntities.CITYMOD_ROAD_SIGN, pos, state); }
}

