package com.xbzstudio.cmcompat;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import pers.solid.mishang.uc.blockentity.CmCompatWallSignBlockEntity;
public final class CmCompatBlockEntities {
  public static final BlockEntityType<CmCompatWallSignBlockEntity> CITYMOD_ROAD_SIGN = Registry.register(
      Registries.BLOCK_ENTITY_TYPE, new Identifier(CmCompat.MOD_ID, "citymod_road_sign"),
      FabricBlockEntityTypeBuilder.create(CmCompatWallSignBlockEntity::new, CitymodRoadSigns.existingBlocks()).build());
  private CmCompatBlockEntities() {}
  public static void init() {}
}

