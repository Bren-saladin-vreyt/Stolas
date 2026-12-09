package com.svreg.stolas;

import net.minecraft.client.gui.GuiGraphics;

/** bar sinematik (letterbox 2.35:1) dan grid 3x3 */
public final class Overlay {
	private Overlay() {
	}

	public static void draw(GuiGraphics g) {
		int w = g.guiWidth(), h = g.guiHeight();
		if (PhotoState.bars) {
			int bar = Math.max(0, (int) ((h - w / 2.35f) / 2f));
			// layar HP udah lebar banget; kalau rasio 2.35 nggak nyisain bar, pakai bar tipis 8% biar tetap kerasa sinematik
			if (bar < h * 0.08f) {
				bar = (int) (h * 0.08f);
			}
			g.fill(0, 0, w, bar, 0xFF000000);
			g.fill(0, h - bar, w, h, 0xFF000000);
		}
		if (PhotoState.grid) {
			int c = 0x80FFFFFF;
			g.fill(w / 3, 0, w / 3 + 1, h, c);
			g.fill(w * 2 / 3, 0, w * 2 / 3 + 1, h, c);
			g.fill(0, h / 3, w, h / 3 + 1, c);
			g.fill(0, h * 2 / 3, w, h * 2 / 3 + 1, c);
		}
	}
}
