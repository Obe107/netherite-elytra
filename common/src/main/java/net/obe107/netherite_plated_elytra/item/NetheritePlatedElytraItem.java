package net.obe107.netherite_plated_elytra.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.obe107.netherite_plated_elytra.Constants;
import net.obe107.netherite_plated_elytra.config.ModConfig;

public class NetheritePlatedElytraItem extends ElytraItem {
    public static final String ITEM_NAME = "netherite_elytra";
    public static final ResourceLocation ARMOR_MODIFIER_ID = Constants.id("netherite_elytra_armor");

    public NetheritePlatedElytraItem(Properties properties) {
        super(properties);
    }

    public static Item.Properties createProperties() {
        Item.Properties properties = new Item.Properties()
                .durability(ModConfig.get().durability)
                .stacksTo(1)
                .fireResistant()
                .rarity(Rarity.EPIC);

        double armor = ModConfig.get().armor;
        if (armor > 0.0) {
            properties.component(DataComponents.ATTRIBUTE_MODIFIERS,
                    ItemAttributeModifiers.builder()
                            .add(Attributes.ARMOR,
                                    new AttributeModifier(ARMOR_MODIFIER_ID, armor, AttributeModifier.Operation.ADD_VALUE),
                                    EquipmentSlotGroup.CHEST)
                            .build());
        }

        return properties;
    }
}
