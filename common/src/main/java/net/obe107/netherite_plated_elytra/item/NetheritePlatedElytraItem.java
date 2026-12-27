package net.obe107.netherite_plated_elytra.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.obe107.netherite_plated_elytra.config.ModConfig;

import java.util.UUID;

public class NetheritePlatedElytraItem extends ElytraItem {
    public static final String ITEM_NAME = "netherite_elytra";
    private static final UUID ARMOR_MODIFIER_UUID = UUID.fromString("9F3D476D-C118-4544-8365-64846904B48E");

    private final Multimap<Attribute, AttributeModifier> defaultModifiers;

    public NetheritePlatedElytraItem(Properties properties) {
        super(properties);
        double armor = ModConfig.get().armor;
        if (armor > 0.0) {
            ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
            builder.put(
                    Attributes.ARMOR,
                    new AttributeModifier(ARMOR_MODIFIER_UUID, "Armor modifier", armor, AttributeModifier.Operation.ADDITION)
            );
            this.defaultModifiers = builder.build();
        } else {
            this.defaultModifiers = ImmutableMultimap.of();
        }
    }

    public static Item.Properties createProperties() {
        return new Item.Properties()
                .durability(ModConfig.get().durability)
                .fireResistant()
                .rarity(Rarity.EPIC);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.CHEST ? this.defaultModifiers : super.getDefaultAttributeModifiers(slot);
    }
}
