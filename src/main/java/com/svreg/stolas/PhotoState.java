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
	/** suasana pilihan dari shader Nerub-D-Wind (indeks di Moods), -1 = ikut hari dunia */
	public static volatile int senja = -1;
	public static volatile int malam = -1;
	/** hari dunia yang dipakai jam visual (nentuin suasana dan bentuk bulan) */
	public static volatile long day = 0;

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
		senja = -1;
		malam = -1;
		day = 0;
		grid = false;
		bars = false;
		hideHud = false;
	}

	/** geser jam: harinya tetap. realDay = hari asli dunia, dipakai selama belum ada suasana yang dipilih */
	public static void setTime(long t, long realDay) {
		if (senja < 0 && malam < 0) {
			day = realDay;
		}
		time = t;
		timeOn = true;
	}

	/** pilih senja: langsung loncat ke jam senja. Malam yang udah dipilih tetap ikut */
	public static void pickSenja(int s, long realDay) {
		senja = s;
		applyMood(Moods.JAM_SENJA, realDay);
	}

	/** pilih malam: langsung loncat ke tengah malam. Senja yang udah dipilih tetap ikut */
	public static void pickMalam(int m, long realDay) {
		malam = m;
		applyMood(Moods.JAM_MALAM, realDay);
	}

	private static void applyMood(long t, long realDay) {
		day = senja < 0 && malam < 0 ? realDay : Moods.cariHari(senja, malam);
		time = t;
		timeOn = true;
	}

	/** jam lengkap buat dunia: hari + jam */
	public static long dayTime() {
		return day * 24000L + time;
	}

	/** tick Minecraft -> "06:00" */
	public static String clock(long ticks) {
		long t = Math.floorMod(ticks, 24000L);
		long h = (t / 1000 + 6) % 24;
		long m = (t % 1000) * 60 / 1000;
		return String.format("%02d:%02d", h, m);
	}
}
