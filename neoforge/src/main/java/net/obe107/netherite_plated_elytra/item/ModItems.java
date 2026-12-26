package net.obe107.netherite_plated_elytra.item;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.obe107.netherite_plated_elytra.Constants;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Constants.MOD_ID);

    public static final DeferredItem<Item> NETHERITE_ELYTRA = ITEMS.registerItem(
            NetheriteElytraProperties.ITEM_NAME,
            Item::new,
            NetheriteElytraProperties::apply
    );

    private ModItems() {
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
