package com.xbzstudio.cmcompat;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import java.util.List;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class AutoSigns {
  private static final String[] COLORS = {"green", "blue", "yellow", "orange", "brown", "white"};
  private static final int VARIANTS = 3;
  public static final AutoSignBlock[] BLOCKS = new AutoSignBlock[COLORS.length * VARIANTS];
  public static final Item TEXT_EDIT_TOOL = new Item(new Item.Settings().maxCount(1)) {
    @Override
    public void appendTooltip(ItemStack stack, World world, List<Text> tooltip, TooltipContext context) {
      tooltip.add(Text.translatable("tooltip.cmcompat.text_edit_tool").formatted(Formatting.GRAY));
    }
  };
  private static boolean initialized;

  public static void init() {
    if (initialized) return;
    initialized = true;
    Registry.register(Registries.ITEM, Ids.of(CmCompat.MOD_ID, "text_edit_tool"), TEXT_EDIT_TOOL);
    int index = 0;
    for (String color : COLORS) {
      for (int variant = 1; variant <= VARIANTS; variant++) {
        var id = Ids.of(CmCompat.MOD_ID, "autosign_" + color + variant);
        var block = new AutoSignBlock(AbstractBlock.Settings.create().strength(1).nonOpaque());
        BLOCKS[index++] = Registry.register(Registries.BLOCK, id, block);
        Registry.register(Registries.ITEM, id, new BlockItem(block, new Item.Settings()));
      }
    }
    ItemGroupEvents.modifyEntriesEvent(RegistryKey.of(RegistryKeys.ITEM_GROUP, Ids.of("citymod", "other")))
        .register(entries -> entries.add(TEXT_EDIT_TOOL));
    ItemGroupEvents.modifyEntriesEvent(RegistryKey.of(RegistryKeys.ITEM_GROUP, Ids.of("citymod", "traffic")))
        .register(entries -> {
          for (Block b : BLOCKS) entries.add(b);
        });
  }
  private AutoSigns() {}
}
