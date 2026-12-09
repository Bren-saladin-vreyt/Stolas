package com.svreg.stolas.mixin;

import com.svreg.stolas.PhotoState;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** FOV pilihan sendiri. Tangan pemain (useFovSetting = false) nggak ikut berubah */
@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void stolas$fov(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
		if (PhotoState.fovOn && useFovSetting) {
			cir.setReturnValue(PhotoState.fov);
		}
	}
}
