package com.svreg.stolas.mixin;

import com.svreg.stolas.FreeCam;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** free cam: usapan layar muter kameranya, karakternya tetap ngadep ke arah semula */
@Mixin(Entity.class)
public class EntityMixin {
	@Inject(method = "turn", at = @At("HEAD"), cancellable = true)
	private void stolas$turn(double dx, double dy, CallbackInfo ci) {
		if (FreeCam.nyala() && (Object) this == Minecraft.getInstance().player) {
			FreeCam.tengok(dx, dy);
			ci.cancel();
		}
	}
}
