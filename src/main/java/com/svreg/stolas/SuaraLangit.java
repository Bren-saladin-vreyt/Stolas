package com.svreg.stolas;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Suara tamu malam: di shader Tasogare, tamu raksasa di langit punya suaranya sendiri. Dari arahnya kedengeran samar, pas ditatap
 * suaranya menguat dan udara di sekeliling pemain ikut bergetar, terus mereda pelan pas buang muka.
 */
public final class SuaraLangit {
	/**
	 * Satu tamu: malamnya (indeks Moods.MALAM), arahnya di bola langit (HARUS sama dengan hC / gC /
	 * pC di lib/sky.glsl), dan sudut dari crosshair (derajat): di dalam penuh suaranya penuh, di luar hilang tinggal samarnya.
	 */
	private static final class Tamu {
		private final int malam;
		private final double cx, cy, cz, penuh, hilang;
		private final SoundEvent sumber, udara;
		private final float kerasUdara;
		private Gema gema, ruang;
		private Vec3 arah = new Vec3(0.0, 1.0, 0.0);

		private Tamu(int malam, double cx, double cy, double cz, double penuh, double hilang, String sumber, String udara, float kerasUdara) {
			this.malam = malam;
			this.cx = cx;
			this.cy = cy;
			this.cz = cz;
			this.penuh = penuh;
			this.hilang = hilang;
			this.sumber = suara(sumber);
			this.udara = suara(udara);
			this.kerasUdara = kerasUdara;
		}
	}

	/** aurora diam di tempatnya: membentang dari cakrawala ke arah ini (mata angin, HARUS sama dengan F di auroraSky) sampai lewat atas kepala */
	private static final int MALAM_AURORA = 3;
	private static final double AURORA_X = -0.8, AURORA_Z = 0.6;

	/** nebula yang diam digeser ke selatan biar nggak kelewatan bulan (arah dunia, HARUS sama dengan PUTAR_NEBULA di lib/sky.glsl) */
	private static final int MALAM_NEBULA = 4;
	private static final Vec3 NEBULA = new Vec3(-0.3523, 0.6000, 0.7183).normalize();

	private static final Tamu[] TAMU = {
			new Tamu(2, -0.6382, -0.6183, 0.4587, 5.0, 24.0, "lubang_hitam", "ruang", 0.55f),
			new Tamu(0, -0.7189, -0.2440, 0.6508, 12.0, 36.0, "galaksi", "galaksi_ruang", 0.24f),
			new Tamu(4, -0.6000, -0.6400, 0.4800, 11.0, 34.0, "nebula", "nebula_ruang", 0.28f),
			new Tamu(3, AURORA_X, 0.0, AURORA_Z, 16.0, 52.0, "aurora", "aurora_ruang", 0.26f),
	};

	/** seberapa kenceng raungannya selama belum ditatap, dan sisa suaranya kalau ketutup blok */
	private static final float SAMAR = 0.13f, KETUTUP = 0.22f;

	private static final Path SETELAN = FabricLoader.getInstance().getConfigDir().resolve("stolas.properties");
	private static boolean nyala = bacaSetelan();
	/** hasil hitungan tick ini: seberapa kelihatan (0-1), dan seberapa ditatap (0-1) */
	private static float kelihatan, ditatap;
	private static boolean tasogare;
	/** setelan "Tamu Diam di Tempat" di shadernya: tamunya diam di tempatnya pas tengah malam (bawaan), atau ikut muter sama bintang */
	private static boolean diam = true;
	private static int cekShader;

	private SuaraLangit() {
	}

