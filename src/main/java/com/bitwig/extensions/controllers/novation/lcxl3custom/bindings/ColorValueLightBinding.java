package com.bitwig.extensions.controllers.novation.lcxl3custom.bindings;

import com.bitwig.extension.controller.api.ColorValue;
import com.bitwig.extension.controller.api.Parameter;
import com.bitwig.extensions.controllers.novation.lcxl3custom.control.LaunchLight;
import com.bitwig.extensions.controllers.novation.lcxl3custom.display.GradientColor;
import com.bitwig.extensions.controllers.novation.lcxl3custom.display.RgbColor;
import com.bitwig.extensions.framework.Binding;

/**
 * Encoder light that takes its colour from a Bitwig colour value (e.g. a send's effect channel colour or a
 * track colour) and scales its brightness with the parameter value.
 */
public class ColorValueLightBinding extends Binding<Parameter, LaunchLight> {

    private static final int STEPS = GradientColor.SEQ_N;
    private static final double FLOOR = 0.12;
    private static final RgbColor FALLBACK = new RgbColor(0x40, 0x40, 0x40);

    private GradientColor gradient = GradientColor.generateWithFloor(FALLBACK, STEPS, FLOOR);
    private int value;
    private boolean exists;

    public ColorValueLightBinding(final Parameter parameter, final ColorValue color, final LaunchLight target) {
        super(target.getLightId(), parameter, target);
        color.addValueObserver(this::handleColor);
        parameter.value().addValueObserver(STEPS, this::handleValue);
        parameter.exists().addValueObserver(this::handleExists);
    }

    private void handleColor(final float red, final float green, final float blue) {
        final RgbColor color = toRgb(red, green, blue);
        gradient = GradientColor.generateWithFloor(color, STEPS, FLOOR);
        update();
    }

    private static RgbColor toRgb(final float red, final float green, final float blue) {
        final int r = Math.round(red * 127);
        final int g = Math.round(green * 127);
        final int b = Math.round(blue * 127);
        if (r == 0 && g == 0 && b == 0) {
            // A black/unset colour would make the LED invisible
            return FALLBACK;
        }
        return new RgbColor(r, g, b);
    }

    private void handleValue(final int value) {
        this.value = Math.max(0, Math.min(STEPS - 1, value));
        update();
    }

    private void handleExists(final boolean exists) {
        this.exists = exists;
        update();
    }

    private void update() {
        if (isActive()) {
            sendColor();
        }
    }

    private void sendColor() {
        getTarget().sendRgbColor(exists ? gradient.getColor(value) : RgbColor.OFF);
    }

    @Override
    protected void deactivate() {
    }

    @Override
    protected void activate() {
        sendColor();
    }
}
