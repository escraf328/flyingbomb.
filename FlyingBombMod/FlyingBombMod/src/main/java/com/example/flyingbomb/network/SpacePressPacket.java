package com.example.flyingbomb.network;

import com.example.flyingbomb.entity.FlyingBombEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Paquete cliente -> servidor: "el jugador pulsó espacio". */
public class SpacePressPacket {

    public SpacePressPacket() {
    }

    public static void encode(SpacePressPacket msg, FriendlyByteBuf buf) {
    }

    public static SpacePressPacket decode(FriendlyByteBuf buf) {
        return new SpacePressPacket();
    }

    public static void handle(SpacePressPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer player = ctx.get().getSender();
            if (player == null) return;
            for (FlyingBombEntity bomb : player.level().getEntitiesOfClass(
                    FlyingBombEntity.class, player.getBoundingBox().inflate(4.0D),
                    e -> e.getAttachedId() == player.getId())) {
                bomb.pressSpace(player);
                break;
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
