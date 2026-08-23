package com.controlsrando.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.KeyMapping;

/**
 * KeyMapping has no public getter for the key it's currently bound to
 * (only a public {@code setKey}), so this reads the private field directly.
 */
@Mixin(KeyMapping.class)
public interface KeyMappingAccessor {
	@Accessor("key")
	InputConstants.Key controlsrando$getKey();
}
