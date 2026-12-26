package net.obe107.netherite_plated_elytra;

import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ElytraItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.obe107.netherite_plated_elytra.client.NetheritePlatedElytraLayer;
import net.obe107.netherite_plated_elytra.compat.CuriosClientCompat;
import net.obe107.netherite_plated_elytra.config.ModConfig;
import net.obe107.netherite_plated_elytra.item.ModItems;

@Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class NetheritePlatedElytraClient {
    private NetheritePlatedElytraClient() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(
                    ModItems.NETHERITE_ELYTRA.get(),
                    new ResourceLocation("broken"),
                    (stack, level, entity, seed) -> ElytraItem.isFlyEnabled(stack) ? 0.0F : 1.0F
            );

            if (ModConfig.get().enableCuriosTrinketsCompat && ModList.get().isLoaded("curios")) {
                CuriosClientCompat.init();
            }
        });
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            if (event.getSkin(skin) instanceof PlayerRenderer playerRenderer) {
                playerRenderer.addLayer(new NetheritePlatedElytraLayer<>(playerRenderer, event.getEntityModels()));
            }
        }
        if (event.getRenderer(EntityType.ARMOR_STAND) instanceof ArmorStandRenderer armorStandRenderer) {
            armorStandRenderer.addLayer(new NetheritePlatedElytraLayer<>(armorStandRenderer, event.getEntityModels()));
        }
    }
}
