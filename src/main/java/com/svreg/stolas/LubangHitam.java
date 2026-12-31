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
 * Suara lubang hitam: tiap malam Hening di shader Tasogare, dari arah lubang hitamnya kedengeran raungan jauh yang samar. Pas ditatap
 * raungannya menguat dan udara di sekeliling pemain ikut bergetar, terus mereda pelan pas buang muka. Posisinya HARUS sama dengan hC di lib/sky.glsl (nightSky, LUBANG_HITAM).
 */
public final class LubangHitam {
	/** arah lubang hitam di bola langit yang ikut muter sama matahari */
	private static final double CX = -0.6382, CY = -0.6183, CZ = 0.4587;
	/** sudut dari crosshair (derajat): di dalam PENUH suaranya penuh, di luar HILANG senyap */
	private static final double PENUH = 5.0, HILANG = 24.0;

	/** seberapa kenceng raungannya selama belum ditatap, dan sisa suaranya kalau ketutup blok */
	private static final float SAMAR = 0.13f, KETUTUP = 0.22f;

	private static final SoundEvent SUARA = suara("lubang_hitam"), RUANG = suara("ruang");
	private static final Path SETELAN = FabricLoader.getInstance().getConfigDir().resolve("stolas.properties");
	private static boolean nyala = bacaSetelan();
	private static Gema gema, ruang;
	/** hasil hitungan tick ini: arah lubang hitam, seberapa kelihatan (0-1), dan seberapa ditatap (0-1) */
	private static Vec3 arah = Vec3.ZERO;
	private static float kelihatan, ditatap;
	private static boolean tasogare;
	private static int cekShader;

	private LubangHitam() {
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
			gema = null;
			ruang = null;
			return;
		}
		// shader yang kepasang dibaca dari setelan Iris, tiap 3 detik: tanpa Tasogare nggak ada lubang hitamnya
		if (cekShader-- <= 0) {
			cekShader = 60;
			Properties iris = baca(FabricLoader.getInstance().getConfigDir().resolve("iris.properties"));
			tasogare = !"false".equals(iris.getProperty("enableShaders")) && iris.getProperty("shaderPack", "").toLowerCase().contains("tasogare");
		}
		kelihatan = 0f;
		ditatap = 0f;
		if (nyala && tasogare) {
			hitung(mc);
		}
		gema = putar(mc, gema, SUARA, true, kelihatan * (SAMAR + (1f - SAMAR) * ditatap));
		ruang = putar(mc, ruang, RUANG, false, kelihatan * ditatap * 0.55f);
	}

	private static Gema putar(Minecraft mc, Gema g, SoundEvent bunyi, boolean dariArah, float target) {
		if (target > 0.01f && (g == null || g.isStopped() || !mc.getSoundManager().isActive(g))) {
			g = new Gema(bunyi, dariArah);
			g.pindah(mc);
			mc.getSoundManager().play(g);
		}
		if (g != null) {
			g.target = target;
			g.pindah(mc);
		}
		return g;
	}

	private static void hitung(Minecraft mc) {
		Level level = mc.level;
		if (level.dimension() != Level.OVERWORLD) {
			return;
		}
		long waktu = level.getDayTime();
		if (Moods.malam(Math.floorDiv(waktu, 24000L)) != 2) {
			return; // cuma malam Hening
		}
		// tempat matahari, rumus Minecraft
		double f = Math.floorMod(waktu, 24000L) / 24000.0 - 0.25;
		f -= Math.floor(f);
		double a = (f + (0.5 - Math.cos(f * Math.PI) / 2.0 - f) / 3.0) * Math.PI * 2.0;
		double sx = -Math.sin(a), sy = Math.cos(a);
		// di shader dia muncul pelan-pelan antara -0.25 dan -0.38
		double k = halus((-sy - 0.25) / 0.13) * (1.0 - level.getRainLevel(1f));
		arah = new Vec3(CX * sx - CY * sy, CX * sy + CY * sx, CZ).normalize();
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
		double sudut = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, mc.player.getViewVector(1f).dot(arah)))));
		kelihatan = (float) k;
		ditatap = (float) halus((HILANG - sudut) / (HILANG - PENUH));
	}

	private static double halus(double x) {
		x = Math.max(0.0, Math.min(1.0, x));
		return x * x * (3.0 - 2.0 * x);
	}

	/** suara yang diulang terus. Volumenya ngejar target pelan-pelan, kayak suara jauh yang kebawa angin */
	private static final class Gema extends AbstractTickableSoundInstance {
		private final boolean dariArah;
		private float target;

		private Gema(SoundEvent bunyi, boolean dariArah) {
			super(bunyi, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
			this.dariArah = dariArah;
			this.looping = true;
			this.delay = 0;
			this.volume = 0f;
			this.relative = !dariArah;
			this.attenuation = SoundInstance.Attenuation.NONE;
		}

		/** sumbernya selalu di arah lubang hitam dari pemain: pas nengok, suaranya pindah telinga */
		private void pindah(Minecraft mc) {
			if (this.dariArah && mc.player != null) {
				Vec3 p = mc.player.getEyePosition().add(arah.scale(24.0));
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
