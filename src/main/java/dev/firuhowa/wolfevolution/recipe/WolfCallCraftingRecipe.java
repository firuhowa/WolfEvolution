
package dev.firuhowa.wolfevolution.recipe;

import com.mojang.serialization.MapCodec;
import dev.firuhowa.wolfevolution.item.WolfCallItems;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

public class WolfCallCraftingRecipe implements CraftingRecipe {

    public static final WolfCallCraftingRecipe INSTANCE =
            new WolfCallCraftingRecipe();

    public static final MapCodec<WolfCallCraftingRecipe> CODEC =
            MapCodec.unit(INSTANCE);

    public static final StreamCodec<RegistryFriendlyByteBuf, WolfCallCraftingRecipe> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    public static final RecipeSerializer<WolfCallCraftingRecipe> SERIALIZER =
            new RecipeSerializer<>(CODEC, STREAM_CODEC);

    /*
     * 3x3 crafting grid placement.
     *
     * [ Nether Star ] [ Ender Eye ]    [ Empty ]
     * [ Netherite   ] [ Bone Block ]   [ Empty ]
     * [ Empty       ] [ Empty     ]    [ Empty ]
     */
    private static final PlacementInfo PLACEMENT_INFO =
            PlacementInfo.createFromOptionals(List.of(
                    Optional.of(Ingredient.of(Items.NETHER_STAR)),
                    Optional.of(Ingredient.of(Items.ENDER_EYE)),
                    Optional.<Ingredient>empty(),

                    Optional.of(Ingredient.of(Items.NETHERITE_INGOT)),
                    Optional.of(Ingredient.of(Items.BONE_BLOCK)),
                    Optional.<Ingredient>empty(),

                    Optional.<Ingredient>empty(),
                    Optional.<Ingredient>empty(),
                    Optional.<Ingredient>empty()
            ));

    /*
     * Recipe book display.
     * The actual recipe pattern is 2x2.
     */
    private static final List<RecipeDisplay> DISPLAYS =
            List.of(new ShapedCraftingRecipeDisplay(
                    2,
                    2,
                    List.of(
                            new SlotDisplay.ItemSlotDisplay(Items.NETHER_STAR),
                            new SlotDisplay.ItemSlotDisplay(Items.ENDER_EYE),
                            new SlotDisplay.ItemSlotDisplay(Items.NETHERITE_INGOT),
                            new SlotDisplay.ItemSlotDisplay(Items.BONE_BLOCK)
                    ),
                    new SlotDisplay.ItemSlotDisplay(WolfCallItems.WOLF_CALL),
                    new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE)
            ));

    private WolfCallCraftingRecipe() {}

    @Override
    public boolean matches(CraftingInput input, Level level) {

        int width = input.width();
        int height = input.height();

        if (width < 2 || height < 2 || width > 3 || height > 3) {
            return false;
        }

        for (int offsetY = 0; offsetY <= height - 2; offsetY++) {
            for (int offsetX = 0; offsetX <= width - 2; offsetX++) {

                boolean valid = true;

                for (int y = 0; y < height; y++) {
                    for (int x = 0; x < width; x++) {

                        ItemStack stack = input.getItem(x + y * width);

                        int localX = x - offsetX;
                        int localY = y - offsetY;

                        if (localX == 0 && localY == 0) {

                            if (!stack.is(Items.NETHER_STAR)
                                    || stack.getCount() < 3) {
                                valid = false;
                            }

                        } else if (localX == 1 && localY == 0) {

                            if (!stack.is(Items.ENDER_EYE)
                                    || stack.getCount() < 16) {
                                valid = false;
                            }

                        } else if (localX == 0 && localY == 1) {

                            if (!stack.is(Items.NETHERITE_INGOT)
                                    || stack.getCount() < 16) {
                                valid = false;
                            }

                        } else if (localX == 1 && localY == 1) {

                            if (!stack.is(Items.BONE_BLOCK)
                                    || stack.getCount() < 64) {
                                valid = false;
                            }

                        } else if (!stack.isEmpty()) {

                            valid = false;
                        }

                        if (!valid) {
                            break;
                        }
                    }

                    if (!valid) {
                        break;
                    }
                }

                if (valid) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {

        if (!matches(input, null)) {
            return ItemStack.EMPTY;
        }

        return new ItemStack(WolfCallItems.WOLF_CALL);
    }

    @Override
    public PlacementInfo placementInfo() {
        return PLACEMENT_INFO;
    }

    @Override
    public List<RecipeDisplay> display() {
        return DISPLAYS;
    }

    @Override
    public CraftingBookCategory category() {
        return CraftingBookCategory.MISC;
    }

    @Override
    public net.minecraft.world.item.crafting.RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }

    @Override
    public boolean showNotification() {
        return true;
    }

    @Override
    public String group() {
        return "";
    }

    @Override
    public RecipeSerializer<? extends CraftingRecipe> getSerializer() {
        return SERIALIZER;
    }
}
