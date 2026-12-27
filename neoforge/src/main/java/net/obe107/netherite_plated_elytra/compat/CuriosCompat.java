package net.obe107.netherite_plated_elytra.compat;

import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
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
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.Optional;

public final class CuriosCompat {
    private CuriosCompat() {
    }

    public static void init() {
        CuriosApi.registerCurio(ModItems.NETHERITE_ELYTRA.get(), new ICurioItem() {
            @Override
            public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(
                    SlotContext slotContext,
                    ResourceLocation id,
                    ItemStack stack
            ) {
                Multimap<Holder<Attribute>, AttributeModifier> modifiers = LinkedHashMultimap.create();
                double armor = ModConfig.get().armor;
                if (armor > 0.0) {
                    modifiers.put(Attributes.ARMOR, new AttributeModifier(id, armor, AttributeModifier.Operation.ADD_VALUE));
                }
                return modifiers;
            }

            @Override
            public ICurio.SoundInfo getEquipSound(SlotContext slotContext, ItemStack stack) {
                return new ICurio.SoundInfo(SoundEvents.ARMOR_EQUIP_ELYTRA.value(), 1.0F, 1.0F);
            }
        });

        if (ModConfig.get().enableVanillaElytraCuriosTrinkets) {
            CuriosApi.registerCurio(Items.ELYTRA, new ICurioItem() {
                @Override
                public ICurio.SoundInfo getEquipSound(SlotContext slotContext, ItemStack stack) {
                    return new ICurio.SoundInfo(SoundEvents.ARMOR_EQUIP_ELYTRA.value(), 1.0F, 1.0F);
                }
            });
        }

        AccessoryElytraCompat.register(
                entity -> findUsableCurio(entity).isPresent(),
                entity -> findUsableCurio(entity).map(slotResult -> {
                    if (!entity.level().isClientSide) {
                        int nextTick = entity.getFallFlyingTicks() + 1;
                        if (nextTick % 10 == 0) {
                            if (nextTick % 20 == 0 && entity.level() instanceof ServerLevel serverLevel) {
                                ServerPlayer serverPlayer = entity instanceof ServerPlayer sp ? sp : null;
                                slotResult.stack().hurtAndBreak(
                                        1,
                                        serverLevel,
                                        serverPlayer,
                                        broken -> CuriosApi.broadcastCurioBreakEvent(slotResult.slotContext())
                                );
                            }
                            entity.gameEvent(GameEvent.ELYTRA_GLIDE);
                        }
                    }
                    return true;
                }).orElse(false)
        );
    }

    private static Optional<SlotResult> findUsableCurio(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inventory -> inventory.findFirstCurio(
                        stack -> isSupportedAccessoryElytra(stack) && ElytraItem.isFlyEnabled(stack)
                ));
    }

    private static boolean isSupportedAccessoryElytra(ItemStack stack) {
        return stack.is(ModItems.NETHERITE_ELYTRA.get())
                || (ModConfig.get().enableVanillaElytraCuriosTrinkets && stack.is(Items.ELYTRA));
    }
}
