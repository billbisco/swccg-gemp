package com.gempukku.swccgo.cards.set2240.light;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.modifiers.ModifyGameTextType;
import com.gempukku.swccgo.logic.vo.SwccgDeck;

import org.junit.BeforeClass;
import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Anger, Fear, Aggression (V) (Dec 2009 sheet, up to 12 cards), a version of 1240_78. */
public class Card_2240_078_Tests {
    private static final String PLAY_SHIELD = "Play a Defensive Shield";

    private VirtualTableScenario scenario() {
        var light = new HashMap<String, String>();
        light.put("afa", "2240_78");
        light.put("interrupt", "1_105");
        light.put("filler", "1_19");
        var dark = new HashMap<String, String>();
        dark.put("uitf", "4_151");
        dark.put("filler", "1_194");
        var shields = new StartingSetup() {
            @Override public HashMap<String, String> Cards() {
                var cards = new HashMap<String, String>();
                cards.put("a", "13_1"); cards.put("b", "13_3"); cards.put("c", "13_4");
                cards.put("d", "13_6"); cards.put("e", "13_8");
                return cards;
            }
            @Override public void Setup(VirtualTableScenario scn) { }
        };
        return new VirtualTableScenario(light, dark, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                shields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }


    @Test
    public void AngerFearAggressionStatsIconsAndKeywordsAreCorrect() {
        var scn = scenario();
        var card = scn.GetLSCard("afa").getBlueprint();

        assertEquals("Anger, Fear, Aggression", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void AngerFearAggressionVPlaysOnlyDefensiveShieldsFromUnderItFourTimesPerGame() {
        var scn = scenario();
        scn.StartGame();
        var afa = scn.GetLSCard("afa");
        assertInZone(Zone.SIDE_OF_TABLE, afa);
        // A non-shield placed under it may not be played from here.
        scn.StackCardsOn(afa, scn.GetLSCard("interrupt"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (var key : new String[]{"a", "b", "c", "d"}) {
            assertTrue(scn.LSCardActionAvailable(afa, PLAY_SHIELD));
            scn.LSUseCardAction(afa, PLAY_SHIELD);
            assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("interrupt")));
            scn.LSChooseCard(scn.GetLSCard(key));
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard(key));
            if (scn.DS.equals(scn.GetDecidingPlayer())) scn.DSPass();
        }
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetLSCard("e"));
        assertFalse(scn.LSCardActionAvailable(afa, PLAY_SHIELD));
    }

    @Test
    public void AngerFearAggressionOpponentMayNotPlayUncertainIsTheFutureUntilTheEndOfYourFirstTurn() {
        var scn = scenario();
        scn.StartGame();
        var uitf = scn.GetDSCard("uitf");
        scn.MoveCardsToDSHand(uitf, scn.GetDSCard("filler"));
        scn.MoveCardsToLSHand(scn.GetLSCard("filler"));
        var q = scn.game().getModifiersQuerying();
        // During Light Side's first turn: blocked, even when Dark Side gets to act.
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        assertEquals(1, scn.gameState().getPlayersLatestTurnNumber(scn.LS));
        assertTrue(q.hasGameTextModification(scn.gameState(), uitf, ModifyGameTextType.UNCERTAIN_IS_THE_FUTURE__MAY_NOT_BE_PLAYED_EXCEPT_TO_CANCEL_INTERRUPT));
        scn.LSPass();
        assertEquals(scn.DS, scn.GetDecidingPlayer());
        assertFalse(scn.DSCardPlayAvailable(uitf));
        // After Light Side's first turn: allowed again.
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        assertFalse(q.hasGameTextModification(scn.gameState(), uitf, ModifyGameTextType.UNCERTAIN_IS_THE_FUTURE__MAY_NOT_BE_PLAYED_EXCEPT_TO_CANCEL_INTERRUPT));
        assertTrue(scn.DSCardPlayAvailable(uitf));
    }

    private static SwccgCardBlueprintLibrary library;

    @BeforeClass
    public static void setUpClass() {
        library = new SwccgCardBlueprintLibrary();
    }

    private VirtualTableScenario GetScenario(String effectId, int shieldCount) {
        var mine = new HashMap<String, String>();
        mine.put("effect", effectId);
        var theirs = new HashMap<String, String>();
        theirs.put("filler", "1_194");
        var shields = new StartingSetup() {
            @Override public HashMap<String, String> Cards() {
                var cards = new HashMap<String, String>();
                for (int i = 0; i < shieldCount; i++)
                    cards.put("s" + i, SHIELDS[i]);
                return cards;
            }
            @Override public void Setup(VirtualTableScenario scn) {
                //: a bigger pool than the Starting Effect takes is legal; the player picks up to its number
                var d = scn.LSGetDecision();
                if (d != null && d.getText().contains("to stack under")) {
                    int max = Integer.parseInt(scn.LSGetADParamAsList("max").getFirst());
                    var chosen = new com.gempukku.swccgo.game.PhysicalCardImpl[max];
                    for (int i = 0; i < max; i++)
                        chosen[i] = scn.GetLSCard("s" + i);
                    scn.LSChooseCards(chosen);
                }
            }
        };
        return new VirtualTableScenario(mine, theirs, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                shields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private static SwccgDeck deck(String effectId, int shields) {
        SwccgDeck deck = new SwccgDeck("ood");
        deck.addCard(effectId);
        for (int i = 0; i < shields; i++)
            deck.addCardOutsideDeck(SHIELDS[i]);
        return deck;
    }

    private static final String[] SHIELDS = {"13_1", "13_3", "13_4", "13_6", "13_8", "13_15", "13_16", "13_22", "13_30", "13_35", "13_37", "13_38", "13_44"};

    @Test
    public void AngerFearAggressionIsTheSameCardWithTheOldText() {
        LegacyVersionAsserts.assertVersionOf(library.getSwccgoCardBlueprint("1240_78"), library.getSwccgoCardBlueprint("2240_78"),
                "Deploy on table with up to 12 cards from outside your deck face-down under here. Four times per game, may play a Defensive Shield from here (as if from hand). Unless canceling your Interrupt, opponent may not play Uncertain Is The Future until the end of your first turn.",
                "1240_78", "", LocalDate.of(2009, 12, 7), LocalDate.of(2013, 4, 27));
    }

    private static int stackedUnder(String effectId, int shieldCount) {
        var scn = new Card_2240_078_Tests().GetScenario(effectId, shieldCount);
        scn.StartGame();
        var effect = scn.GetLSCard("effect");
        assertInZone(Zone.SIDE_OF_TABLE, effect);
        return scn.gameState().getStackedCards(effect).size();
    }

    @Test
    public void AngerFearAggressionOriginalAngerFearAggressionDeploysWithUpToTwelveCardsFromOutsideTheDeck() {
        //test1: 12 Defensive Shields outside the deck all go under the original
        //test2: with 13 (more than the original takes; legal since the player chooses 12
        //test3: the current card takes all 13
        assertEquals(12, stackedUnder("2240_78", 12)); //test1
        assertEquals(12, stackedUnder("2240_78", 13)); //test2
        assertEquals(13, stackedUnder("1240_78", 13)); //test3
    }
}
