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
	private int px, py, pw, ph;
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
		ph = 4 * ROW + 8;
		px = this.width / 2 - pw / 2;
		py = this.height - ph - 6;

		int gap = 6;
		int cw = (pw - gap * 3) / 2;
		int c1 = px + gap, c2 = px + gap * 2 + cw;
		int y = py + 4;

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
		this.addRenderableWidget(new ValueSlider(c2, y, cw, 20, 0, 23950, 50,
				() -> PhotoState.timeOn ? PhotoState.time : (this.minecraft.level != null ? Math.floorMod(this.minecraft.level.getDayTime(), 24000L) : 6000),
				v -> {
					PhotoState.time = (long) v;
					PhotoState.timeOn = true;
				},
				v -> PhotoState.timeOn ? "Jam: " + PhotoState.clock((long) v) : "Jam: Asli"));

		// baris 4: tombol
		y += ROW;
		int bw = (pw - gap * 7) / 6;
		int x = px + gap;
		camBtn = this.addRenderableWidget(Button.builder(Component.empty(), b -> {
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
		camBtn.setMessage(Component.literal(switch (this.minecraft.options.getCameraType()) {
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
