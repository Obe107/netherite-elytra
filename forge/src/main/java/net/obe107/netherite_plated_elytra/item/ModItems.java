package net.obe107.netherite_plated_elytra.item;

import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.obe107.netherite_plated_elytra.Constants;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Constants.MOD_ID);

    public static final RegistryObject<NetheritePlatedElytraItem> NETHERITE_ELYTRA = ITEMS.register(
            NetheritePlatedElytraItem.ITEM_NAME,
            () -> new NetheritePlatedElytraItem(NetheritePlatedElytraItem.createProperties())
    );

    private ModItems() {
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
