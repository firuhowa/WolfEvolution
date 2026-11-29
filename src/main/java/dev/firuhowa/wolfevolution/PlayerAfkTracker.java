
package dev.firuhowa.wolfevolution;

import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class PlayerAfkTracker {

    private static final long AFK_TIME_MS = 30_000L;

    private static final Map<UUID, PlayerData> PLAYERS = new HashMap<>();

    private PlayerAfkTracker() {
    }

    /**
     * プレイヤーのAFK記録を初期化する。
     * 座標変化ではAFK時間をリセットしない。
     */
    public static void update(ServerPlayer player) {
        PLAYERS.computeIfAbsent(
                player.getUUID(),
                ignored -> new PlayerData(System.currentTimeMillis())
        );
    }

    /**
     * プレイヤー自身の操作を受信したときに活動時間をリセットする。
     */
    public static void markActive(ServerPlayer player) {
        PLAYERS.put(
                player.getUUID(),
                new PlayerData(System.currentTimeMillis())
        );
    }

    /**
     * プレイヤーが30秒以上操作していないか確認する。
     */
    public static boolean isAfk(ServerPlayer player) {
        PlayerData data = PLAYERS.get(player.getUUID());

        return data != null
                && System.currentTimeMillis() - data.lastActivityTime
                >= AFK_TIME_MS;
    }

    public static long getAfkTimeMillis(ServerPlayer player) {
        PlayerData data = PLAYERS.get(player.getUUID());

        if (data == null) {
            return 0L;
        }

        return Math.max(
                0L,
                System.currentTimeMillis() - data.lastActivityTime
        );
    }

    public static void remove(ServerPlayer player) {
        PLAYERS.remove(player.getUUID());
    }

    private record PlayerData(long lastActivityTime) {
    }
}
