package com.xbzstudio.cmcompat;

import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import java.util.Set;

/** Explicit whitelist: only these Citymod road signs participate in compatibility logic. */
public final class CitymodRoadSigns {
  private CitymodRoadSigns() {}

  private static final Set<String> IDS = Set.of(
      "expr_1", "expr_2", "expr_3", "expr_4", "expr_5", "expr_5a", "expr_5b", "expr_5c", "expr_5_d", "expr_5_e", "expr_5_f", "expr_5g",
      "service_area_sign", "overpass_sign", "overpass_sign_2", "overpass_sign_3", "over_pass_sign_4", "over_pass_5",
      "road_1", "road_2", "road_3", "road_4", "road_5", "road_6", "road_8", "road_11", "road_12",
      "expr_sign_large", "expressway_exit_sign", "expr_t_ips", "scenic_spot_sign", "tollgate_sign",
      "sign", "left_sign", "right_sign", "pedestrians", "parking", "noparking_sign",
      "no_honking_sign", "school_sign", "traffic_sign", "traffic_sign_l", "traffic_sign_r",
      "traffic_sign_t", "traffic_sign_1", "traffic_sign_2", "direction_sign",
      "direction_sign_left", "direction_sign_right", "direction_sign_left_straight",
      "direction_sign_right_straight", "direction_sign_left_right", "direction_sign_left_turnoff",
      "direction_signturnoff", "direction_straight_turnoff", "all_direction_sign",
      "free_road_sign", "free_expressway_sign", "roadsign_a", "roadsign_b",
      "yellow_sign_2", "yellow_sign", "white_sign", "white_sign2", "green_sign",
      "orangesign", "orangesign_2", "bluesign", "greensign2", "whitesign3",
      "mediumsign_green", "mediumsign_blue", "mediumsign_white", "mediumsign_yellow", "mediumsign_orange",
      "sign_mini_green", "sign_mini_blue", "sign_mini_white", "sign_mini_yellow", "sign_mini_orange", "sign_mini_red",
      "vehicle_dstance_confirmation_sign", "vehicle_distance_confirmation_sign_b", "vehicle_distance_confirmation_sign_c",
      "speed_limit_sign", "speed_limit_sign_1", "speed_limit_sign_2", "speed_limit_sign_3", "speed_limit_sign_4",
      "speed_limit_sign_5", "speed_limit_sign_6", "speed_limit_sign_7", "speed_limit_sign_8", "speed_limit_sign_9", "speed_limit_sign0",
      "restroom_sign", "rest_room_sign_female", "restroom_sign_third", "restroom_sign_public",
      "blue_shop_sign", "red_shop_sign", "blue_shop_sign_joint", "red_shop_sign_joint",
      "governmentsign", "sign_board", "construction_warning",
      "railway_station_sign", "railway_station_sign_big", "railway_station_sign_big2");

  /** Missing blocks in older Citymod releases are deliberately ignored. */
  public static Block[] existingBlocks() {
    return java.util.stream.Stream.concat(java.util.Arrays.stream(AutoSigns.BLOCKS), IDS.stream().map(path -> Ids.of("citymod", path))
        .filter(Registries.BLOCK::containsId).map(Registries.BLOCK::get)
        .filter(block -> block instanceof com.xbzstudio.citymod.block.genericblocks.GenericSignBlock
            || block instanceof com.xbzstudio.citymod.block.genericblocks.GenericMetalBlock)
        ).toArray(Block[]::new);
  }

  public static boolean isRailwayStationSign(Block block) {
    Identifier id = Registries.BLOCK.getId(block);
    return id != null && "citymod".equals(id.getNamespace()) && Set.of(
        "railway_station_sign", "railway_station_sign_big", "railway_station_sign_big2").contains(id.getPath());
  }

  public static boolean isDoubleSided(Block block) {
    Identifier id = Registries.BLOCK.getId(block);
    if (id == null) return false;
    return "citymod".equals(id.getNamespace()) && Set.of(
        /*"roadsign_a", "roadsign_b",*/ "railway_station_sign",
        "railway_station_sign_big", "railway_station_sign_big2").contains(id.getPath());
  }

  public static boolean isEditable(Block block) {
    if (block instanceof AutoSignBlock) return true;
    Identifier id = Registries.BLOCK.getId(block);
    return id != null && "citymod".equals(id.getNamespace()) && IDS.contains(id.getPath());
  }
}


