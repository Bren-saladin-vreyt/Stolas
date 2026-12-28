package com.svreg.stolas.mixin;

import com.svreg.stolas.PhotoState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Jam visual: dunia di layar kamu pakai jam pilihan sendiri. Cuma dunia sisi client (ClientLevel),
 * jadi server, mob, tanaman, dll tetap jalan pakai jam asli. Shaderpack (Iris) ikut baca jam ini, termasuk nomor harinya
 * (dari situ Nerub-D-Wind milih senja dan malam, dan Minecraft milih bentuk bulan).
 */
@Mixin(Level.class)
public class LevelMixin {
	@Inject(method = "getDayTime", at = @At("HEAD"), cancellable = true)
	private void stolas$dayTime(CallbackInfoReturnable<Long> cir) {
		if (PhotoState.timeOn && (Object) this instanceof ClientLevel) {
			cir.setReturnValue(PhotoState.dayTime());
		}
	}
}
