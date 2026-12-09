package com.example.flyingbomb.client;

import com.example.flyingbomb.FlyingBombMod;
import com.example.flyingbomb.entity.FlyingBombEntity;
import com.example.flyingbomb.network.SpacePressPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Detecta cada nueva pulsación de espacio mientras tienes una bomba pegada. */
@Mod.EventBusSubscriber(modid = FlyingBombMod.MODID, value = Dist.CLIENT)
public class ClientInputHandler {

    private static boolean wasDown = false;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            wasDown = false;
            return;
        }

        boolean down = mc.options.keyJump.isDown();
        if (down && !wasDown) {
            boolean hasBomb = !mc.level.getEntitiesOfClass(FlyingBombEntity.class,
                    player.getBoundingBox().inflate(4.0D),
                    e -> e.getAttachedId() == player.getId()).isEmpty();
            if (hasBomb) {
                FlyingBombMod.CHANNEL.sendToServer(new SpacePressPacket());
            }
        }
        wasDown = down;
    }
}
