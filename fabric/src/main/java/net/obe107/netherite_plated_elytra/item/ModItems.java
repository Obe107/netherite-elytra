package net.obe107.netherite_plated_elytra.item;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Items;
import net.obe107.netherite_plated_elytra.Constants;

public final class ModItems {
    public static final FabricNetheritePlatedElytraItem NETHERITE_ELYTRA = Registry.register(
            BuiltInRegistries.ITEM,
            Constants.id(NetheritePlatedElytraItem.ITEM_NAME),
            new FabricNetheritePlatedElytraItem(NetheritePlatedElytraItem.createProperties())
    );

    private ModItems() {
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.addAfter(Items.ELYTRA, NETHERITE_ELYTRA));
    }
}
