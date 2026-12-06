package com.bromax.pestilence.world;

import com.bromax.pestilence.Pestilence;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Tells a player's client how deep in a Plague Zone they stand (0 outside, 1 inside, 2 at the core), for the fog. */
public final class ZoneFog {
    /** Client side: the last depth the server sent. */
    public static volatile int depth;

    private ZoneFog() {}

    public record Payload(byte depth) implements CustomPacketPayload {
        public static final Type<Payload> TYPE = new Type<>(Pestilence.id("zone_fog"));
        public static final StreamCodec<ByteBuf, Payload> CODEC = ByteBufCodecs.BYTE.map(Payload::new, Payload::depth);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(Payload.TYPE, Payload.CODEC, (payload, ctx) -> depth = payload.depth());
    }

    public static void send(ServerPlayer player, int depth) {
        PacketDistributor.sendToPlayer(player, new Payload((byte) depth));
    }
}
