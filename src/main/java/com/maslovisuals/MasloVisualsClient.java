package com.maslovisuals;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;

public class MasloVisualsClient implements ClientModInitializer {
    private static KeyBinding openMenuKey;
    private static boolean wasOnGround = true;
    private static long lastMacroMs = 0L;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Maslo Visuals Menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "Maslo Visuals"
        ));

        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> MasloRenderer.clearEffects()
        );

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && MasloConfig.hitRing) {
                MasloRenderer.spawnHitRing(entity.getPos().add(0, entity.getHeight() * 0.5, 0));
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            while (openMenuKey.wasPressed()) {
                client.setScreen(new MasloScreen());
            }

            boolean onGround = client.player.isOnGround();
            if (wasOnGround && !onGround && client.player.getVelocity().y > 0.1 && MasloConfig.jumpCircle) {
                MasloRenderer.spawnJumpCircle(client.player.getPos().add(0, 0.03, 0));
            }
            wasOnGround = onGround;

            MasloRenderer.tick(client);

            if (MasloConfig.macrosEnabled && client.currentScreen == null) {
                long window = client.getWindow().getHandle();
                long now = System.currentTimeMillis();
                for (MasloConfig.MacroBind macro : MasloConfig.MACROS) {
                    boolean down = macro.keyCode > 0 && InputUtil.isKeyPressed(window, macro.keyCode);
                    if (down && !macro.wasDown && now - lastMacroMs >= 1000L) {
                        lastMacroMs = now;
                        sendMacro(client, macro);
                    }
                    macro.wasDown = down;
                }
            }
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(MasloRenderer::renderWorld);
        HudRenderCallback.EVENT.register(MasloRenderer::renderHud);
    }

    private static void sendMacro(MinecraftClient client, MasloConfig.MacroBind macro) {
        if (client.player == null || client.player.networkHandler == null) return;
        String text = macro.message.trim();
        if (text.isEmpty()) return;

        if (text.startsWith("/")) {
            client.player.networkHandler.sendChatCommand(text.substring(1));
        } else {
            client.player.networkHandler.sendChatMessage(text);
        }

        client.inGameHud.getChatHud().addMessage(
                Text.literal("[Maslo] ").formatted(Formatting.GREEN, Formatting.BOLD)
                        .append(Text.literal("Макрос «" + macro.name + "» активирован").formatted(Formatting.WHITE))
        );
    }
}
