package net.obe107.netherite_plated_elytra.compat;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import dev.emi.trinkets.api.SlotReference;
import dev.emi.trinkets.api.Trinket;
import dev.emi.trinkets.api.TrinketsApi;
import net.fabricmc.fabric.api.entity.event.v1.EntityElytraEvents;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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

public final class TrinketsCompat {
    private TrinketsCompat() {
    }

    public static void init() {
        TrinketsApi.registerTrinket(ModItems.NETHERITE_ELYTRA, new Trinket() {
            @Override
            public Multimap<Holder<Attribute>, AttributeModifier> getModifiers(
                    ItemStack stack,
                    SlotReference slot,
                    LivingEntity entity,
                    ResourceLocation slotIdentifier
            ) {
                Multimap<Holder<Attribute>, AttributeModifier> modifiers = LinkedHashMultimap.create();
                modifiers.putAll(Trinket.super.getModifiers(stack, slot, entity, slotIdentifier));
                double armor = ModConfig.get().armor;
                if (armor > 0.0) {
                    modifiers.put(Attributes.ARMOR, new AttributeModifier(slotIdentifier, armor, AttributeModifier.Operation.ADD_VALUE));
                }
                return modifiers;
            }

            @Override
            public Holder<SoundEvent> getEquipSound(ItemStack stack, SlotReference slot, LivingEntity entity) {
                return SoundEvents.ARMOR_EQUIP_ELYTRA;
            }
        });

        if (ModConfig.get().enableVanillaElytraCuriosTrinkets) {
            TrinketsApi.registerTrinket(Items.ELYTRA, new Trinket() {
                @Override
                public Holder<SoundEvent> getEquipSound(ItemStack stack, SlotReference slot, LivingEntity entity) {
                    return SoundEvents.ARMOR_EQUIP_ELYTRA;
                }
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
                        if (nextTick % 20 == 0 && entity.level() instanceof ServerLevel serverLevel) {
                            ServerPlayer serverPlayer = entity instanceof ServerPlayer sp ? sp : null;
                            tuple.getB().hurtAndBreak(
                                    1,
                                    serverLevel,
                                    serverPlayer,
                                    broken -> TrinketsApi.onTrinketBroken(tuple.getB(), tuple.getA(), entity)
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