	private static SoundEvent suara(String nama) {
		return SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(Stolas.MOD_ID, nama));
	}

	public static boolean nyala() {
		return nyala;
	}

	public static void setNyala(boolean v) {
		nyala = v;
		Properties p = new Properties();
		p.setProperty("suaraLubangHitam", String.valueOf(v));
		try (Writer w = Files.newBufferedWriter(SETELAN)) {
			p.store(w, "Stolas");
		} catch (IOException e) {
			Stolas.LOG.warn("Setelan Stolas gagal disimpen", e);
		}
	}

	private static boolean bacaSetelan() {
		return !"false".equals(baca(SETELAN).getProperty("suaraLubangHitam"));
	}

	private static Properties baca(Path file) {
		Properties p = new Properties();
		if (Files.isRegularFile(file)) {
			try (Reader r = Files.newBufferedReader(file)) {
				p.load(r);
			} catch (IOException | IllegalArgumentException e) {
				Stolas.LOG.debug("Gagal baca {}", file, e);
			}
		}
		return p;
	}

	/** dipanggil tiap tick client */
	public static void tick(Minecraft mc) {
		if (mc.level == null || mc.player == null) {
			for (Tamu t : TAMU) {
				t.gema = null;
				t.ruang = null;
			}
			return;
		}
		// shader yang kepasang dibaca dari setelan Iris, tiap 3 detik: tanpa Tasogare nggak ada tamunya
		if (cekShader-- <= 0) {
			cekShader = 60;
			Properties iris = baca(FabricLoader.getInstance().getConfigDir().resolve("iris.properties"));
			tasogare = !"false".equals(iris.getProperty("enableShaders")) && iris.getProperty("shaderPack", "").toLowerCase().contains("tasogare");
			if (tasogare) {
				// Iris nyimpen setelan yang diubah pemain di samping berkas shadernya
				Path pilihan = FabricLoader.getInstance().getGameDir().resolve("shaderpacks").resolve(iris.getProperty("shaderPack", "") + ".txt");
				diam = !"false".equals(baca(pilihan).getProperty("TAMU_DIAM"));
			}
		}
		for (Tamu t : TAMU) {
			kelihatan = 0f;
			ditatap = 0f;
			if (nyala && tasogare) {
				hitung(mc, t);
			}
			t.gema = putar(mc, t.gema, t.sumber, t, kelihatan * (SAMAR + (1f - SAMAR) * ditatap));
			t.ruang = putar(mc, t.ruang, t.udara, null, kelihatan * ditatap * t.kerasUdara);
		}
	}

	private static Gema putar(Minecraft mc, Gema g, SoundEvent bunyi, Tamu dari, float target) {
		if (target > 0.01f && (g == null || g.isStopped() || !mc.getSoundManager().isActive(g))) {
			g = new Gema(bunyi, dari);
			g.pindah(mc);
			mc.getSoundManager().play(g);
		}
		if (g != null) {
			g.target = target;
			g.pindah(mc);
		}
		return g;
	}

	private static void hitung(Minecraft mc, Tamu t) {
		Level level = mc.level;
		if (level.dimension() != Level.OVERWORLD) {
			return;
		}
		long waktu = level.getDayTime();
		if (Moods.malam(Math.floorDiv(waktu, 24000L)) != t.malam) {
			return; // tiap tamu cuma datang di malamnya
		}
		// tempat matahari, rumus Minecraft
		double f = Math.floorMod(waktu, 24000L) / 24000.0 - 0.25;
		f -= Math.floor(f);
		double a = (f + (0.5 - Math.cos(f * Math.PI) / 2.0 - f) / 3.0) * Math.PI * 2.0;
		double sx = -Math.sin(a), sy = Math.cos(a);
		// di shader dia muncul pelan-pelan antara -0.25 dan -0.38
		double k = halus((-sy - 0.25) / 0.13) * (1.0 - level.getRainLevel(1f));
		if (diam) {
			// lahir pas malam udah gelap, pergi menjelang subuh (HARUS sama dengan umurTamu di lib/sky.glsl)
			double malam = Math.atan2(-sx, -sy);
			k = halus((1.20 - malam) / 0.12) * (1.0 - halus((-malam - 1.08) / 0.12)) * (1.0 - level.getRainLevel(1f));
		}
		Vec3 pandang = mc.player.getViewVector(1f);
		Vec3 arah;
		if (t.malam == MALAM_AURORA) {
			// suaranya datang dari bagian aurora yang paling dekat sama arah pandang
			double maju = pandang.x * AURORA_X + pandang.z * AURORA_Z;
			double tinggi = Math.max(Math.toRadians(15.0), Math.min(Math.toRadians(95.0), Math.atan2(pandang.y, maju)));
			if (pandang.y < 0.0) {
				tinggi = Math.toRadians(15.0);
			}
			Vec3 tujuan = new Vec3(AURORA_X * Math.cos(tinggi), Math.sin(tinggi), AURORA_Z * Math.cos(tinggi));
			arah = t.arah.lerp(tujuan, 0.15).normalize(); // geser pelan, jangan loncat telinga
		} else {
			if (diam) {
				sx = 0.0;
				sy = -1.0;
			}
			arah = diam && t.malam == MALAM_NEBULA ? NEBULA : new Vec3(t.cx * sx - t.cy * sy, t.cx * sy + t.cy * sx, t.cz).normalize();
		}
		t.arah = arah;
		// di dalam ruangan atau gua: senyap
		Vec3 mata = mc.player.getEyePosition();
		if (k <= 0.0 || arah.y < 0.0 || !level.canSeeSky(BlockPos.containing(mata))) {
			return;
		}
		// ketutup gunung atau pohon: tinggal sisanya
		HitResult kena = level.clip(new ClipContext(mata, mata.add(arah.scale(128.0)), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
		if (kena.getType() != HitResult.Type.MISS) {
			k *= KETUTUP;
		}
		double sudut = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, pandang.dot(arah)))));
		kelihatan = (float) k;
		ditatap = (float) halus((t.hilang - sudut) / (t.hilang - t.penuh));
	}

	private static double halus(double x) {
		x = Math.max(0.0, Math.min(1.0, x));
		return x * x * (3.0 - 2.0 * x);
	}

	/** suara yang diulang terus. Volumenya ngejar target pelan-pelan, kayak suara jauh yang kebawa angin */
	private static final class Gema extends AbstractTickableSoundInstance {
		/** tamu yang jadi sumbernya, null = suaranya ada di sekeliling pemain */
		private final Tamu dari;
		private float target;

		private Gema(SoundEvent bunyi, Tamu dari) {
			super(bunyi, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
			this.dari = dari;
			this.looping = true;
			this.delay = 0;
			this.volume = 0f;
			this.relative = dari == null;
			this.attenuation = SoundInstance.Attenuation.NONE;
		}

		/** sumbernya selalu di arah tamunya dari pemain: pas nengok, suaranya pindah telinga */
		private void pindah(Minecraft mc) {
			if (this.dari != null && mc.player != null) {
				Vec3 p = mc.player.getEyePosition().add(this.dari.arah.scale(24.0));
				this.x = p.x;
				this.y = p.y;
				this.z = p.z;
			}
		}

		@Override
		public boolean canStartSilent() {
			return true;
		}

		@Override
		public void tick() {
			float beda = this.target - this.volume;
			this.volume += beda * (beda > 0f ? 0.035f : 0.045f);
			if (this.target <= 0.01f && this.volume <= 0.006f) {
				this.stop();
			}
		}
	}
}
