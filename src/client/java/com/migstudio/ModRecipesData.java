package com.migstudio;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModRecipesData extends FabricRecipeProvider {
    public ModRecipesData(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected @NotNull RecipeProvider createRecipeProvider(HolderLookup.@NotNull Provider registryLookup, @NotNull RecipeOutput exporter) {
        return new RecipeProvider(registryLookup, exporter) {
            @Override
            public void buildRecipes() {
                shapeless(RecipeCategory.MISC, ModItems.PORTABLE_JUKEBOX)
                        .requires(Items.JUKEBOX)
                        .unlockedBy(getHasName(Items.JUKEBOX), has(Items.JUKEBOX))
                        .save(output);
                shapeless(RecipeCategory.MISC, Items.JUKEBOX)
                        .requires(ModItems.PORTABLE_JUKEBOX)
                        .unlockedBy(getHasName(ModItems.PORTABLE_JUKEBOX), has(ModItems.PORTABLE_JUKEBOX))
                        .save(output);
            }
        };
    }

    @Override
    public @NotNull String getName() {
        return "PortableJukeboxReloaderRecipesProvider";
    }
}
