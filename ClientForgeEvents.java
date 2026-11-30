package com.helimod.client;

import com.helimod.HeliMod;
import com.helimod.entity.HeliEntity;
import com.helimod.network.ModNetwork;
import com.helimod.network.ShootPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HeliMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientForgeEvents {

    /** Left click while sitting in a helicopter fires the gun instead of swinging a hand. */
    @SubscribeEvent
    public static void onInteraction(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && event.isAttack() && player.getVehicle() instanceof HeliEntity) {
            event.setCanceled(true);
            event.setSwingHand(false);
            ModNetwork.CHANNEL.sendToServer(new ShootPacket());
        }
    }

    /** Space = up, Ctrl = down. The pilot's client moves the helicopter, so only the client needs this. */
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player != null && player.getVehicle() instanceof HeliEntity heli) {
            heli.inputUp = mc.options.keyJump.isDown();
            heli.inputDown = mc.options.keySprint.isDown();
        }
    }
}
