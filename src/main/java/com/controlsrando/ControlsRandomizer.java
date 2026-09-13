package com.controlsrando;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import com.controlsrando.mixin.KeyMappingAccessor;

public class ControlsRandomizer {
	private static final int SHUFFLE_INTERVAL_TICKS = 20 * 60; // 60 seconds at 20 ticks/second

	/**
	 * Every key present on a standard 60% keyboard, minus Ctrl, Win/Super, Alt,
	 * Fn (not exposed to GLFW), Caps Lock and Escape, and minus the ambiguous
	 * bottom-right Menu key some 60% boards omit entirely.
	 */
	private static final List<InputConstants.Key> KEY_POOL = buildKeyPool();

	private static List<InputConstants.Key> buildKeyPool() {
		List<Integer> codes = new ArrayList<>();

		for (int code = GLFW.GLFW_KEY_A; code <= GLFW.GLFW_KEY_Z; code++) {
			codes.add(code);
		}

		for (int code = GLFW.GLFW_KEY_0; code <= GLFW.GLFW_KEY_9; code++) {
			codes.add(code);
		}

		codes.add(GLFW.GLFW_KEY_GRAVE_ACCENT);
		codes.add(GLFW.GLFW_KEY_MINUS);
		codes.add(GLFW.GLFW_KEY_EQUAL);
		codes.add(GLFW.GLFW_KEY_LEFT_BRACKET);
		codes.add(GLFW.GLFW_KEY_RIGHT_BRACKET);
		codes.add(GLFW.GLFW_KEY_BACKSLASH);
		codes.add(GLFW.GLFW_KEY_SEMICOLON);
		codes.add(GLFW.GLFW_KEY_APOSTROPHE);
		codes.add(GLFW.GLFW_KEY_COMMA);
		codes.add(GLFW.GLFW_KEY_PERIOD);
		codes.add(GLFW.GLFW_KEY_SLASH);
		codes.add(GLFW.GLFW_KEY_SPACE);
		codes.add(GLFW.GLFW_KEY_TAB);
		codes.add(GLFW.GLFW_KEY_ENTER);
		codes.add(GLFW.GLFW_KEY_BACKSPACE);
		codes.add(GLFW.GLFW_KEY_LEFT_SHIFT);
		codes.add(GLFW.GLFW_KEY_RIGHT_SHIFT);

		List<InputConstants.Key> keys = new ArrayList<>(codes.size());
		for (int code : codes) {
			keys.add(InputConstants.Type.KEYSYM.getOrCreate(code));
		}
		return List.copyOf(keys);
	}

	// Controls left untouched by the randomizer, by their vanilla translation key.
	private static final Set<String> EXCLUDED_KEYS = Set.of("key.fullscreen");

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
			if (EXCLUDED_KEYS.contains(mapping.getName())) continue;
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
		List<InputConstants.Key> pool = new ArrayList<>(KEY_POOL);
		Collections.shuffle(pool, random);

		List<KeyMapping> mappings = new ArrayList<>(originalKeys.keySet());
		int assignable = Math.min(mappings.size(), pool.size());

		for (int i = 0; i < mappings.size(); i++) {
			// If there are more bindings than pool keys (e.g. other mods added
			// extra ones), leave the overflow unbound rather than risk a duplicate.
			mappings.get(i).setKey(i < assignable ? pool.get(i) : InputConstants.UNKNOWN);
		}

		KeyMapping.resetMapping();

		var player = Minecraft.getInstance().player;
		if (player != null) {
			player.sendSystemMessage(Component.literal("Your controls have been randomized!"));
		}
	}
}
