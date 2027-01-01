package com.svreg.stolas;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Free cam: kameranya lepas dari karakter dan terbang sendiri pakai tombol gerak biasa, karakternya diam di tempat.
 * Cuma di layar kamu, server nggak tau apa-apa. Kameranya nggak nembus blok dan nggak bisa kejauhan, jadi bukan alat ngintip.
 */
public final class FreeCam {
	private static final double JAUH = 48.0, TEBAL = 0.25;

	private static boolean nyala = false;
	/** kamera selalu ngadep karakter: geser kiri-kanan jadi muterin dia */
	public static boolean kunci = false;
	/** blok per detik */
	public static float laju = 5f;
	/** jarak buat sudut siap pakai */
	public static float jarak = 4f;

	private static Vec3 pos = Vec3.ZERO, posLama = Vec3.ZERO, gerak = Vec3.ZERO;
	private static float yaw, pitch;
	private static CameraType sebelumnya = CameraType.FIRST_PERSON;

	private FreeCam() {
	}

	public static boolean nyala() {
		return nyala;
	}

	public static void ganti(Minecraft mc) {
		if (nyala) {
			mati(mc);
		} else {
			hidup(mc);
		}
	}

	private static void hidup(Minecraft mc) {
		LocalPlayer p = mc.player;
		if (nyala || p == null) {
			return;
		}
		sebelumnya = mc.options.getCameraType();
		nyala = true;
		// orang ketiga: karakternya kegambar, tangan dan crosshair nggak
		mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		sudut(mc, 180f, 12f);
	}

	public static void mati(Minecraft mc) {
		if (!nyala) {
			return;
		}
		nyala = false;
		gerak = Vec3.ZERO;
		mc.options.setCameraType(sebelumnya);
	}

	private static Vec3 tengah(LocalPlayer p, float partialTick) {
		return p.getEyePosition(partialTick).add(0.0, -0.25, 0.0);
	}

	/** taruh kamera di sekitar karakter: putar 0 = di depannya, 180 = di belakangnya; naik = derajat di atas mata */
	public static void sudut(Minecraft mc, float putar, float naik) {
		LocalPlayer p = mc.player;
		if (p == null) {
			return;
		}
		hidup(mc);
		Vec3 t = tengah(p, 1f);
		Vec3 arah = Vec3.directionFromRotation(-naik, p.getYRot() + putar);
		pos = sampai(p, t, t.add(arah.scale(jarak)));
		posLama = pos;
		gerak = Vec3.ZERO;
		tatap(t, pos);
	}

	private static void tatap(Vec3 t, Vec3 dari) {
		Vec3 d = t.subtract(dari);
		double datar = Math.sqrt(d.x * d.x + d.z * d.z);
		if (datar > 1.0e-3) {
			yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
		}
		pitch = Mth.clamp((float) -Math.toDegrees(Math.atan2(d.y, datar)), -90f, 90f);
	}

	/** jalan dari a ke b, berhenti sedikit sebelum blok */
	private static Vec3 sampai(LocalPlayer p, Vec3 a, Vec3 b) {
		Vec3 d = b.subtract(a);
		double l = d.length();
		if (l < 1.0e-5) {
			return a;
		}
		Vec3 n = d.scale(1.0 / l);
		HitResult h = p.level().clip(new ClipContext(a, b.add(n.scale(TEBAL)), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, p));
		if (h.getType() == HitResult.Type.MISS) {
			return b;
		}
		return a.add(n.scale(Math.max(0.0, h.getLocation().distanceTo(a) - TEBAL)));
	}

	/** usapan layar / mouse: muter kamera, bukan karakter */
	public static void tengok(double dx, double dy) {
		if (!kunci) {
			yaw += (float) dx * 0.15f;
			pitch = Mth.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
		}
	}

	private static double sumbu(boolean maju, boolean mundur) {
		return (maju ? 1.0 : 0.0) - (mundur ? 1.0 : 0.0);
	}

	public static void tick(Minecraft mc) {
		if (!nyala) {
			return;
		}
		LocalPlayer p = mc.player;
		// kena pukul atau mati: balikin kendali ke karakter
		if (p == null || p.hurtTime > 0 || !p.isAlive()) {
			mati(mc);
			return;
		}
		if (mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
			mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		}
		posLama = pos;
		Vec3 mau = Vec3.ZERO;
		if (mc.screen == null) {
			Options o = mc.options;
			double f = sumbu(o.keyUp.isDown(), o.keyDown.isDown()), s = sumbu(o.keyLeft.isDown(), o.keyRight.isDown()), u = sumbu(o.keyJump.isDown(), o.keyShift.isDown());
			double a = Math.toRadians(yaw), sin = Math.sin(a), cos = Math.cos(a);
			mau = new Vec3(s * cos - f * sin, u, f * cos + s * sin);
			if (mau.lengthSqr() > 1.0) {
				mau = mau.normalize();
			}
			mau = mau.scale(laju / 20.0 * (o.keySprint.isDown() ? 2.0 : 1.0));
		}
		// ngegas dan ngerem pelan, biar gerakannya kayak kamera film
		gerak = gerak.add(mau.subtract(gerak).scale(0.35));
		if (gerak.lengthSqr() < 1.0e-7) {
			gerak = Vec3.ZERO;
			return;
		}
		// per sumbu, jadi nyusur tembok dan bukan nyangkut
		Vec3 q = sampai(p, pos, pos.add(gerak.x, 0.0, 0.0));
		q = sampai(p, q, q.add(0.0, gerak.y, 0.0));
		q = sampai(p, q, q.add(0.0, 0.0, gerak.z));
		Vec3 t = tengah(p, 1f), d = q.subtract(t);
		if (d.length() > JAUH) {
			q = t.add(d.normalize().scale(JAUH));
		}
		pos = q;
	}

	/** dipanggil pas kamera ditaruh tiap frame */
	public static Vec3 posisi(float partialTick) {
		Vec3 q = posLama.lerp(pos, partialTick);
		LocalPlayer p = Minecraft.getInstance().player;
		if (kunci && p != null) {
			tatap(tengah(p, partialTick), q);
		}
		return q;
	}

	public static float yaw() {
		return yaw;
	}

	public static float pitch() {
		return pitch;
	}
}
