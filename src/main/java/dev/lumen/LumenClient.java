package dev.lumen;

import dev.lumen.gui.MenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class LumenClient implements ClientModInitializer {
    public static KeyBinding menuKey, zoomKey;
    private boolean brightApplied;

    @Override
    public void onInitializeClient() {
        Config.load();
        PostFx.register();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lumen.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.lumen"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lumen.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.lumen"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.wasPressed()) client.setScreen(new MenuScreen());
            if (client.player == null || client.world == null) {
                brightApplied = false;
                return;
            }
            if (Modules.on("fullbright")) {
                client.player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
                brightApplied = true;
            } else if (brightApplied) {
                client.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
                brightApplied = false;
            }
            if (!client.isPaused()) WorldFx.tick(client);
        });

        HudRenderCallback.EVENT.register(Hud::render);
        WorldRenderEvents.AFTER_ENTITIES.register(WorldFx::render);
        WorldRenderEvents.BLOCK_OUTLINE.register(WorldFx::outline);
        WorldRenderEvents.END.register(PostFx::render);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient) WorldFx.hit(world, entity);
            return ActionResult.PASS;
        });
    }
}
