package model.entity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PartTest {

    @BeforeEach
    void resetCounter() {
        Part.resetCounter();
    }

    @Test
    void testAutoIncrementId() {
        Part p1 = new Part("A", 10, 5, 2, 1.0, 1, 50);
        Part p2 = new Part("B", 12, 6, 3, 1.2, 2, 55);

        assertEquals(1, p1.getId());
        assertEquals(2, p2.getId());
    }

    @Test
    void testAdvanceStage() {
        Part p = new Part("Test", 10, 5, 2, 1.0, 1, 50);

        // Default route: Lathe → HeatTreatment → Grinding → QualityControl
        assertEquals("Lathe", p.getNextStage());

        p.advanceStage();
        assertEquals("HeatTreatment", p.getNextStage());

        p.advanceStage();
        assertEquals("Grinding", p.getNextStage());
    }
}
