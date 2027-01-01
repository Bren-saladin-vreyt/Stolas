package com.svreg.stolas;

import net.minecraft.ChatFormatting;
import net.minecraft.client.CameraType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Locale;

/**
 * Panel foto: tekan K (atau Esc -> Stolas, atau /stolas). Nempel di bawah layar, dunia tetap kelihatan.
 * Semua efek tetap jalan pas panel ditutup, jadi: atur -> Tutup -> foto (F2). Balikin normal lewat Reset.
 */
public class PhotoScreen extends Screen {
	private static final int ROW = 22;
	/** halaman yang kebuka. Diinget selama game nyala */
	private static final int KAMERA = 0, BEBAS = 1, WAKTU = 2;
	private static int halaman = KAMERA;
	private int px, py, pw, ph;
	private ValueSlider jam, senja, malam;
	private Button camBtn, gridBtn, barsBtn, hudBtn;

	public PhotoScreen() {
		super(Component.literal("Stolas"));
	}

	private static String one(double v) {
		return String.format(Locale.ROOT, "%.1f", v);
	}

	@Override
	protected void init() {
		pw = Math.min(this.width - 12, 430);
		ph = (halaman == WAKTU ? 3 : 4) * ROW + 8;
		px = this.width / 2 - pw / 2;
		py = this.height - ph - 6;

		int gap = 6;
		int cw = (pw - gap * 3) / 2;
		int c1 = px + gap, c2 = px + gap * 2 + cw;
		int y = py + 4;

		// pilihan halaman, nempel di atas panel sebelah kanan
		tab(px + pw - 190, "Kamera", KAMERA);
		tab(px + pw - 126, "Free cam", BEBAS);
		tab(px + pw - 62, "Waktu", WAKTU);

		if (halaman == BEBAS) {
			halamanBebas(c1, c2, y, cw);
			y += 3 * ROW;
		} else if (halaman == WAKTU) {
			halamanWaktu(c1, c2, y, cw);
			y += 2 * ROW;
		} else {
			halamanKamera(c1, c2, y, cw);
			y += 3 * ROW;
		}
		tombol(y);
	}

	private void tab(int x, String nama, int ke) {
		Button b = this.addRenderableWidget(Button.builder(Component.literal(nama), q -> {
					halaman = ke;
					this.rebuildWidgets();
				})
				.pos(x, py - 18).size(62, 16)
				.build());
		b.active = halaman != ke;
	}

	private void halamanKamera(int c1, int c2, int y, int cw) {
		// baris 1: FOV, kemiringan
		this.addRenderableWidget(new ValueSlider(c1, y, cw, 20, 10, 120, 1,
				() -> PhotoState.fovOn ? PhotoState.fov : this.minecraft.options.fov().get(),
				v -> {
					PhotoState.fov = (float) v;
					PhotoState.fovOn = true;
				},
				v -> PhotoState.fovOn ? "FOV: " + (int) v : "FOV: Asli"));
		this.addRenderableWidget(new ValueSlider(c2, y, cw, 20, -45, 45, 1,
				() -> PhotoState.roll,
				v -> PhotoState.roll = (float) v,
				v -> "Kemiringan: " + (int) v + "°"));

		// baris 2: jarak, putar (kamera orang ketiga)
		y += ROW;
		this.addRenderableWidget(new ValueSlider(c1, y, cw, 20, 1, 16, 0.5,
				() -> PhotoState.distance,
				v -> {
					PhotoState.distance = (float) v;
					orbitTouched();
				},
				v -> PhotoState.orbitOn ? "Jarak: " + one(v) + " blok" : "Jarak: Asli"));
		this.addRenderableWidget(new ValueSlider(c2, y, cw, 20, -180, 180, 5,
				() -> PhotoState.orbitYaw,
				v -> {
					PhotoState.orbitYaw = (float) v;
					orbitTouched();
				},
				v -> "Putar: " + (int) v + "°"));

		// baris 3: tinggi kamera, jam visual
		y += ROW;
		this.addRenderableWidget(new ValueSlider(c1, y, cw, 20, -60, 60, 5,
				() -> PhotoState.orbitPitch,
				v -> {
					PhotoState.orbitPitch = (float) v;
					orbitTouched();
				},
				v -> "Tinggi: " + (int) v + "°"));
		jam = this.addRenderableWidget(sliderJam(c2, y, cw));
	}

