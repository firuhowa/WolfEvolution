
package dev.firuhowa.wolfevolution.client;

import dev.firuhowa.wolfevolution.network.PlayerActivityPayload;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class PlayerActivityTracker {

    private static final int PACKET_INTERVAL_TICKS = 5;

    private static int packetCooldown;

    private PlayerActivityTracker() {
    }

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(PlayerActivityTracker::tick);
    }

    private static void tick(Minecraft client) {
        LocalPlayer player = client.player;

        if (player == null || client.level == null) {
            packetCooldown = 0;
            return;
        }

        // WASDの入力だけを検知する
        boolean hasMovementInput =
                client.options.keyUp.isDown()
                        || client.options.keyDown.isDown()
                        || client.options.keyLeft.isDown()
                        || client.options.keyRight.isDown();

        if (packetCooldown > 0) {
            packetCooldown--;
        }

        if (hasMovementInput
                && packetCooldown == 0
                && ClientPlayNetworking.canSend(PlayerActivityPayload.TYPE)) {

            ClientPlayNetworking.send(new PlayerActivityPayload());
            packetCooldown = PACKET_INTERVAL_TICKS;
        }
    }
}
