package com.svreg.stolas;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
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
 * Suara lubang hitam: tiap malam Hening di shader Tasogare, lubang hitamnya "bersuara" pas ditatap. Makin pas crosshair-nya
 * makin kenceng, dan hilang pelan pas buang muka. Posisinya HARUS sama dengan hC di lib/sky.glsl (nightSky, LUBANG_HITAM).
 */
public final class LubangHitam {
	/** arah lubang hitam di bola langit yang ikut muter sama matahari */
	private static final double CX = -0.6382, CY = -0.6183, CZ = 0.4587;
	/** sudut dari crosshair (derajat): di dalam PENUH suaranya penuh, di luar HILANG senyap */
	private static final double PENUH = 5.0, HILANG = 24.0;

	private static final SoundEvent SUARA = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(Stolas.MOD_ID, "lubang_hitam"));
	private static final Path SETELAN = FabricLoader.getInstance().getConfigDir().resolve("stolas.properties");
	private static boolean nyala = bacaSetelan();
	private static Gema gema;
	private static boolean tasogare;
	private static int cekShader;

	private LubangHitam() {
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
			return;
		}
		// shader yang kepasang dibaca dari setelan Iris, tiap 3 detik: tanpa Tasogare nggak ada lubang hitamnya
		if (cekShader-- <= 0) {
			cekShader = 60;
			Properties iris = baca(FabricLoader.getInstance().getConfigDir().resolve("iris.properties"));
			tasogare = !"false".equals(iris.getProperty("enableShaders")) && iris.getProperty("shaderPack", "").toLowerCase().contains("tasogare");
		}
		float target = nyala && tasogare ? tatapan(mc) : 0f;
		if (target > 0.01f && (gema == null || gema.isStopped() || !mc.getSoundManager().isActive(gema))) {
			gema = new Gema();
			mc.getSoundManager().play(gema);
		}
		if (gema != null) {
			gema.target = target;
		}
	}

	/** 0 = nggak kelihatan / nggak ditatap, 1 = pas di crosshair */
	private static float tatapan(Minecraft mc) {
		Level level = mc.level;
		if (level.dimension() != Level.OVERWORLD) {
			return 0f;
		}
		long waktu = level.getDayTime();
		if (Moods.malam(Math.floorDiv(waktu, 24000L)) != 2) {
			return 0f; // cuma malam Hening
		}
		// tempat matahari, rumus Minecraft
		double f = Math.floorMod(waktu, 24000L) / 24000.0 - 0.25;
		f -= Math.floor(f);
		double a = (f + (0.5 - Math.cos(f * Math.PI) / 2.0 - f) / 3.0) * Math.PI * 2.0;
		double sx = -Math.sin(a), sy = Math.cos(a);
		// di shader dia muncul pelan-pelan antara -0.25 dan -0.38
		double k = halus((-sy - 0.25) / 0.13) * (1.0 - level.getRainLevel(1f));
		if (k <= 0.0) {
			return 0f;
		}
		Vec3 arah = new Vec3(CX * sx - CY * sy, CX * sy + CY * sx, CZ).normalize();
		double sudut = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, mc.player.getViewVector(1f).dot(arah)))));
		k *= halus((HILANG - sudut) / (HILANG - PENUH));
		if (k <= 0.0 || arah.y < 0.0) {
			return 0f;
		}
		// ketutup blok (atap, gunung, pohon): senyap
		Vec3 mata = mc.player.getEyePosition();
		HitResult kena = level.clip(new ClipContext(mata, mata.add(arah.scale(128.0)), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
		return kena.getType() == HitResult.Type.MISS ? (float) k : 0f;
	}

	private static double halus(double x) {
		x = Math.max(0.0, Math.min(1.0, x));
		return x * x * (3.0 - 2.0 * x);
	}

	/** suara yang diulang terus, volumenya ngejar target pelan-pelan biar nggak kaget */
	private static final class Gema extends AbstractTickableSoundInstance {
		private float target;

		private Gema() {
			super(SUARA, SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
			this.looping = true;
			this.delay = 0;
			this.volume = 0f;
			this.relative = true;
			this.attenuation = SoundInstance.Attenuation.NONE;
		}

		@Override
		public boolean canStartSilent() {
			return true;
		}

		@Override
		public void tick() {
			// naik sekitar 2,5 detik, turun sekitar 2 detik
			float beda = this.target - this.volume;
			this.volume += Math.max(-0.025f, Math.min(0.02f, beda));
			this.pitch = 0.94f + 0.06f * this.volume;
			if (this.target <= 0.01f && this.volume <= 0.005f) {
				this.stop();
			}
		}
	}
}
