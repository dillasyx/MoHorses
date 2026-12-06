package one.syx.mohorses.item;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

import java.util.function.Supplier;

/// A spawn egg whose entity type is looked up when it is used, not when the item is made. Its texture is drawn as it is
/// (white tint colours).
public class ModSpawnEggItem extends SpawnEggItem {
    private final Supplier<? extends EntityType<? extends Mob>> type;

    public ModSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type, Properties properties) {
        super(null, 0xFFFFFF, 0xFFFFFF, properties);
        this.type = type;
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
