package de.df.jutils.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;

import org.junit.jupiter.api.Test;

class BusyAnimationTest {

    private final BusyAnimation animation = new BusyAnimation(Duration.ofMillis(200), Duration.ofMillis(1000));

    @Test
    void veilFadesInLinearlyAndThenStaysOpaque() {
        assertEquals(0f, animation.veilOpacity(0));
        assertEquals(0.5f, animation.veilOpacity(100));
        assertEquals(1f, animation.veilOpacity(200));
        assertEquals(1f, animation.veilOpacity(5000));
    }

    @Test
    void veilIsInvisibleBeforeTheStart() {
        assertEquals(0f, animation.veilOpacity(-50));
    }

    @Test
    void spinnerTurnsOncePerRevolutionAndStartsOver() {
        assertEquals(0.0, animation.spinnerAngle(0));
        assertEquals(90.0, animation.spinnerAngle(250));
        assertEquals(0.0, animation.spinnerAngle(1000));
        assertEquals(180.0, animation.spinnerAngle(2500));
    }
}
