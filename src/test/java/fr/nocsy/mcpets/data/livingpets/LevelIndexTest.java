package fr.nocsy.mcpets.data.livingpets;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LevelIndexTest {
    private static final double[] LEVELS = {0, 200, 700, 1700, 3700, 5200};

    @Test
    void reachesALevelExactlyAtItsThreshold() {
        assertEquals(0, LevelIndex.of(LEVELS, 199));
        assertEquals(1, LevelIndex.of(LEVELS, 200));
        assertEquals(4, LevelIndex.of(LEVELS, 5199));
        assertEquals(5, LevelIndex.of(LEVELS, 5200));
    }

    @Test
    void staysInsideTheLevels() {
        assertEquals(0, LevelIndex.of(LEVELS, 0));
        assertEquals(5, LevelIndex.of(LEVELS, 999999));
        assertEquals(0, LevelIndex.of(new double[]{100}, 5));
    }
}
