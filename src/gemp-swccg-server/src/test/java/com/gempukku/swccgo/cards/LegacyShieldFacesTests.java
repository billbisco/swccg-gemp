package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Virtual Shields: the destiny and the uniqueness dot of every id of sets 1200 and 2200 whose own picture shows its title
 * line, read from that picture (25 December 2026). 1200_x with a slip: Virtual Shields sheet, 21 May 2013.
 * 1200_19 to 1200_30 are slips for the lower half of a card (LegacyBatchDec24SecondVersionsTests). 2200_1002, 2200_1004 and
 * 2200_1012 are not here: the picture of the list they stand for is lost.
 */
public class LegacyShieldFacesTests {
    /** id, printed destiny, whether the title prints the dot */
    private static final Object[][] FACES = {
            {"1200_1", 0f, true}, {"2200_1", 3f, true}, {"2200_1001", 3f, true}, {"1200_2", 0f, true},
            {"2200_2", 5f, false}, {"1200_3", 0f, true}, {"1200_4", 0f, true}, {"2200_4", 3f, false},
            {"1200_5", 0f, true}, {"2200_5", 0f, true}, {"1200_6", 0f, true}, {"2200_6", 5f, true},
            {"2200_1006", 5f, true}, {"1200_7", 0f, true}, {"2200_7", 0f, true}, {"1200_8", 0f, true},
            {"1200_9", 0f, true}, {"1200_10", 0f, true}, {"1200_11", 0f, true}, {"2200_11", 0f, true},
            {"1200_12", 0f, true}, {"2200_12", 3f, false}, {"1200_13", 0f, true}, {"2200_13", 3f, true},
            {"1200_14", 0f, true}, {"2200_14", 0f, true}, {"1200_15", 0f, true}, {"2200_15", 0f, true},
            {"1200_16", 0f, true}, {"2200_16", 5f, true}, {"1200_17", 0f, true}, {"2200_17", 0f, true},
            {"1200_18", 0f, true}, {"2200_19", 5f, true}, {"2200_20", 5f, true}, {"2200_21", 4f, false},
            {"2200_22", 4f, true}, {"2200_23", 4f, true}, {"2200_24", 4f, true}, {"2200_25", 4f, true},
            {"2200_26", 5f, true}, {"2200_27", 3f, true}, {"2200_28", 5f, true}, {"2200_29", 4f, false},
            {"2200_30", 4f, true}, {"2200_31", 4f, true}
    };

    private static SwccgCardBlueprintLibrary library;

    @BeforeClass
    public static void setUpClass() {
        library = new SwccgCardBlueprintLibrary();
    }

    @Test
    public void ShieldsHaveTheDestinyAndTheDotOfTheirOwnPicture() {
        for (Object[] face : FACES) {
            String id = (String) face[0];
            SwccgCardBlueprint shield = library.getSwccgoCardBlueprint(id);
            assertNotNull(id, shield);
            assertEquals(id, (Float) face[1], shield.getDestiny(), 0.001f);
            assertEquals(id, (Boolean) face[2] ? Uniqueness.UNIQUE : Uniqueness.UNRESTRICTED, shield.getUniqueness());
        }
    }

    @Test
    public void CardImagesWithAnotherDestinyThanTheSlipAreOlderVersions() {
        for (String[] s : new String[][]{{"1200_1", "2200_1001"}, {"1200_6", "2200_6"}, {"1200_16", "2200_16"}}) {
            SwccgCardBlueprint slip = library.getSwccgoCardBlueprint(s[0]);
            SwccgCardBlueprint image = library.getSwccgoCardBlueprint(s[1]);
            assertEquals(s[0], image.getLegacyVersion().currentPrintingId());
            assertEquals(s[1], slip.getTitle(), image.getTitle());
            assertEquals(s[1], slip.getGameText(), image.getGameText());
        }
        assertEquals("2200_6", library.getBaseBlueprintId("2200_1006"));
    }
}
