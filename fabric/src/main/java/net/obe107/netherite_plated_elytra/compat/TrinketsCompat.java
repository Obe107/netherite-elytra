package net.obe107.netherite_plated_elytra.compat;

import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.TrinketsApi;
import eu.pb4.trinkets.api.callback.TrinketCallback;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.obe107.netherite_plated_elytra.config.ModConfig;
import net.obe107.netherite_plated_elytra.item.ModItems;

import java.util.Optional;
import java.util.function.BiConsumer;

public final class TrinketsCompat {
    private TrinketsCompat() {
    }

    public static void init() {
        TrinketCallback.setCallback(ModItems.NETHERITE_ELYTRA, new TrinketCallback() {
            @Override
            public void forEachTrinketModifier(
                    ItemStack stack,
                    TrinketSlotAccess slot,
                    LivingEntity entity,
                    Identifier id,
                    BiConsumer<Holder<Attribute>, AttributeModifier> consumer
            ) {
                double armor = ModConfig.get().armor;
                if (armor > 0.0) {
                    consumer.accept(Attributes.ARMOR, new AttributeModifier(id, armor, AttributeModifier.Operation.ADD_VALUE));
                }
            }

            @Override
            public Optional<Holder<SoundEvent>> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
                return Optional.of(SoundEvents.ARMOR_EQUIP_ELYTRA);
            }
        });

        if (ModConfig.get().enableVanillaElytraCuriosTrinkets) {
            TrinketCallback.setCallback(Items.ELYTRA, new TrinketCallback() {
                @Override
                public Optional<Holder<SoundEvent>> getEquipSound(ItemStack stack, TrinketSlotAccess slot, LivingEntity entity) {
                    return Optional.of(SoundEvents.ARMOR_EQUIP_ELYTRA);
                }
            });
        }

        AccessoryElytraCompat.register(
                entity -> findUsableTrinket(entity).isPresent(),
                entity -> findUsableTrinket(entity).map(slot -> {
                    TrinketsApi.hurtAndBreakItemStack(slot.get(), 1, entity, slot);
                    return true;
                }).orElse(false)
        );
    }

    private static Optional<TrinketSlotAccess> findUsableTrinket(LivingEntity entity) {
        TrinketAttachment attachment = TrinketsApi.getAttachment(entity);
        if (attachment == null) {
            return Optional.empty();
        }
        return attachment.findFirst(stack -> isSupportedAccessoryElytra(stack) && !stack.nextDamageWillBreak())
                .filter(TrinketSlotAccess::canApplyEffects);
    }

    private static boolean isSupportedAccessoryElytra(ItemStack stack) {
        return stack.is(ModItems.NETHERITE_ELYTRA)
                || (ModConfig.get().enableVanillaElytraCuriosTrinkets && stack.is(Items.ELYTRA));
    }
}
