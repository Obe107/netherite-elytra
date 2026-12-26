package net.obe107.netherite_plated_elytra.item;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.obe107.netherite_plated_elytra.Constants;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Constants.MOD_ID);

    public static final DeferredItem<NetheritePlatedElytraItem> NETHERITE_ELYTRA = ITEMS.register(
            NetheritePlatedElytraItem.ITEM_NAME,
            () -> new NetheritePlatedElytraItem(NetheritePlatedElytraItem.createProperties())
    );

    private ModItems() {
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
