package com.svreg.stolas;

/**
 * Suasana harian Tasogare. Shader-nya milih senja dan malam dari nomor hari dunia, jadi buat dapet suasana tertentu
 * kita tinggal cari hari yang cocok. Hitungannya HARUS sama persis dengan lib/mood.glsl (moodInit dan nightInit):
 * kalau jadwal di shader diganti, ganti juga di sini.
 */
public final class Moods {
	public static final String[] SENJA = {"Klasik", "Persik", "Mawar", "Zamrud", "Fantasi", "Bara", "Mimpi"};
	public static final String[] MALAM = {"Fantasi", "Tosca", "Hening", "Aurora", "Nebula"};

	/** jam yang paling pas buat masing-masing (tick) */
	public static final long JAM_SENJA = 11500, JAM_MALAM = 17500;

	private Moods() {
	}

	/** senja hari ke-d (indeks SENJA) */
	public static int senja(long d) {
		long c = Math.floorDiv(d, 20L);
		long s = Math.floorMod((d - c * 20) * (7 + 2 * Math.floorMod(c * 3 + 1, 4L)) + Math.floorMod(c * 7, 20L), 20L);
		return s < 6 ? 0 : s < 10 ? 1 : s < 13 ? 2 : s < 16 ? 3 : s < 18 ? 4 : s < 19 ? 5 : 6;
	}

	/** malam hari ke-d (indeks MALAM) */
	public static int malam(long d) {
		if (d > 0 && d % 8 == 0) {
			return 3; // Aurora, tiap bulan purnama
		}
		long c = Math.floorDiv(d, 20L);
		long s = Math.floorMod((d - c * 20) * (7 + 2 * Math.floorMod(c * 3 + 2, 4L)) + Math.floorMod(c * 11 + 3, 20L), 20L);
		return s < 7 ? 1 : s < 13 ? 0 : s < 18 ? 2 : 4;
	}

	/** hari pertama yang senja dan malamnya cocok (-1 = bebas). Semua pasangan ada */
	public static long cariHari(int senja, int malam) {
		for (long d = 0; d < 2000; d++) {
			if ((senja < 0 || senja(d) == senja) && (malam < 0 || malam(d) == malam)) {
				return d;
			}
		}
		return 0;
	}
}
