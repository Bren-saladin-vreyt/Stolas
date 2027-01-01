package com.svreg.stolas.mixin;

import com.svreg.stolas.FreeCam;
import com.svreg.stolas.PhotoState;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.joml.Quaternionf;

/**
 * Setelah Minecraft selesai naruh kamera:
 * - free cam: kamera di tempatnya sendiri, lepas dari karakter
 * - orang ketiga: kamera dipindah sesuai jarak + putaran pilihan sendiri (ngorbit di sekitar kepala pemain)
 * - kemiringan: kamera diputar di sumbu depan (roll)
 */
@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	protected abstract void setRotation(float yRot, float xRot);

	@Shadow
	protected abstract void setPosition(Vec3 pos);

	@Shadow
	public abstract float xRot();

	@Shadow
	public abstract float yRot();

	@Shadow
	public abstract Quaternionf rotation();

	@Inject(method = "setup", at = @At("TAIL"))
	private void stolas$setup(Level level, Entity entity, boolean detached, boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
		if (FreeCam.nyala() && entity != null) {
			Vec3 p = FreeCam.posisi(partialTick);
			this.setRotation(FreeCam.yaw(), FreeCam.pitch());
			this.setPosition(p);
		} else if (PhotoState.orbitOn && detached && entity != null) {
			float yaw = this.yRot() + PhotoState.orbitYaw;
			float pitch = Math.max(-89.9f, Math.min(89.9f, this.xRot() + PhotoState.orbitPitch));
			Vec3 pivot = entity.getEyePosition(partialTick);
			Vec3 dir = Vec3.directionFromRotation(pitch, yaw);
			this.setRotation(yaw, pitch);
			this.setPosition(pivot.subtract(dir.scale(PhotoState.distance)));
		}
		float roll = PhotoState.roll;
		if (roll != 0f) {
			this.rotation().rotateZ((float) Math.toRadians(roll));
		}
	}
}
