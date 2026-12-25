package com.xbzstudio.cmcompat;

import com.xbzstudio.citymod.block.shapes.BlockShapes;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.entity.BlockEntity;
import pers.solid.mishang.uc.blockentity.CmCompatWallSignBlockEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import java.util.List;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldAccess;
import net.minecraft.block.ShapeContext;
import net.minecraft.util.shape.VoxelShape;


/** Thin, connectable autosign plate. TILE selects the 0/1 texture variable. */
public class AutoSignBlock extends HorizontalFacingBlock implements BlockEntityProvider {
  public static final IntProperty TILE = IntProperty.of("tile", 1, 20);
  private static final IntProperty CORNERS = IntProperty.of("corners", 0, 15);
  @Override
  public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
    return new CmCompatWallSignBlockEntity(pos, state);
  }

  public AutoSignBlock(Settings settings) { super(settings.nonOpaque()); setDefaultState(getStateManager().getDefaultState().with(FACING, Direction.NORTH).with(TILE, 10)); }
  @Override
  public void appendTooltip(ItemStack stack, BlockView world, List<Text> tooltip, TooltipContext context) {
    tooltip.add(Text.translatable("tooltip.cmcompat.autosign").formatted(Formatting.GRAY));
  }

  @Override protected void appendProperties(StateManager.Builder<Block, BlockState> b) { b.add(FACING, TILE, CORNERS); }
  @Override public BlockState getPlacementState(ItemPlacementContext ctx) { 
    BlockState state = getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    return connectedState(state, ctx.getWorld(), ctx.getBlockPos());
  }
  @Override public VoxelShape getOutlineShape(BlockState s, BlockView w, BlockPos p, ShapeContext c) { return BlockShapes.FREESIGN.get(s.get(FACING)); }
  @Override
  public BlockState getStateForNeighborUpdate(BlockState state, Direction side, BlockState neighbor,
      WorldAccess world, BlockPos pos, BlockPos neighborPos) {
    return connectedState(state, world, pos);
  }

  // Ordinary neighbor updates only reach the four edge neighbors. A diagonal
  // placement/removal can also close/open the notch on an existing plate.
  @Override
  public void prepare(BlockState state, WorldAccess world, BlockPos pos, int flags, int depth) {
    if (depth <= 0) return;
    Direction facing = state.get(FACING);
    BlockState current = world.getBlockState(pos);
    if (current != state && connects(current, facing)) return;
    Direction left = facing.rotateYClockwise();
    for (int x = -1; x <= 1; x += 2) {
      for (int y = -1; y <= 1; y += 2) {
        BlockPos diagonal = pos.offset(left, x).up(y);
        BlockState other = world.getBlockState(diagonal);
        if (connects(other, facing)) {
          Block.replace(other, connectedState(other, world, diagonal), world, diagonal, flags, depth - 1);
        }
      }
    }
  }

  private boolean connects(BlockState neighbor, Direction facing) {
    return neighbor.isOf(this) && neighbor.get(FACING) == facing;
  }

  private BlockState connectedState(BlockState state, BlockView world, BlockPos pos) {
    Direction facing = state.get(FACING);
    Direction viewerLeft = facing.rotateYClockwise();
    BlockPos l = pos.offset(viewerLeft), r = pos.offset(viewerLeft.getOpposite());
    boolean left = connects(world.getBlockState(l), facing);
    boolean right = connects(world.getBlockState(r), facing);
    boolean up = connects(world.getBlockState(pos.up()), facing);
    boolean down = connects(world.getBlockState(pos.down()), facing);
    int corners = 0;
    if (left && up && !connects(world.getBlockState(l.up()), facing)) corners |= 1;
    if (right && up && !connects(world.getBlockState(r.up()), facing)) corners |= 2;
    if (left && down && !connects(world.getBlockState(l.down()), facing)) corners |= 4;
    if (right && down && !connects(world.getBlockState(r.down()), facing)) corners |= 8;
    return state.with(TILE, selectTile(left, right, up, down)).with(CORNERS, corners);
  }

  private static int selectTile(boolean left, boolean right, boolean up, boolean down) {
    // The spreadsheet numbers exposed edges, not the directions of neighbors.
    if (!up && !down && !left && !right) return 10;
    if (!left && !right) return !up ? 18 : !down ? 19 : 20;
    int column = left == right ? 1 : left ? 2 : 0;
    if (!up && !down) return 11 + column;
    int row = !up ? 0 : !down ? 2 : 1;
    return 1 + row * 3 + column;
  }
}
