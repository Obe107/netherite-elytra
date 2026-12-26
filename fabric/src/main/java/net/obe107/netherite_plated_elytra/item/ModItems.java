package net.obe107.netherite_plated_elytra.item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class ModItems {
    public static final Item NETHERITE_ELYTRA = Registry.register(
            BuiltInRegistries.ITEM,
            NetheriteElytraProperties.ITEM_KEY,
            new Item(NetheriteElytraProperties.apply(new Item.Properties().setId(NetheriteElytraProperties.ITEM_KEY)))
    );

    private ModItems() {
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.addAfter(Items.ELYTRA, NETHERITE_ELYTRA));
    }
}
