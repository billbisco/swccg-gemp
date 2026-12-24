package com.gempukku.swccgo.cards.set2240.dark;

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

/** Original Knowledge And Defense (V) (Dec 2009 sheet, up to 12 cards), a version of 1240_31. */
public class Card_2240_031_Tests {
    private static final String PLAY_SHIELD = "Play a Defensive Shield";

    private VirtualTableScenario scenario() {
        var light = new HashMap<String, String>();
        light.put("recoil", "4_58");
        light.put("filler", "1_19");
        var dark = new HashMap<String, String>();
        dark.put("kad", "2240_31");
        dark.put("interrupt", "1_234");
        dark.put("filler", "1_194");
        var shields = new StartingSetup() {
            @Override public HashMap<String, String> Cards() {
                var cards = new HashMap<String, String>();
                cards.put("a", "13_51"); cards.put("b", "13_52"); cards.put("c", "13_54");
                cards.put("d", "13_61"); cards.put("e", "13_63");
                return cards;
            }
            @Override public void Setup(VirtualTableScenario scn) { }
        };
        return new VirtualTableScenario(light, dark, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, shields, VirtualTableScenario.Open);
    }


    @Test
    public void KnowledgeAndDefenseVPlaysOnlyDefensiveShieldsFromUnderItFourTimesPerGame() {
        var scn = scenario();
        scn.StartGame();
        var kad = scn.GetDSCard("kad");
        assertInZone(Zone.SIDE_OF_TABLE, kad);
        // A non-shield placed under it may not be played from here.
        scn.StackCardsOn(kad, scn.GetDSCard("interrupt"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        for (var key : new String[]{"a", "b", "c", "d"}) {
            assertTrue(scn.DSCardActionAvailable(kad, PLAY_SHIELD));
            scn.DSUseCardAction(kad, PLAY_SHIELD);
            assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("interrupt")));
            scn.DSChooseCard(scn.GetDSCard(key));
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard(key));
            if (scn.LS.equals(scn.GetDecidingPlayer())) scn.LSPass();
        }
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetDSCard("e"));
        assertFalse(scn.DSCardActionAvailable(kad, PLAY_SHIELD));
    }

    @Test
    public void KnowledgeAndDefenseOpponentMayNotPlayRecoilInFearUntilTheEndOfYourFirstTurn() {
        var scn = scenario();
        scn.StartGame();
        var recoil = scn.GetLSCard("recoil");
        scn.MoveCardsToLSHand(recoil, scn.GetLSCard("filler"));
        scn.MoveCardsToDSHand(scn.GetDSCard("filler"));
        var q = scn.game().getModifiersQuerying();
        // During Dark Side's first turn (the game starts in it): blocked, even when Light Side gets to act.
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        assertEquals(1, scn.gameState().getPlayersLatestTurnNumber(scn.DS));
        assertTrue(q.hasGameTextModification(scn.gameState(), recoil, ModifyGameTextType.RECOIL_IN_FEAR__MAY_NOT_BE_PLAYED_EXCEPT_TO_CANCEL_INTERRUPT));
        scn.DSPass();
        assertEquals(scn.LS, scn.GetDecidingPlayer());
        assertFalse(scn.LSCardPlayAvailable(recoil));
        // After Dark Side's first turn: allowed again.
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        assertFalse(q.hasGameTextModification(scn.gameState(), recoil, ModifyGameTextType.RECOIL_IN_FEAR__MAY_NOT_BE_PLAYED_EXCEPT_TO_CANCEL_INTERRUPT));
        assertTrue(scn.LSCardPlayAvailable(recoil));
    }

    private static SwccgCardBlueprintLibrary library;

    @BeforeClass
    public static void setUpClass() {
        library = new SwccgCardBlueprintLibrary();
    }

    private VirtualTableScenario GetVersionScenario(String effectId, int shieldCount) {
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
                // a bigger pool than the Starting Effect takes is legal; the player picks up to its number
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
        var scn = new Card_2240_031_Tests().GetVersionScenario(effectId, shieldCount);
        scn.StartGame();
        var effect = scn.GetDSCard("effect");
        assertInZone(Zone.SIDE_OF_TABLE, effect);
        return scn.gameState().getStackedCards(effect).size();
    }

    @Test
    public void KnowledgeAndDefenseOriginalKnowledgeAndDefenseDeploysWithUpToTwelveCardsFromOutsideTheDeck() {
        //test1: 12 Defensive Shields outside the deck all go under the original
        //test2: with 13 (more than the original takes; legal ) the player chooses 12
        //test3: the current card takes all 13
        assertEquals(12, stackedUnder("2240_31", 12)); //test1
        assertEquals(12, stackedUnder("2240_31", 13)); //test2
        assertEquals(13, stackedUnder("1240_31", 13)); //test3
    }

    private VirtualTableScenario GetPrintedScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("knowledge", "2240_31");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void KnowledgeAndDefenseStatsIconsAndKeywordsAreCorrect() {
        var scn = GetPrintedScenario();
        var card = scn.GetDSCard("knowledge").getBlueprint();

        assertEquals("Knowledge And Defense", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
            add(Icon.LEGACY_BLOCK_4);
        }});
    }

}
