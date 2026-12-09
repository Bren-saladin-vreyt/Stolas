package com.svreg.stolas.mixin;

import com.svreg.stolas.Overlay;
import com.svreg.stolas.PhotoState;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** gambar bar sinematik & grid; kalau "Sembunyikan HUD" nyala, HUD bawaan nggak digambar */
@Mixin(Gui.class)
public class GuiMixin {
	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void stolas$render(GuiGraphics g, DeltaTracker delta, CallbackInfo ci) {
		Overlay.draw(g);
		if (PhotoState.hideHud) {
			ci.cancel();
		}
	}
}
