package one.syx.mohorses.item;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/// A spawn egg whose entity type is looked up when it is used, not when the item is made. Its texture is drawn as it is
/// (white tint colours).
public class ModSpawnEggItem extends SpawnEggItem {
    private static final List<ModSpawnEggItem> EGGS = new ArrayList<>();

    private final Supplier<? extends EntityType<? extends Mob>> type;

    public ModSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type, Properties properties) {
        super(null, 0xFFFFFF, 0xFFFFFF, properties);
        this.type = type;
        EGGS.add(this);
    }

    /// The spawn egg of an entity type, for picking the mob with the middle mouse button. Vanilla only finds the eggs
    /// that were made with their entity type, and these eggs only get theirs later.
    public static @Nullable ItemStack pick(EntityType<?> type) {
        for (ModSpawnEggItem egg : EGGS) {
            if (egg.type.get() == type)
                return new ItemStack(egg);
        }

        return null;
    }

    @Override
    public EntityType<?> getType(ItemStack stack) {
        EntityType<?> type = super.getType(stack);

        return type != null ? type : this.type.get();
    }

    @Override
    public FeatureFlagSet requiredFeatures() {
        return this.type.get().requiredFeatures();
    }
}
