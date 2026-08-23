package com.controlsrando;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import com.controlsrando.mixin.KeyMappingAccessor;

public class ControlsRandomizer {
	private static final int SHUFFLE_INTERVAL_TICKS = 20 * 60; // 60 seconds at 20 ticks/second

	private final Random random = new Random();
	private final Map<KeyMapping, InputConstants.Key> originalKeys = new LinkedHashMap<>();
	private boolean active = false;
	private int ticksUntilShuffle = SHUFFLE_INTERVAL_TICKS;

	public boolean isActive() {
		return active;
	}

	public void start() {
		Minecraft client = Minecraft.getInstance();

		originalKeys.clear();
		for (KeyMapping mapping : client.options.keyMappings) {
			originalKeys.put(mapping, ((KeyMappingAccessor) mapping).controlsrando$getKey());
		}

		active = true;
		ticksUntilShuffle = SHUFFLE_INTERVAL_TICKS;
		shuffle();
	}

	public void stop() {
		if (!active) return;

		for (Map.Entry<KeyMapping, InputConstants.Key> entry : originalKeys.entrySet()) {
			entry.getKey().setKey(entry.getValue());
		}
		KeyMapping.resetMapping();

		active = false;
		originalKeys.clear();
	}

	public void tick() {
		if (!active) return;

		if (--ticksUntilShuffle <= 0) {
			ticksUntilShuffle = SHUFFLE_INTERVAL_TICKS;
			shuffle();
		}
	}

	private void shuffle() {
		List<InputConstants.Key> keys = new ArrayList<>(originalKeys.values());
		Collections.shuffle(keys, random);

		int i = 0;
		for (KeyMapping mapping : originalKeys.keySet()) {
			mapping.setKey(keys.get(i++));
		}

		KeyMapping.resetMapping();

		var player = Minecraft.getInstance().player;
		if (player != null) {
			player.sendSystemMessage(Component.literal("Your controls have been randomized!"));
		}
	}
}
