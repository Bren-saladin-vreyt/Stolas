package com.svreg.stolas;

/**
 * Semua setelan foto yang lagi aktif. Nggak disimpen ke file: tiap masuk dunia mulai dari normal lagi,
 * biar nggak ada yang kaget FOV-nya aneh.
 */
public final class PhotoState {
	/** FOV pilihan sendiri (true) atau ikut setelan Minecraft (false) */
	public static volatile boolean fovOn = false;
	public static volatile float fov = 70f;

	/** kemiringan kamera (derajat), 0 = lurus */
	public static volatile float roll = 0f;

	/** kamera orang ketiga bebas: jarak dari kepala, putar kiri-kanan, naik-turun */
	public static volatile boolean orbitOn = false;
	public static volatile float distance = 4f;
	public static volatile float orbitYaw = 0f;
	public static volatile float orbitPitch = 0f;

	/** jam visual: waktu cuma berubah di layar kamu (server nggak ikut). Dalam tick, 0 = jam 06:00 */
	public static volatile boolean timeOn = false;
	public static volatile long time = 6000;

	/** bantuan komposisi */
	public static volatile boolean grid = false;
	public static volatile boolean bars = false;
	/** sembunyiin HUD (kayak F1) tapi bar sinematik & grid tetap kelihatan */
	public static volatile boolean hideHud = false;

	private PhotoState() {
	}

	public static void reset() {
		fovOn = false;
		fov = 70f;
		roll = 0f;
		orbitOn = false;
		distance = 4f;
		orbitYaw = 0f;
		orbitPitch = 0f;
		timeOn = false;
		time = 6000;
		grid = false;
		bars = false;
		hideHud = false;
	}

	/** tick Minecraft -> "06:00" */
	public static String clock(long ticks) {
		long t = Math.floorMod(ticks, 24000L);
		long h = (t / 1000 + 6) % 24;
		long m = (t % 1000) * 60 / 1000;
		return String.format("%02d:%02d", h, m);
	}
}
