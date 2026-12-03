
package dev.firuhowa.wolfevolution.mixin;

import dev.firuhowa.wolfevolution.item.WolfCallItems;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResultSlot.class)
public abstract class WolfCallRecipeMixin {

    @Shadow
    @Final
    private CraftingContainer craftSlots;

    @Inject(
            method = "onTake",
            at = @At("TAIL")
    )
    private void wolfevolution$consumeWolfCallMaterials(
            Player player,
            ItemStack carried,
            CallbackInfo ci
    ) {

        if (carried.isEmpty()
                || carried.getItem() != WolfCallItems.WOLF_CALL) {
            return;
        }

        int width = craftSlots.getWidth();

        // 左上：ネザースター 3個
        craftSlots.removeItem(0, 2);

        // 右上：エンダーアイ 16個
        craftSlots.removeItem(1, 15);

        // 左下：ネザライトインゴット 16個
        craftSlots.removeItem(width, 15);

        // 右下：骨ブロック 64個
        craftSlots.removeItem(width + 1, 63);
    }
}
