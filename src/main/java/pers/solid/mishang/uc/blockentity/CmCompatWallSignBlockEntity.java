package pers.solid.mishang.uc.blockentity;

import com.xbzstudio.cmcompat.CmCompat;
import net.minecraft.block.BlockState;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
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

  public boolean isAutoSign() {
    return isAutoSign(Registries.BLOCK.getId(getCachedState().getBlock()));
  }

  private static boolean isAutoSign(Identifier id) {
    return id != null && CmCompat.MOD_ID.equals(id.getNamespace()) && id.getPath().startsWith("autosign_");
  }

  @Override
  public TextContext createDefaultTextContext() {
    var id = Registries.BLOCK.getId(getCachedState().getBlock());
    TextContext context = super.createDefaultTextContext();
    if (isAutoSign(id)) {
      context.offsetZ = 2.0f;
      String path = id.getPath();
      if (path.startsWith("autosign_white") || path.startsWith("autosign_yellow") || path.startsWith("autosign_orange")) {
        context.color = 0x000000;
      }
      return context;
    }
    if (id != null && "citymod".equals(id.getNamespace())) {
      switch (id.getPath()) {
        case "railway_station_sign_big" -> context.size = 25.0f;
        case "railway_station_sign" -> context.offsetY = -5.5f;
      }
    }
    context.offsetZ = com.xbzstudio.cmcompat.CitymodRoadSigns.isRailwayStationSign(getCachedState().getBlock()) ? 9.125f : 1.5f;
    return context;
  }

  public CmCompatWallSignBlockEntity(BlockPos pos, BlockState state) {
    super(com.xbzstudio.cmcompat.CmCompatBlockEntities.CITYMOD_ROAD_SIGN, pos, state);
    glowing = com.xbzstudio.cmcompat.CitymodRoadSigns.isRailwayStationSign(state.getBlock());
  }
}
