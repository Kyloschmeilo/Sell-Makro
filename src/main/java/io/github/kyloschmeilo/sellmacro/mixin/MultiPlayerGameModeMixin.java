package io.github.kyloschmeilo.sellmacro.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import io.github.kyloschmeilo.sellmacro.BlockProtection;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
	// First hit on a block (also the instant break in creative mode).
	@Inject(method = "startDestroyBlock", at = @At("HEAD"), cancellable = true)
	private void sellmacro$onStartDestroy(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
		if (BlockProtection.shouldCancel(pos)) {
			cir.setReturnValue(false);
		}
	}

	// Every tick while the attack button is held, breaks blocks in creative mode without startDestroyBlock.
	@Inject(method = "continueDestroyBlock", at = @At("HEAD"), cancellable = true)
	private void sellmacro$onContinueDestroy(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> cir) {
		if (BlockProtection.shouldCancel(pos)) {
			cir.setReturnValue(false);
		}
	}
}
