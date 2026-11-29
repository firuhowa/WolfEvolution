package dev.firuhowa.wolfevolution.network;

import dev.firuhowa.wolfevolution.WolfEvolution;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record PlayerActivityPayload() implements CustomPacketPayload {

    public static final Type<PlayerActivityPayload> TYPE =
            new Type<>(WolfEvolution.id("player_activity"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PlayerActivityPayload> CODEC =
            StreamCodec.unit(new PlayerActivityPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}