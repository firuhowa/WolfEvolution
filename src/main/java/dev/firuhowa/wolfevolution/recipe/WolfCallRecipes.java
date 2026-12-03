
package dev.firuhowa.wolfevolution.recipe;

import dev.firuhowa.wolfevolution.WolfEvolution;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class WolfCallRecipes {

    private WolfCallRecipes() {
    }

    public static void initialize() {
        Registry.register(
                BuiltInRegistries.RECIPE_SERIALIZER,
                WolfEvolution.id("wolf_call"),
                WolfCallCraftingRecipe.SERIALIZER
        );

        WolfEvolution.LOGGER.info(
                "WolfCall crafting recipe registered!"
        );
    }
}
