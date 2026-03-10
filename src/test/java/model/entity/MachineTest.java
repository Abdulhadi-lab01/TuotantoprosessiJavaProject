package model.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MachineTest {

    @Test
    void testConstructorAndGetters() {
        Machine m = new Machine("Lathe-1","Lathe",120.5,0.3,2.0,5.5,0.9);

        assertEquals("Lathe-1", m.getName());
        assertEquals("Lathe", m.getType());
        assertEquals(120.5, m.getSpeed());
        assertEquals(0.3, m.getFeed());
        assertEquals(2.0, m.getDepth());
        assertEquals(5.5, m.getPower());
        assertEquals(0.9, m.getEfficiency());
    }

    @Test
    void testMachineType() {
        Machine m = new Machine("Drill-2", "Drilling", 100, 0.2, 1.5, 4.0, 0.85);

        assertEquals("Drilling", m.getType());
    }
}
