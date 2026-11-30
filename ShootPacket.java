package com.helimod.network;

import com.helimod.entity.HeliEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Client -> server: "the pilot pressed the fire button". Carries no data. */
public class ShootPacket {
    public ShootPacket() {
    }

    public static void encode(ShootPacket message, FriendlyByteBuf buffer) {
    }

    public static ShootPacket decode(FriendlyByteBuf buffer) {
        return new ShootPacket();
    }

    public static void handle(ShootPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender != null && sender.getVehicle() instanceof HeliEntity heli) {
                heli.fire(sender);
            }
        });
        context.setPacketHandled(true);
    }
}
