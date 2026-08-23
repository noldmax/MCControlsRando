package com.controlsrando;

import net.minecraft.network.chat.Component;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class ControlsRandoClient implements ClientModInitializer {
	public static final String MOD_ID = "controlsrando";

	private final ControlsRandomizer randomizer = new ControlsRandomizer();

	@Override
	public void onInitializeClient() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
			dispatcher.register(ClientCommands.literal("controlsrando")
				.then(ClientCommands.literal("start").executes(context -> {
					if (randomizer.isActive()) {
						context.getSource().sendFeedback(Component.literal("Controls Rando is already running."));
						return 0;
					}

					randomizer.start();
					context.getSource().sendFeedback(Component.literal("Controls Rando started! Your controls will randomize every 60 seconds."));
					return 1;
				}))
				.then(ClientCommands.literal("stop").executes(context -> {
					if (!randomizer.isActive()) {
						context.getSource().sendFeedback(Component.literal("Controls Rando isn't running."));
						return 0;
					}

					randomizer.stop();
					context.getSource().sendFeedback(Component.literal("Controls Rando stopped. Your original controls have been restored."));
					return 1;
				}))
				.executes(context -> {
					context.getSource().sendFeedback(Component.literal("Usage: /controlsrando <start|stop>"));
					return 1;
				})));

		ClientTickEvents.END_CLIENT_TICK.register(client -> randomizer.tick());
	}
}
