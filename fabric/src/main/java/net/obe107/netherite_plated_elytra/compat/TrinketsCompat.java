package net.obe107.netherite_plated_elytra.compat;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.Trinket;
import dev.emi.trinkets.api.TrinketsApi;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gameevent.GameEvent;
import net.obe107.netherite_plated_elytra.config.ModConfig;
import net.obe107.netherite_plated_elytra.item.ModItems;

import java.util.Optional;
import java.util.UUID;

public final class TrinketsCompat {
    private TrinketsCompat() {
    }

    public static void init() {
        TrinketsApi.registerTrinket(ModItems.NETHERITE_ELYTRA, new Trinket() {
            @Override
            public Multimap<Attribute, AttributeModifier> getModifiers(
                    ItemStack stack,
                    SlotReference slot,
                    LivingEntity entity,
                    UUID uuid
            ) {
                Multimap<Attribute, AttributeModifier> modifiers = LinkedHashMultimap.create();
                modifiers.putAll(Trinket.super.getModifiers(stack, slot, entity, uuid));
                double armor = ModConfig.get().armor;
                if (armor > 0.0) {
                    modifiers.put(Attributes.ARMOR, new AttributeModifier(uuid, "netherite_plated_elytra:armor", armor, AttributeModifier.Operation.ADDITION));
                }
                return modifiers;
            }
        });

        if (ModConfig.get().enableVanillaElytraCuriosTrinkets) {
            TrinketsApi.registerTrinket(Items.ELYTRA, new Trinket() {
            });
        }

        EntityElytraEvents.CUSTOM.register((entity, tickElytra) -> {
            ItemStack chest = entity.getItemBySlot(EquipmentSlot.CHEST);
            if (chest.getItem() instanceof ElytraItem && ElytraItem.isFlyEnabled(chest)) {
                return false;
            }
            return findUsableTrinket(entity).map(tuple -> {
                if (tickElytra && !entity.level().isClientSide) {
                    int nextTick = entity.getFallFlyingTicks() + 1;
                    if (nextTick % 10 == 0) {
                        if (nextTick % 20 == 0) {
                            tuple.getB().hurtAndBreak(
                                    1,
                                    entity,
                                    e -> TrinketsApi.onTrinketBroken(tuple.getB(), tuple.getA(), e)
                            );
                        }
                        entity.gameEvent(GameEvent.ELYTRA_GLIDE);
                    }
                }
                return true;
            }).orElse(false);
        });
    }

    private static Optional<Tuple<SlotReference, ItemStack>> findUsableTrinket(LivingEntity entity) {
        return TrinketsApi.getTrinketComponent(entity)
                .flatMap(component -> component.getEquipped(
                        stack -> isSupportedAccessoryElytra(stack) && ElytraItem.isFlyEnabled(stack)
                ).stream().findFirst());
    }

    private static boolean isSupportedAccessoryElytra(ItemStack stack) {
        return stack.is(ModItems.NETHERITE_ELYTRA)
                || (ModConfig.get().enableVanillaElytraCuriosTrinkets && stack.is(Items.ELYTRA));
    }
}
