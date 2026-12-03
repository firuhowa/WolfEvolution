
package dev.firuhowa.wolfevolution.item;

import dev.firuhowa.wolfevolution.WolfSleepData;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class WolfCallItem extends Item {

    public WolfCallItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(
            net.minecraft.world.level.Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack stack = player.getItemInHand(hand);

        // サーバー側でのみ処理する
        if (!(level instanceof ServerLevel serverLevel)
                || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }

        List<Wolf> ownedWolves = new ArrayList<>();

        // 同じディメンション内の読み込み済みの狼を検索
        for (Entity entity : serverLevel.getAllEntities()) {
            if (entity instanceof Wolf wolf
                    && wolf.isAlive()
                    && wolf.isTame()
                    && wolf.isOwnedBy(player)) {
                ownedWolves.add(wolf);
            }
        }

        // 対象の狼がいなければ何もしない
        if (ownedWolves.isEmpty()) {
            return InteractionResult.SUCCESS;
        }

        // すべての対象狼をプレイヤーの周囲に召集
        for (int i = 0; i < ownedWolves.size(); i++) {
            Wolf wolf = ownedWolves.get(i);

            // 睡眠状態を解除
            WolfSleepData.recover(wolf);

            // お座り状態を解除
            wolf.setOrderedToSit(false);
            wolf.setInSittingPose(false);

            // プレイヤーの周囲に配置
            double angle = (Math.PI * 2.0 * i) / ownedWolves.size();
            double radius = 2.0 + (i / 12) * 1.5;

            double x = player.getX() + Math.cos(angle) * radius;
            double z = player.getZ() + Math.sin(angle) * radius;
            double y = player.getY();

            wolf.teleportTo(x, y, z);
            wolf.getNavigation().stop();
        }

        // クリエイティブ以外は耐久値を1消費
        if (!player.getAbilities().instabuild) {
            stack.hurtAndBreak(
                    1,
                    serverLevel,
                    serverPlayer,
                    brokenStack -> {}
            );
        }

        // チャットメッセージは表示しない
        return InteractionResult.SUCCESS;
    }
}
