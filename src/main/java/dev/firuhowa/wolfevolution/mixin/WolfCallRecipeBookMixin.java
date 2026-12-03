
package dev.firuhowa.wolfevolution.mixin;

import dev.firuhowa.wolfevolution.recipe.WolfCallCraftingRecipe;

import net.minecraft.core.Holder;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ServerPlaceRecipe.class)
public abstract class WolfCallRecipeBookMixin {

    @Shadow
    @Final
    private Inventory inventory;

    @Shadow
    @Final
    private List<Slot> inputGridSlots;

    @Shadow
    @Final
    private int gridWidth;

    private boolean wolfevolution$isWolfCallRecipe;

    @Inject(
            method = "placeRecipe(Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/world/entity/player/StackedItemContents;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void wolfevolution$checkWolfCallMaterials(
            RecipeHolder<?> recipe,
            StackedItemContents availableItems,
            CallbackInfo ci
    ) {
        wolfevolution$isWolfCallRecipe =
                recipe.value() instanceof WolfCallCraftingRecipe;

        if (!wolfevolution$isWolfCallRecipe) {
            return;
        }

        int netherStars =
                wolfevolution$countItem(Items.NETHER_STAR);

        int enderEyes =
                wolfevolution$countItem(Items.ENDER_EYE);

        int netheriteIngots =
                wolfevolution$countItem(Items.NETHERITE_INGOT);

        int boneBlocks =
                wolfevolution$countItem(Items.BONE_BLOCK);

        if (netherStars < 3
                || enderEyes < 16
                || netheriteIngots < 16
                || boneBlocks < 64) {

            wolfevolution$isWolfCallRecipe = false;
            ci.cancel();
        }
    }

    @Inject(
            method = "placeRecipe(Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/world/entity/player/StackedItemContents;)V",
            at = @At("RETURN")
    )
    private void wolfevolution$resetWolfCallFlag(
            RecipeHolder<?> recipe,
            StackedItemContents availableItems,
            CallbackInfo ci
    ) {
        wolfevolution$isWolfCallRecipe = false;
    }

    private int wolfevolution$countItem(Item item) {
        int count = 0;

        // プレイヤーのインベントリ
        for (ItemStack stack : inventory.getNonEquipmentItems()) {
            if (stack.is(item)) {
                count += stack.getCount();
            }
        }

        // 現在のクラフト枠
        for (Slot slot : inputGridSlots) {
            ItemStack stack = slot.getItem();

            if (stack.is(item)) {
                count += stack.getCount();
            }
        }

        return count;
    }

    /**
     * Wolfcallのレシピブック配置時のみ必要個数を変更する。
     *
     * @author WolfEvolution
     * @reason Wolfcall専用の材料数に対応するため。
     */
    @Overwrite
    private int moveItemToGrid(
            Slot targetSlot,
            Holder<Item> itemInInventory,
            int count
    ) {
        ItemStack targetStack = targetSlot.getItem();

        if (wolfevolution$isWolfCallRecipe && targetStack.isEmpty()) {

            int gridIndex = inputGridSlots.indexOf(targetSlot);

            if (gridIndex == 0) {
                count = 3;
            } else if (gridIndex == 1) {
                count = 16;
            } else if (gridIndex == gridWidth) {
                count = 16;
            } else if (gridIndex == gridWidth + 1) {
                count = 64;
            }
        }

        int inventorySlotId =
                inventory.findSlotMatchingCraftingIngredient(
                        itemInInventory,
                        targetStack
                );

        if (inventorySlotId == -1) {
            return -1;
        }

        ItemStack inventoryItem =
                inventory.getItem(inventorySlotId);

        ItemStack takenStack;

        if (count < inventoryItem.getCount()) {
            takenStack =
                    inventory.removeItem(inventorySlotId, count);
        } else {
            takenStack =
                    inventory.removeItemNoUpdate(inventorySlotId);
        }

        int takenCount = takenStack.getCount();

        if (targetStack.isEmpty()) {
            targetSlot.set(takenStack);
        } else {
            targetStack.grow(takenCount);
        }

        return count - takenCount;
    }
}
