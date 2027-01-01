package com.svreg.stolas.mixin;

import com.svreg.stolas.FreeCam;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** free cam: nggak mukul, nambang, atau masang blok nggak sengaja */
@Mixin(Minecraft.class)
public class MinecraftMixin {
	@Inject(method = "startAttack", at = @At("HEAD"), cancellable = true)
	private void stolas$pukul(CallbackInfoReturnable<Boolean> cir) {
		if (FreeCam.nyala()) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
	private void stolas$nambang(boolean ditekan, CallbackInfo ci) {
		if (FreeCam.nyala()) {
			ci.cancel();
		}
	}

	@Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
	private void stolas$pakai(CallbackInfo ci) {
		if (FreeCam.nyala()) {
			ci.cancel();
		}
	}
}
