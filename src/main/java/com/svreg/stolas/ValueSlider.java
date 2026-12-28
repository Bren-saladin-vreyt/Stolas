package com.svreg.stolas;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;

/** slider angka umum: geser buat ganti nilai, tulisan di tengah nunjukin nilainya */
public class ValueSlider extends AbstractSliderButton {
	private final double min, max, step;
	private final DoubleSupplier getter;
	private final DoubleConsumer setter;
	private final DoubleFunction<String> label;

	public ValueSlider(int x, int y, int w, int h, double min, double max, double step,
					   DoubleSupplier getter, DoubleConsumer setter, DoubleFunction<String> label) {
		super(x, y, w, h, Component.empty(), clamp01((getter.getAsDouble() - min) / (max - min)));
		this.min = min;
		this.max = max;
		this.step = step;
		this.getter = getter;
		this.setter = setter;
		this.label = label;
		updateMessage();
	}

	private static double clamp01(double v) {
		return Math.max(0.0, Math.min(1.0, v));
	}

	private double real() {
		double v = min + this.value * (max - min);
		return Math.round(v / step) * step;
	}

	/** samain lagi dengan nilai aslinya (dipanggil pas slider lain ngubah nilai ini) */
	public void sync() {
		this.value = clamp01((getter.getAsDouble() - min) / (max - min));
		updateMessage();
	}

	@Override
	protected void updateMessage() {
		this.setMessage(Component.literal(label.apply(real())));
	}

	@Override
	protected void applyValue() {
		setter.accept(real());
	}
}
