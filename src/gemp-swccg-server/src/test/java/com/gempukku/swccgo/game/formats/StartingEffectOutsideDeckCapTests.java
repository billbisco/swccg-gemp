package com.gempukku.swccgo.game.formats;

import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.BeforeClass;
import org.junit.Test;


/**
 * swccg-guild/work#1514 (Bill, 7 Dec 2026): deck validation does not cap the Defensive Shields outside the deck at the
 * Starting Effect's number (PR #235 had: originals 10, Legacy Virtual 15). The number applies in game only, when the
 * player picks the shields to stack (StartingEffectStackChoiceTests).
 */
public class StartingEffectOutsideDeckCapTests {
    private static SwccgCardBlueprintLibrary library;
    private static SwccgFormat openFormat;
    private static SwccgFormat legacyFormat;

    // Light: An Unusual Amount Of Fear; Dark: Fear Is My Ally
    private static final String LS_ORIGINAL_SE = "13_5";
    private static final String DS_ORIGINAL_SE = "13_69";
    // Modern Virtual — Light: Anger, Fear, Aggression (V); Dark: Knowledge And Defense (V)
    private static final String LS_VIRTUAL_SE = "200_35";
    private static final String DS_VIRTUAL_SE = "200_110";
    // Legacy Virtual — Light: Anger, Fear, Aggression (V); Dark: Knowledge And Defense (V)
    private static final String LS_LEGACY_VIRTUAL_SE = "601_39";
    private static final String DS_LEGACY_VIRTUAL_SE = "601_1";

    private static final String[] LS_SHIELDS = {
            "13_1", "13_3", "13_4", "13_6", "13_8",
            "13_15", "13_16", "13_22", "13_30", "13_35",
            "13_37", "13_38", "13_44", "13_47", "13_49",
            "13_50"
    };
    private static final String[] DS_SHIELDS = {
            "13_51", "13_52", "13_54", "13_61", "13_63",
            "13_66", "13_68", "13_72", "13_78", "13_81",
            "13_84", "13_86", "13_90", "13_95", "13_96",
            "13_98"
    };

    @BeforeClass
    public static void setUpClass() {
        library = new SwccgCardBlueprintLibrary();
        SwccgoFormatLibrary formats = new SwccgoFormatLibrary(library);
        openFormat = formats.getFormat("open");
        legacyFormat = formats.getFormat("legacy");
    }

    private static void valid(SwccgFormat format, SwccgDeck deck) throws DeckInvalidException {
        format.validateDeck(deck);
    }

    @Test
    public void AnUnusualAmountOfFearAllowsSixteenOutsideDeckShields() throws DeckInvalidException {
        valid(openFormat, lightDeckWithStartingEffect(LS_ORIGINAL_SE, 16));
    }

    @Test
    public void FearIsMyAllyAllowsSixteenOutsideDeckShields() throws DeckInvalidException {
        valid(openFormat, darkDeckWithStartingEffect(DS_ORIGINAL_SE, 16));
    }

    @Test
    public void AnUnusualAmountOfFearAllowsTenOutsideDeckShields() throws DeckInvalidException {
        valid(openFormat, lightDeckWithStartingEffect(LS_ORIGINAL_SE, 10));
    }

    @Test
    public void ModernVirtualStartingEffectsAllowSixteenOutsideDeckShields() throws DeckInvalidException {
        valid(openFormat, lightDeckWithStartingEffect(LS_VIRTUAL_SE, 16));
        valid(openFormat, darkDeckWithStartingEffect(DS_VIRTUAL_SE, 16));
    }

    @Test
    public void LegacyVirtualStartingEffectsAllowSixteenOutsideDeckShields() throws DeckInvalidException {
        valid(legacyFormat, lightDeckWithStartingEffect(LS_LEGACY_VIRTUAL_SE, 16));
        valid(legacyFormat, darkDeckWithStartingEffect(DS_LEGACY_VIRTUAL_SE, 16));
    }

    @Test
    public void OriginalStartingEffectAllowsNonShieldOutsideDeckToo() throws DeckInvalidException {
        SwccgDeck deck = lightDeckWithStartingEffect(LS_ORIGINAL_SE, 16);
        deck.addCardOutsideDeck("200_16"); // The Mythrol (non-shield OOD)
        valid(openFormat, deck);
    }

    private static SwccgDeck lightDeckWithStartingEffect(String startingEffectId, int shieldCount) {
        SwccgDeck deck = new SwccgDeck("test-ls");
        deck.addCard(startingEffectId);
        deck.addCard("5_079"); // starting location filler slot
        for (int i = 0; i < 58; i++) {
            deck.addCard("1_28");
        }
        for (int i = 0; i < shieldCount; i++) {
            deck.addCardOutsideDeck(LS_SHIELDS[i]);
        }
        return deck;
    }

    private static SwccgDeck darkDeckWithStartingEffect(String startingEffectId, int shieldCount) {
        SwccgDeck deck = new SwccgDeck("test-ds");
        deck.addCard(startingEffectId);
        deck.addCard("12_176");
        for (int i = 0; i < 58; i++) {
            deck.addCard("1_194");
        }
        for (int i = 0; i < shieldCount; i++) {
            deck.addCardOutsideDeck(DS_SHIELDS[i]);
        }
        return deck;
    }
}
