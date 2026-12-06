package one.syx.mohorses.datagen;

import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.world.item.Items;
import one.syx.mohorses.registry.ItemRegistry;

import java.util.concurrent.CompletableFuture;

public class MoHorsesRecipeProvider extends FabricRecipeProvider {
    public MoHorsesRecipeProvider(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void buildRecipes(RecipeOutput output) {
        {
            {
                // Food
                ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, ItemRegistry.SUGAR_LUMP.get())
                        .pattern("SS")
                        .pattern("SS")
                        .define('S', Items.SUGAR)
                        .unlockedBy("has_sugar", has(Items.SUGAR))
                        .save(output);

                // Armor: crystal horse armor is diamond horse armor set in diamond and glass (there is no netherite horse armor in
                // this version)
                ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ItemRegistry.CRYSTAL_HORSE_ARMOR.get())
                        .pattern("  D")
                        .pattern("GAG")
                        .pattern("DGD")
                        .define('D', Items.DIAMOND)
                        .define('G', Items.GLASS)
                        .define('A', Items.DIAMOND_HORSE_ARMOR)
                        .unlockedBy("has_diamond_horse_armor", has(Items.DIAMOND_HORSE_ARMOR))
                        .save(output);

                // Tools: the whip of Mo' Creatures, a lash of leads on a unicorn horn handle, with an iron-capped leather grip
                ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ItemRegistry.WHIP.get())
                        .pattern("NAA")
                        .pattern("L A")
                        .pattern("N U")
                        .define('N', Items.IRON_NUGGET)
                        .define('L', Items.LEATHER)
                        .define('A', Items.LEAD)
                        .define('U', ItemRegistry.UNICORN_HORN.get())
                        .unlockedBy("has_unicorn_horn", has(ItemRegistry.UNICORN_HORN.get()))
                        .save(output);

                // Amulets
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.BONE_AMULET.get())
                        .pattern("BGB")
                        .pattern("GEG")
                        .pattern("BGB")
                        .define('B', Items.BONE)
                        .define('G', Items.GOLD_NUGGET)
                        .define('E', Items.ENDER_PEARL)
                        .unlockedBy("has_ender_pearl", has(Items.ENDER_PEARL))
                        .save(output);

                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.FAIRY_AMULET.get())
                        .pattern("BGB")
                        .pattern("GUG")
                        .pattern("BGB")
                        .define('B', Items.BLAZE_POWDER)
                        .define('G', Items.GOLD_NUGGET)
                        .define('U', ItemRegistry.UNICORN_HORN.get())
                        .unlockedBy("has_unicorn_horn", has(ItemRegistry.UNICORN_HORN.get()))
                        .save(output);

                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.GHOST_AMULET.get())
                        .pattern("BGB")
                        .pattern("GTG")
                        .pattern("BGB")
                        .define('B', Items.BONE)
                        .define('G', Items.GOLD_NUGGET)
                        .define('T', Items.GHAST_TEAR)
                        .unlockedBy("has_ghast_tear", has(Items.GHAST_TEAR))
                        .save(output);

                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.PEGASUS_AMULET.get())
                        .pattern("BGB")
                        .pattern("GDG")
                        .pattern("BGB")
                        .define('B', Items.BLAZE_POWDER)
                        .define('G', Items.GOLD_NUGGET)
                        .define('D', Items.DIAMOND)
                        .unlockedBy("has_diamond", has(Items.DIAMOND))
                        .save(output);

                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.PET_AMULET.get())
                        .pattern("G G")
                        .pattern(" D ")
                        .pattern("G G")
                        .define('G', Items.GOLD_NUGGET)
                        .define('D', Items.DIAMOND)
                        .unlockedBy("has_diamond", has(Items.DIAMOND))
                        .save(output);

                // Essences
                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.ESSENCE_OF_DARKNESS.get())
                        .pattern("E")
                        .pattern("H")
                        .pattern("G")
                        .define('E', Items.ENDER_PEARL)
                        .define('H', ItemRegistry.HEART_OF_DARKNESS.get())
                        .define('G', Items.GLASS_BOTTLE)
                        .unlockedBy("has_heart_of_darkness", has(ItemRegistry.HEART_OF_DARKNESS.get()))
                        .save(output);

                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.ESSENCE_OF_UNDEAD.get())
                        .pattern("R")
                        .pattern("H")
                        .pattern("G")
                        .define('R', Items.ROTTEN_FLESH)
                        .define('H', ItemRegistry.HEART_OF_UNDEAD.get())
                        .define('G', Items.GLASS_BOTTLE)
                        .unlockedBy("has_heart_of_undead", has(ItemRegistry.HEART_OF_UNDEAD.get()))
                        .save(output);

                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.ESSENCE_OF_FIRE.get())
                        .pattern("B")
                        .pattern("H")
                        .pattern("G")
                        .define('B', Items.BLAZE_POWDER)
                        .define('H', ItemRegistry.HEART_OF_FIRE.get())
                        .define('G', Items.GLASS_BOTTLE)
                        .unlockedBy("has_heart_of_fire", has(ItemRegistry.HEART_OF_FIRE.get()))
                        .save(output);

                ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ItemRegistry.ESSENCE_OF_LIGHT.get())
                        .pattern("U")
                        .pattern("F")
                        .pattern("D")
                        .define('U', ItemRegistry.ESSENCE_OF_UNDEAD.get())
                        .define('F', ItemRegistry.ESSENCE_OF_FIRE.get())
                        .define('D', ItemRegistry.ESSENCE_OF_DARKNESS.get())
                        .unlockedBy("has_essence_of_undead", has(ItemRegistry.ESSENCE_OF_UNDEAD.get()))
                        .unlockedBy("has_essence_of_fire", has(ItemRegistry.ESSENCE_OF_FIRE.get()))
                        .unlockedBy("has_essence_of_darkness", has(ItemRegistry.ESSENCE_OF_DARKNESS.get()))
                        .save(output);
            }
        }
    }

    @Override
    public String getName() {
        return "Mo' Horses Recipes";
    }
}
