package one.syx.mohorses.registry;

import com.google.common.base.Suppliers;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import one.syx.mohorses.ModConstants;

import java.util.EnumMap;
import java.util.List;
import java.util.function.Supplier;

/// The material of Crystal Horse Armor: as strong as netherite. Its horse texture is
/// textures/entity/horse/armor/horse_armor_crystal.png of this mod.
public final class ArmorMaterialRegistry {
    public static void init() {}

    public static final Supplier<Holder<ArmorMaterial>> CRYSTAL = Suppliers.memoize(() -> Registry.registerForHolder(BuiltInRegistries.ARMOR_MATERIAL, ModConstants.id("crystal"),
            new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), defense -> {
                defense.put(ArmorItem.Type.BOOTS, 3);
                defense.put(ArmorItem.Type.LEGGINGS, 6);
                defense.put(ArmorItem.Type.CHESTPLATE, 8);
                defense.put(ArmorItem.Type.HELMET, 3);
                defense.put(ArmorItem.Type.BODY, 19);
            }), 15, SoundEvents.ARMOR_EQUIP_DIAMOND, () -> Ingredient.of(Items.DIAMOND), List.of(new ArmorMaterial.Layer(ModConstants.id("crystal"))), 3.0F, 0.1F)));

    private ArmorMaterialRegistry() {}
}
