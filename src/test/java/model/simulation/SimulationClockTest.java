package model.simulation;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SimulationClockTest {

    @Test
    void testReset() {
        SimulationClock clock = SimulationClock.getInstance();
        clock.setTime(50.0);

        clock.reset();

        assertEquals(0.0, clock.getTime());
    }

    @Test
    void testAdvance() {
        SimulationClock clock = SimulationClock.getInstance();
        clock.reset(); // важно, чтобы тесты не влияли друг на друга

        clock.setTime(10.0);
        clock.advance(5.5);

        assertEquals(15.5, clock.getTime());
    }
}
