package fr.nocsy.mcpets.data.inventories;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BagSizeTest {

    @Test
    void growsAndShrinksWhenEverythingFits() {
        assertEquals(27, BagSize.fit(27, 9, 9));
        assertEquals(9, BagSize.fit(9, 27, 9));
    }

    @Test
    void keepsTheSizeWhenItemsWouldNotFit() {
        assertEquals(27, BagSize.fit(9, 27, 10));
    }
}
