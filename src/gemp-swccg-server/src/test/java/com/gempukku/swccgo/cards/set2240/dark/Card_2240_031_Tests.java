package com.gempukku.swccgo.cards.set2240.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.DeckInvalidException;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.formats.DefaultSwccgFormat;
import com.gempukku.swccgo.logic.vo.SwccgDeck;
import org.junit.BeforeClass;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/** Original Knowledge And Defense (V) (Dec 2009 sheet, up to 12 cards), a version of 1240_31. */
public class Card_2240_031_Tests {
    private static SwccgCardBlueprintLibrary library;

    @BeforeClass
    public static void setUpClass() {
        library = new SwccgCardBlueprintLibrary();
    }

    private VirtualTableScenario GetScenario(String effectId, int shieldCount) {
        var mine = new HashMap<String, String>();
        mine.put("effect", effectId);
        var theirs = new HashMap<String, String>();
        theirs.put("filler", "1_19");
        var shields = new StartingSetup() {
            @Override public HashMap<String, String> Cards() {
                var cards = new HashMap<String, String>();
                for (int i = 0; i < shieldCount; i++)
                    cards.put("s" + i, SHIELDS[i]);
                return cards;
            }
            @Override public void Setup(VirtualTableScenario scn) {
                // #1514: a bigger pool than the Starting Effect takes is legal; the player picks up to its number
                var d = scn.DSGetDecision();
                if (d != null && d.getText().contains("to stack under")) {
                    int max = Integer.parseInt(scn.DSGetADParamAsList("max").getFirst());
                    var chosen = new com.gempukku.swccgo.game.PhysicalCardImpl[max];
                    for (int i = 0; i < max; i++)
                        chosen[i] = scn.GetDSCard("s" + i);
                    scn.DSChooseCards(chosen);
                }
            }
        };
        return new VirtualTableScenario(theirs, mine, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, shields, VirtualTableScenario.Open);
    }

    private static SwccgDeck deck(String effectId, int shields) {
        SwccgDeck deck = new SwccgDeck("ood");
        deck.addCard(effectId);
        for (int i = 0; i < shields; i++)
            deck.addCardOutsideDeck(SHIELDS[i]);
        return deck;
    }

    private static final String[] SHIELDS = {"13_51", "13_52", "13_54", "13_61", "13_63", "13_66", "13_68", "13_72", "13_78", "13_81", "13_84", "13_86", "13_90"};

    @Test
    public void KnowledgeAndDefenseIsTheSameCardWithTheOldText() {
        LegacyVersionAsserts.assertVersionOf(library.getSwccgoCardBlueprint("1240_31"), library.getSwccgoCardBlueprint("2240_31"),
                "Deploy on table with up to 12 cards from outside your deck face-down under here. Four times per game, may play a Defensive Shield from here (as if from hand). Unless canceling your Interrupt, opponent may not play Recoil In Fear until the end of your first turn.",
                "1240_31", "", LocalDate.of(2009, 12, 7), LocalDate.of(2013, 4, 27));
    }

    private static int stackedUnder(String effectId, int shieldCount) {
        var scn = new Card_2240_031_Tests().GetScenario(effectId, shieldCount);
        scn.StartGame();
        var effect = scn.GetDSCard("effect");
        assertInZone(Zone.SIDE_OF_TABLE, effect);
        return scn.gameState().getStackedCards(effect).size();
    }

    @Test
    public void OriginalKnowledgeAndDefenseDeploysWithUpToTwelveCardsFromOutsideTheDeck() {
        //test1: 12 Defensive Shields outside the deck all go under the original
        //test2: with 13 (more than the original takes; legal since #1514) the player chooses 12
        //test3: the current card takes all 13
        assertEquals(12, stackedUnder("2240_31", 12)); //test1
        assertEquals(12, stackedUnder("2240_31", 13)); //test2
        assertEquals(13, stackedUnder("1240_31", 13)); //test3
    }

}
