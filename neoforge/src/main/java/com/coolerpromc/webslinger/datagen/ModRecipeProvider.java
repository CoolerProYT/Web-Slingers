package com.coolerpromc.webslinger.datagen;

import com.coolerpromc.webslinger.item.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(HolderLookup.Provider lookupProvider, RecipeOutput output) {
        super(lookupProvider, output);
    }

    @Override
    protected void buildRecipes() {
        shaped(RecipeCategory.TOOLS, ModItems.WEB_SHOOTER)
                .define('I', Items.IRON_INGOT)
                .define('S', Items.STRING)
                .define('R', Items.REDSTONE)
                .pattern(" I ")
                .pattern("SRS")
                .pattern("III")
                .unlockedBy(getHasName(Items.STRING), has(Items.STRING))
                .save(output);

        shaped(RecipeCategory.TOOLS, ModItems.WEB_FLUID_CARTRIDGE, 2)
                .define('N', Items.IRON_NUGGET)
                .define('S', Items.STRING)
                .define('E', Items.SPIDER_EYE)
                .pattern(" N ")
                .pattern("SES")
                .pattern(" N ")
                .unlockedBy(getHasName(Items.SPIDER_EYE), has(Items.SPIDER_EYE))
                .save(output);
    }

    public static final class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, lookupProvider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider lookupProvider, RecipeOutput output) {
            return new ModRecipeProvider(lookupProvider, output);
        }

        @Override
        public String getName() {
            return "Web Slinger recipes";
        }
    }
}