	/** kamera lepas dari karakter: nyalain, tutup panelnya, terus terbang pakai tombol gerak */
	private void halamanBebas(int c1, int c2, int y, int cw) {
		this.addRenderableWidget(Button.builder(onOff("Free cam: ", FreeCam.nyala()), b -> {
					FreeCam.ganti(this.minecraft);
					this.rebuildWidgets();
				})
				.pos(c1, y).size(cw, 20)
				.tooltip(Tooltip.create(Component.literal("Kamera terbang sendiri, karakter diam. Tutup panel, terus: gerak = jalan, lompat = naik, jongkok = turun, lari = ngebut. Tombol J buat nyala-matiin.")))
				.build());
		this.addRenderableWidget(Button.builder(onOff("Kunci ke karakter: ", FreeCam.kunci), b -> {
					FreeCam.kunci = !FreeCam.kunci;
					this.rebuildWidgets();
				})
				.pos(c2, y).size(cw, 20)
				.tooltip(Tooltip.create(Component.literal("Kamera selalu ngadep karakter kamu. Jalan ke samping jadi muterin dia.")))
				.build());

		y += ROW;
		this.addRenderableWidget(new ValueSlider(c1, y, cw, 20, 1, 20, 0.5,
				() -> FreeCam.laju,
				v -> FreeCam.laju = (float) v,
				v -> "Laju: " + one(v) + " blok/dtk"));
		this.addRenderableWidget(new ValueSlider(c2, y, cw, 20, 1.5, 16, 0.5,
				() -> FreeCam.jarak,
				v -> FreeCam.jarak = (float) v,
				v -> "Jarak sudut: " + one(v) + " blok"));

		// sudut siap pakai, semuanya ngadep karakter
		y += ROW;
		String[] nama = {"Depan", "Serong", "Samping", "Belakang", "Atas", "Bawah"};
		float[] putar = {0f, 35f, 90f, 180f, 20f, 25f}, naik = {3f, 8f, 3f, 12f, 65f, -14f};
		int gap = 6, bw = (pw - gap * 7) / 6;
		for (int i = 0; i < nama.length; i++) {
			float p = putar[i], n = naik[i];
			this.addRenderableWidget(Button.builder(Component.literal(nama[i]), b -> {
						boolean baru = !FreeCam.nyala();
						FreeCam.sudut(this.minecraft, p, n);
						if (baru) {
							this.rebuildWidgets();
						}
					})
					.pos(c1 + i * (bw + gap), y).size(bw, 20)
					.build());
		}
	}

	/** jam + suasana harian shader Tasogare. Di shader lain yang ngaruh cuma jam dan bentuk bulannya */
	private void halamanWaktu(int c1, int c2, int y, int cw) {
		// baris 1: jam, selebar panel biar gampang digeser halus
		jam = this.addRenderableWidget(sliderJam(c1, y, c2 + cw - c1));

		// baris 2: senja, malam. Posisi 0 = ikut hari
		y += ROW;
		senja = this.addRenderableWidget(new ValueSlider(c1, y, cw, 20, 0, Moods.SENJA.length, 1,
				() -> PhotoState.senja + 1,
				v -> {
					PhotoState.pickSenja((int) v - 1, realDay());
					syncWaktu(senja);
				},
				v -> PhotoState.senja >= 0 ? "Senja: " + Moods.SENJA[PhotoState.senja] : "Senja: Ikut hari (" + Moods.SENJA[Moods.senja(shownDay())] + ")"));
		senja.setTooltip(Tooltip.create(Component.literal("Senja Harian shader Tasogare. Langsung loncat ke jam senja.")));
		malam = this.addRenderableWidget(new ValueSlider(c2, y, cw, 20, 0, Moods.MALAM.length, 1,
				() -> PhotoState.malam + 1,
				v -> {
					PhotoState.pickMalam((int) v - 1, realDay());
					syncWaktu(malam);
				},
				v -> PhotoState.malam >= 0 ? "Malam: " + Moods.MALAM[PhotoState.malam] : "Malam: Ikut hari (" + Moods.MALAM[Moods.malam(shownDay())] + ")"));
		malam.setTooltip(Tooltip.create(Component.literal("Malam Harian shader Tasogare. Langsung loncat ke tengah malam.")));
	}

	private ValueSlider sliderJam(int x, int y, int w) {
		return new ValueSlider(x, y, w, 20, 0, 23950, 50,
				() -> PhotoState.timeOn ? PhotoState.time : Math.floorMod(realTime(), 24000L),
				v -> PhotoState.setTime((long) v, realDay()),
				v -> PhotoState.timeOn ? "Jam: " + PhotoState.clock((long) v) : "Jam: Asli");
	}

	/** waktu asli dunia dari server, bukan jam visual */
	private long realTime() {
		return this.minecraft.level != null ? this.minecraft.level.getLevelData().getDayTime() : 6000L;
	}

	private long realDay() {
		return Math.floorDiv(realTime(), 24000L);
	}

	private long shownDay() {
		return PhotoState.timeOn ? PhotoState.day : realDay();
	}

