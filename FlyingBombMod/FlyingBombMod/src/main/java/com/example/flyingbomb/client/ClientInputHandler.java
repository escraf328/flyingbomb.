package com.example.flyingbomb.client;

import com.example.flyingbomb.FlyingBombMod;
import com.example.flyingbomb.entity.FlyingBombEntity;
import com.example.flyingbomb.network.SpacePressPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * - Detecta cada nueva pulsación de ESPACIO mientras tienes una bomba pegada.
 * - Mientras tengas una bomba pegada NO te puedes mover (ni caminar, ni saltar, ni agacharte).
 */
@Mod.EventBusSubscriber(modid = FlyingBombMod.MODID, value = Dist.CLIENT)
public class ClientInputHandler {

    private static boolean wasDown = false;

    /** Ticks que la tecla de la pantalla se ve "hundida" tras pulsar espacio. */
    public static int keyFlash = 0;

    public static boolean hasBomb(Player player) {
        return !player.level().getEntitiesOfClass(FlyingBombEntity.class,
                player.getBoundingBox().inflate(4.0D),
                e -> e.getAttachedId() == player.getId()).isEmpty();
    }

    /** Anula las teclas de movimiento mientras tengas la bomba encima. */
    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (hasBomb(event.getEntity())) {
            Input input = event.getInput();
            input.up = false;
            input.down = false;
            input.left = false;
            input.right = false;
            input.forwardImpulse = 0.0F;
            input.leftImpulse = 0.0F;
            input.jumping = false;
            input.shiftKeyDown = false;
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            wasDown = false;
            return;
        }

        if (keyFlash > 0) keyFlash--;

        boolean bomb = hasBomb(player);

        if (bomb) {
            // frena el impulso que llevaras (conserva la caída)
            Vec3 m = player.getDeltaMovement();
            player.setDeltaMovement(0.0D, m.y, 0.0D);
            player.setSprinting(false);
        }

        boolean down = mc.options.keyJump.isDown();
        if (down && !wasDown && bomb) {
            FlyingBombMod.CHANNEL.sendToServer(new SpacePressPacket());
            keyFlash = 3;
        }
        wasDown = down;
    }
}
