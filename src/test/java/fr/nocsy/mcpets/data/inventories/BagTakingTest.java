package fr.nocsy.mcpets.data.inventories;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class BagTakingTest {

    @Test
    void takesFromTheFrontAndSkipsOtherItems() {
        assertArrayEquals(new int[]{0, 3, 0, 2}, BagTaking.plan(new int[]{0, 3, 0, 64}, 5));
    }

    @Test
    void takesOnlyWhatIsThere() {
        assertArrayEquals(new int[]{1, 0, 2}, BagTaking.plan(new int[]{1, 0, 2}, 10));
    }

    @Test
    void takesNothingFromAnEmptyBagOrForNoAmount() {
        assertArrayEquals(new int[]{0, 0}, BagTaking.plan(new int[]{0, 0}, 4));
        assertArrayEquals(new int[]{0}, BagTaking.plan(new int[]{5}, 0));
        assertArrayEquals(new int[]{0}, BagTaking.plan(new int[]{5}, -1));
        assertArrayEquals(new int[0], BagTaking.plan(new int[0], 3));
    }
}
