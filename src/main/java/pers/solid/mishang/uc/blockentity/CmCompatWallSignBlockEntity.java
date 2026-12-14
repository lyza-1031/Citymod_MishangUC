package pers.solid.mishang.uc.blockentity;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.util.math.BlockPos;
import pers.solid.mishang.uc.text.TextContext;
public final class CmCompatWallSignBlockEntity extends WallSignBlockEntity {
  private java.util.UUID editSessionPlayer;
  private long editSessionExpires;
  public void beginEditSession(net.minecraft.server.network.ServerPlayerEntity player) {
    editSessionPlayer = player.getUuid();
    editSessionExpires = player.getServerWorld().getTime() + 12000;
    setEditor(player);
  }
  public boolean ownsEditSession(net.minecraft.server.network.ServerPlayerEntity player) {
    return player.getUuid().equals(editSessionPlayer) && player.getServerWorld().getTime() <= editSessionExpires;
  }
  public void endEditSession() { editSessionPlayer = null; }
  @Override public TextContext createDefaultTextContext() {
    TextContext context = super.createDefaultTextContext();
    var id = net.minecraft.registry.Registries.BLOCK.getId(getCachedState().getBlock());
    if (id != null && "citymod".equals(id.getNamespace()) && "railway_station_sign_big".equals(id.getPath())) {
      context.size = 25.0f;
    }
    if (id != null && "citymod".equals(id.getNamespace()) && "railway_station_sign".equals(id.getPath())) {
      context.offsetY = -5.5f;
    }
    context.offsetZ = com.xbzstudio.cmcompat.CitymodRoadSigns.isRailwayStationSign(getCachedState().getBlock()) ? 9.125f : 1.5f;
    return context;
  }
  public CmCompatWallSignBlockEntity(BlockPos pos, BlockState state) { super(com.xbzstudio.cmcompat.CmCompatBlockEntities.CITYMOD_ROAD_SIGN, pos, state);
    glowing = com.xbzstudio.cmcompat.CitymodRoadSigns.isRailwayStationSign(state.getBlock());
  }
}



