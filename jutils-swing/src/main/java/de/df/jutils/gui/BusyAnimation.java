package de.df.jutils.gui;

import java.time.Duration;

record BusyAnimation(Duration fadeIn, Duration revolution) {

    float veilOpacity(long elapsedMillis) {
        if (elapsedMillis <= 0) {
            return 0f;
        }
        long fade = fadeIn.toMillis();
        if (fade <= 0 || elapsedMillis >= fade) {
            return 1f;
        }
        return (float) elapsedMillis / fade;
    }

    double spinnerAngle(long elapsedMillis) {
        long period = revolution.toMillis();
        return 360.0 * Math.floorMod(elapsedMillis, period) / period;
    }
}
