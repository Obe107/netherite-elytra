package net.obe107.netherite_plated_elytra.compat;

import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;

public final class AccessoryElytraCompat {
    private static final List<Provider> PROVIDERS = new CopyOnWriteArrayList<>();

    private AccessoryElytraCompat() {
    }

    public static void register(Predicate<LivingEntity> hasUsableGlider, Predicate<LivingEntity> damageGlider) {
        PROVIDERS.add(new Provider(hasUsableGlider, damageGlider));
    }

    public static boolean hasUsableAccessoryGlider(LivingEntity entity) {
        for (Provider provider : PROVIDERS) {
            if (provider.hasUsableGlider.test(entity)) {
                return true;
            }
        }
        return false;
    }

    public static boolean damageAccessoryGlider(LivingEntity entity) {
        for (Provider provider : PROVIDERS) {
            if (provider.damageGlider.test(entity)) {
                return true;
            }
        }
        return false;
    }

    private record Provider(Predicate<LivingEntity> hasUsableGlider, Predicate<LivingEntity> damageGlider) {
    }
}
