package com.svreg.stolas;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Stolas: photo mode. Panel foto lewat tombol K, Esc -> tombol Stolas, atau /stolas.
 * /stolas freecam atau tombol J buat free cam, /stolas reset buat balikin semua ke normal.
 */
public class Stolas implements ClientModInitializer {
	public static final String MOD_ID = "stolas";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	private static KeyMapping keyPanel, keyBebas;
	private static boolean openNextTick;

	@Override
	public void onInitializeClient() {
		LOG.info("Stolas loaded");
		keyPanel = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.stolas.panel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));

		keyBebas = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.stolas.freecam", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, KeyMapping.Category.MISC));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (keyBebas.consumeClick()) {
				if (mc.screen == null) {
					FreeCam.ganti(mc);
				}
			}
			FreeCam.tick(mc);
			if (openNextTick && mc.screen == null) {
				openNextTick = false;
				mc.setScreen(new PhotoScreen());
			}
			while (keyPanel.consumeClick()) {
				if (mc.screen == null) {
					mc.setScreen(new PhotoScreen());
				}
			}
		});

		// tombol Stolas di menu pause (Esc), di bawah tombol Walkman Amdusias kalau ada
		ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
			if (screen instanceof PauseScreen) {
				Screens.getButtons(screen).add(Button.builder(Component.literal("Stolas"), b -> client.setScreen(new PhotoScreen()))
						.pos(6, 30).size(70, 20)
						.tooltip(Tooltip.create(Component.literal("Photo mode: FOV, kemiringan, kamera bebas, jam, bar sinematik")))
						.build());
			}
		});

		// masuk dunia / server: mulai dari normal lagi
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			FreeCam.mati(client);
			PhotoState.reset();
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
				ClientCommandManager.literal("stolas")
						.executes(c -> {
							openNextTick = true;
							return 1;
						})
						.then(ClientCommandManager.literal("reset").executes(c -> {
							FreeCam.mati(c.getSource().getClient());
							PhotoState.reset();
							c.getSource().sendFeedback(Component.literal("§d[Stolas]§r Semua balik normal"));
							return 1;
						}))
						.then(ClientCommandManager.literal("freecam").executes(c -> {
							FreeCam.ganti(c.getSource().getClient());
							return 1;
						}))
		));
	}
}
