package com.gempukku.swccgo.game.formats;

import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Premiere - Enhanced Jabba's Palace. Refs swccg-guild/work 1517.
 */
public class PremiereEjpFormatTests {
    private static final List<Integer> EJP_SETS = List.of(
            1, 2, 3, 4, 5, 6, 7, 8, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110);
    private static final List<Integer> ENDOR_SETS = List.of(
            1, 2, 3, 4, 5, 6, 7, 8, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110);

    private static SwccgoFormatLibrary formats;

    @BeforeClass
    public static void setUpClass() {
        formats = new SwccgoFormatLibrary(new SwccgCardBlueprintLibrary());
    }

    @Test
    public void PremiereEjpAcceptsSet110AndRejectsSet9AndSet111() throws Exception {
        SwccgFormat format = formats.getFormat("premiere_ejp");
        assertEquals("Premiere - Enhanced Jabba's Palace", format.getName());
        assertEquals(EJP_SETS, format.getValidSets());
        assertTrue(format.getBannedCards().isEmpty());
        assertTrue(formats.getHallFormats().containsKey("premiere_ejp"));

        format.validateCard("110_1", false);
        assertRejected(format, "9_1");
        assertRejected(format, "111_1");

        SwccgFormat endor = formats.getFormat("premiere_endor");
        assertEquals("Premiere - Endor", endor.getName());
        assertEquals(ENDOR_SETS, endor.getValidSets());
    }

    private static void assertRejected(SwccgFormat format, String blueprintId) {
        try {
            format.validateCard(blueprintId, false);
            fail("premiere_ejp accepted " + blueprintId);
        } catch (DeckInvalidException expected) {
            assertTrue(expected.getMessage(), expected.getMessage().contains("from set banned"));
            assertFalse(format.getValidSets().contains(Integer.valueOf(blueprintId.substring(0, blueprintId.indexOf('_')))));
        }
    }
}
