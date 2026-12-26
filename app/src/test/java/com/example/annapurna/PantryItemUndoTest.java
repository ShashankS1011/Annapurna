// SPDX-License-Identifier: MIT
package com.example.annapurna;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class PantryItemUndoTest {

    private static final long EXPIRY = 1_800_000_000_000L;

    @Test
    public void copyPantryItem_keepsEveryFieldIncludingTheExpiryDate() {
        PantryItemEntity item = new PantryItemEntity("Rice", "2 kg", EXPIRY);
        item.setId(7);

        PantryItemEntity copy = GroceryGroupingHelper.copyPantryItem(item);

        assertNotSame(item, copy);
        assertEquals(7, copy.getId());
        assertEquals("Rice", copy.getName());
        assertEquals("2 kg", copy.getQuantity());
        assertTrue(copy.isAvailable());
        assertEquals(Long.valueOf(EXPIRY), copy.getExpiryDateMillis());
    }

    @Test
    public void copyPantryItem_keepsAMissingExpiryDateAsNull() {
        PantryItemEntity copy = GroceryGroupingHelper.copyPantryItem(new PantryItemEntity("Salt", "1 kg"));

        assertNull(copy.getExpiryDateMillis());
    }

    @Test
    public void copyPantryItem_keepsAnUnavailableItemUnavailable() {
        PantryItemEntity item = new PantryItemEntity("Ghee", "500 g");
        item.setAvailable(false);

        assertFalse(GroceryGroupingHelper.copyPantryItem(item).isAvailable());
    }

    @Test
    public void copyPantryItem_isIndependentOfTheOriginal() {
        PantryItemEntity item = new PantryItemEntity("Rice", "2 kg", EXPIRY);

        PantryItemEntity copy = GroceryGroupingHelper.copyPantryItem(item);
        item.setName("Changed");
        item.setExpiryDateMillis(null);

        assertEquals("Rice", copy.getName());
        assertEquals(Long.valueOf(EXPIRY), copy.getExpiryDateMillis());
    }

    @Test
    public void copyPantryItem_ofNullIsNull() {
        assertNull(GroceryGroupingHelper.copyPantryItem(null));
    }
}
