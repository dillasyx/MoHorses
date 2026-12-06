package one.syx.mohorses.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.ZombieHorse;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/// Carries a horse over into the one that replaces it (a transformation, rotting, a ghost): it stays the same horse,
/// with the same owner, tameness and stats.
public final class HorseTransfer {
    private static final List<Holder<Attribute>> STATS = List.of(Attributes.MAX_HEALTH, Attributes.MOVEMENT_SPEED, Attributes.JUMP_STRENGTH);


    /// Copies owner, tameness and stats, and keeps a tamed horse from despawning (see [#keepTamed]). The new horse keeps the share of its health the old one had, or is fully
    /// healed (a ghost rising from a dead horse).
    public static void copy(AbstractHorse from, AbstractHorse to, boolean fullHealth) {
        to.setTamed(from.isTamed());
        to.setOwnerUUID(from.getOwnerUUID());

        // The saddle lives in the inventory, which a conversion doesn't carry over
        if (from.isSaddled() && to.isSaddleable() && !to.isSaddled())
            to.equipSaddle(new ItemStack(Items.SADDLE), null);
        keepTamed(to);

        for (Holder<Attribute> stat : STATS) {
            AttributeInstance instance = to.getAttribute(stat);

            if (instance != null)
                instance.setBaseValue(from.getAttributeBaseValue(stat));
        }

        to.setHealth(fullHealth ? to.getMaxHealth() : to.getMaxHealth() * from.getHealth() / from.getMaxHealth());
    }

    /// Zombie horses are monsters and despawn unless a player has interacted with them, which nobody has yet with one that
    /// used to be another horse
    public static void keepTamed(AbstractHorse horse) {
        if (horse instanceof ZombieHorse && horse.isTamed())
            horse.setPersistenceRequired();
    }

    /// The same mob as another type, with its equipment; `after` finishes the new one
    public static <T extends Mob> @Nullable T convert(Mob from, EntityType<T> type, Consumer<T> after) {
        T next = from.convertTo(type, true);

        if (next != null)
            after.accept(next);

        return next;
    }

    private HorseTransfer() {}
}
