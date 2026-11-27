package com.coolerpromc.webslinger.datagen;

import com.coolerpromc.webslinger.item.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.MultiRegistryBootstrap;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;

import java.util.Set;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        super(recipeOutput, advancementOutput);
    }

    public static MultiRegistryBootstrap create() {
        return new MultiRegistryBootstrap() {
            @Override
            public Set<ResourceKey<? extends Registry<?>>> requestedRegistries() {
                return Set.of(Registries.RECIPE, Registries.ADVANCEMENT);
            }

            @Override
            public void run(MultiRegistryBootstrap.BootstrapGetter registries) {
                new ModRecipeProvider(registries.get(Registries.RECIPE), registries.get(Registries.ADVANCEMENT)).buildRecipes();
            }
        };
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
}
