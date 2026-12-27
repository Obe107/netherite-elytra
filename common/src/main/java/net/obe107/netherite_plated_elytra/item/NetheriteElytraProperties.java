package net.obe107.netherite_plated_elytra.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.EquipmentAsset;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.obe107.netherite_plated_elytra.Constants;
import net.obe107.netherite_plated_elytra.config.ModConfig;

public final class NetheriteElytraProperties {
    public static final String ITEM_NAME = "netherite_elytra";
    public static final Identifier ITEM_ID = Constants.id(ITEM_NAME);
    public static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, ITEM_ID);
    public static final Identifier ARMOR_MODIFIER_ID = Constants.id("netherite_elytra_armor");
    public static final ResourceKey<EquipmentAsset> EQUIPMENT_ASSET_KEY = ResourceKey.create(EquipmentAssets.ROOT_ID, ITEM_ID);

    private NetheriteElytraProperties() {
    }

    public static Item.Properties apply(Item.Properties properties) {
        Item.Properties configured = properties
                .durability(ModConfig.get().durability)
                .stacksTo(1)
                .rarity(Rarity.EPIC)
                .fireResistant()
                .component(DataComponents.GLIDER, Unit.INSTANCE)
                .component(DataComponents.EQUIPPABLE,
                        Equippable.builder(EquipmentSlot.CHEST)
                                .setEquipSound(SoundEvents.ARMOR_EQUIP_ELYTRA)
                                .setDamageOnHurt(false)
                                .setAsset(EQUIPMENT_ASSET_KEY)
                                .build())
                .repairable(Items.PHANTOM_MEMBRANE);

        double armor = ModConfig.get().armor;
        if (armor > 0.0) {
            configured.component(DataComponents.ATTRIBUTE_MODIFIERS,
                    ItemAttributeModifiers.builder()
                            .add(Attributes.ARMOR,
                                    new AttributeModifier(ARMOR_MODIFIER_ID, armor, AttributeModifier.Operation.ADD_VALUE),
                                    EquipmentSlotGroup.CHEST)
                            .build());
        }

        return configured;
    }
}