	/** satu slider waktu digeser: yang lain ikut nyesuaiin tulisannya (yang lagi digeser jangan diganggu) */
	private void syncWaktu(ValueSlider kecuali) {
		for (ValueSlider s : new ValueSlider[]{jam, senja, malam}) {
			if (s != null && s != kecuali) {
				s.sync();
			}
		}
	}

	/** baris paling bawah: tombol, sama di dua halaman */
	private void tombol(int y) {
		int gap = 6;
		int bw = (pw - gap * 7) / 6;
		int x = px + gap;
		camBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
					if (FreeCam.nyala()) {
						FreeCam.mati(this.minecraft);
						this.rebuildWidgets();
						return;
					}
					CameraType next = switch (this.minecraft.options.getCameraType()) {
						case FIRST_PERSON -> CameraType.THIRD_PERSON_BACK;
						case THIRD_PERSON_BACK -> CameraType.THIRD_PERSON_FRONT;
						case THIRD_PERSON_FRONT -> CameraType.FIRST_PERSON;
					};
					this.minecraft.options.setCameraType(next);
					refresh();
				})
				.pos(x, y).size(bw, 20)
				.tooltip(Tooltip.create(Component.literal("Ganti sudut kamera. Jarak, Putar, dan Tinggi cuma ngaruh di orang ketiga.")))
				.build());
		x += bw + gap;
		gridBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
					PhotoState.grid = !PhotoState.grid;
					refresh();
				})
				.pos(x, y).size(bw, 20)
				.tooltip(Tooltip.create(Component.literal("Garis 3x3 buat bantu komposisi. Ikut kefoto, matiin sebelum jepret.")))
				.build());
		x += bw + gap;
		barsBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
					PhotoState.bars = !PhotoState.bars;
					refresh();
				})
				.pos(x, y).size(bw, 20)
				.tooltip(Tooltip.create(Component.literal("Bar hitam atas-bawah biar kerasa kayak film.")))
				.build());
		x += bw + gap;
		hudBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
					PhotoState.hideHud = !PhotoState.hideHud;
					refresh();
				})
				.pos(x, y).size(bw, 20)
				.tooltip(Tooltip.create(Component.literal("Sembunyiin hotbar, darah, dll (kayak F1), tapi bar sinematik tetap ada.")))
				.build());
		x += bw + gap;
		this.addRenderableWidget(Button.builder(Component.literal("Reset").withStyle(ChatFormatting.YELLOW), b -> {
					FreeCam.mati(this.minecraft);
					FreeCam.kunci = false;
					PhotoState.reset();
					this.rebuildWidgets();
				})
				.pos(x, y).size(bw, 20)
				.tooltip(Tooltip.create(Component.literal("Balikin semua ke normal")))
				.build());
		x += bw + gap;
		this.addRenderableWidget(Button.builder(Component.literal("Tutup"), b -> this.onClose())
				.pos(x, y).size(bw, 20)
				.tooltip(Tooltip.create(Component.literal("Tutup panel. Efek tetap jalan, tinggal foto pakai F2.")))
				.build());
		refresh();
	}

	/** geser slider orang ketiga: nyalain kamera bebas, dan pindah ke orang ketiga kalau masih orang pertama */
	private void orbitTouched() {
		FreeCam.mati(this.minecraft);
		PhotoState.orbitOn = true;
		if (this.minecraft.options.getCameraType() == CameraType.FIRST_PERSON) {
			this.minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
		}
		refresh();
	}

	private static Component onOff(String label, boolean v) {
		return Component.empty().append(Component.literal(label))
				.append(Component.literal(v ? "ON" : "OFF").withStyle(v ? ChatFormatting.GREEN : ChatFormatting.RED));
	}

	private void refresh() {
		if (camBtn == null) {
			return;
		}
		camBtn.setMessage(Component.literal(FreeCam.nyala() ? "Kamera: Bebas" : switch (this.minecraft.options.getCameraType()) {
			case FIRST_PERSON -> "Kamera: 1";
			case THIRD_PERSON_BACK -> "Kamera: Blkg";
			case THIRD_PERSON_FRONT -> "Kamera: Dpn";
		}));
		gridBtn.setMessage(onOff("Grid ", PhotoState.grid));
		barsBtn.setMessage(onOff("Bar ", PhotoState.bars));
		hudBtn.setMessage(Component.literal(PhotoState.hideHud ? "HUD: Sembunyi" : "HUD: Tampil"));
	}

	/** sengaja kosong: dunia nggak digelapin / diblur biar kelihatan hasil fotonya */
	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		g.fill(px, py, px + pw, py + ph, 0xB0101018);
		g.fill(px, py, px + pw, py + 1, 0xFFB98CFF);
		g.drawString(this.font, "Stolas", px + 4, py - 10, 0xFFB98CFF, true);
		super.render(g, mouseX, mouseY, delta);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
