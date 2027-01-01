package com.gempukku.swccgo.cards.set1113.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1113_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("torpedoes", "1_158");
                    put("precise", "7_99");
                    put("planet", "1_121");
                }},
                new HashMap<>() {{
                    put("scan", "1113_16");
                    put("corridor", "1_286");
                    put("warroom", "1_287");
                    put("deathstar", "2_143");
                    put("star", "1_302");
                    put("tatooine", "1_289");
                    put("starting", "13_69");
                    put("grabber", "2_127");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                objectiveOutsideDeck("7_136"),
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ComScanDetectionStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scan").getBlueprint();

        assertEquals("ComScan Detection", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ComScanDetectionDeploysRelatedSystemWhenTwoRelatedUniqueSitesAreOnTable() {
        var scn = GetScenario();
        var scan = scn.GetDSCard("scan");
        var corridor = scn.GetDSCard("corridor");
        var warroom = scn.GetDSCard("warroom");
        var deathstar = scn.GetDSCard("deathstar");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(warroom);
        scn.MoveCardsToDSHand(scan);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(deathstar);

        assertTrue(scn.DSCardPlayAvailable(scan, "Deploy related system from Reserve Deck"));
        scn.DSPlayCard(scan, "Deploy related system from Reserve Deck");
        for (int i = 0; i < 20; i++) {
            if (deathstar.getZone() == Zone.LOCATIONS
                    && (scan.getZone() == Zone.USED_PILE || scan.getZone() == Zone.TOP_OF_USED_PILE)) {
                break;
            }
            if (scn.DSHasCardChoiceAvailable(deathstar)) {
                scn.DSChooseCard(deathstar);
                continue;
            }
            if (scn.DSDecisionAvailable("which side") || scn.DSDecisionAvailable("On which side")) {
                scn.DSChoose("Left");
                continue;
            }
            scn.PassAllResponses();
        }
        assertEquals(Zone.LOCATIONS, deathstar.getZone());
        assertInZone(Zone.USED_PILE, scan);
    }

    /** The Objective starts outside the deck, so that the game starts as usual; placeObjective puts it on table. */
    private static StartingSetup objectiveOutsideDeck(String id) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", id);
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    private void placeObjective(VirtualTableScenario scn, PhysicalCardImpl objective) {
        objective.setObjectiveDeploymentComplete(true);
        scn.MoveCardsToSideOfTable(objective);
    }

    @Test
    public void ComScanDetectionDeploysNothingWithOnlyOneSiteOfTheSystem() {
        var scn = GetScenario();
        var scan = scn.GetDSCard("scan");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.MoveCardsToDSHand(scan);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scan));
    }

    @Test
    public void ComScanDetectionPeeksAtAFaceDownCardAtALocation() {
        var scn = GetScenario();
        var scan = scn.GetDSCard("scan");
        var grabber = scn.GetDSCard("grabber");
        scn.StartGame();
        scn.StackCardsFaceDownOn(scn.GetLSStartingLocation(), grabber);
        scn.MoveCardsToDSHand(scan);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(scan, "Peek");
        scn.DSChooseCard(grabber);
        scn.PassAllResponses();
        scn.DSExpectDecision("Face-down card");
        scn.DSDismissRevealedCards();
        scn.PassAllResponses();
        assertInZone(Zone.STACKED_FACE_DOWN, grabber);
        assertInZone(Zone.TOP_OF_USED_PILE, scan);
    }

    /** The card itself excepts the Hidden Base indicator, which lies at the side of table: such cards count as on table. */
    @Test
    public void ComScanDetectionPeeksAtACardStackedFaceDownUnderACardAtTheSideOfTheTable() {
        var scn = GetScenario();
        var scan = scn.GetDSCard("scan");
        var starting = scn.GetDSCard("starting");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(starting);
        scn.StackCardsFaceDownOn(starting, scn.GetDSCard("grabber"));
        scn.MoveCardsToDSHand(scan);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(scan, "Peek");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("grabber")));
    }

    @Test
    public void ComScanDetectionMayNotPeekAtAHiddenBaseIndicator() {
        var scn = GetScenario();
        var scan = scn.GetDSCard("scan");
        var hidden = scn.GetLSCard("objective");
        scn.StartGame();
        placeObjective(scn, hidden);
        scn.StackCardsFaceDownOn(hidden, scn.GetLSCard("planet"));
        scn.MoveCardsToDSHand(scan);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scan));
    }

    @Test
    public void ComScanDetectionMayNotPeekAtAHiddenBaseIndicatorAfterTheObjectiveFlipped() {
        var scn = GetScenario();
        var scan = scn.GetDSCard("scan");
        var hidden = scn.GetLSCard("objective");
        scn.StartGame();
        placeObjective(scn, hidden);
        scn.StackCardsFaceDownOn(hidden, scn.GetLSCard("planet"));
        scn.gameState().flipCard(scn.game(), hidden, true);
        assertEquals("Systems Will Slip Through Your Fingers", hidden.getTitle());
        scn.MoveCardsToDSHand(scan);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scan));
    }

    /** Precise Hit reduces your Star Destroyer's power by 4 during a battle. */
    private boolean resetOfferedAfterPreciseHit(VirtualTableScenario scn) {
        var system = scn.GetDSCard("tatooine");
        var star = scn.GetDSCard("star");
        var precise = scn.GetLSCard("precise");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, star, scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("torpedoes"));
        scn.MoveCardsToLSHand(precise);
        scn.MoveCardsToDSHand(scn.GetDSCard("scan"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(1);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        scn.LSPlayCard(precise);
        scn.LSChooseCard(scn.GetLSCard("torpedoes"));
        scn.LSChooseCard(star);
        return offered(scn, scn.DS, scn.GetDSCard("scan"), "printed");
    }

    @Test
    public void ComScanDetectionResetsAJustReducedPowerToItsPrintedPower() {
        var scn = GetScenario();
        var star = scn.GetDSCard("star");
        assertTrue(resetOfferedAfterPreciseHit(scn));
        assertEquals(4, scn.GetPower(star));
        scn.DSPlayCard(scn.GetDSCard("scan"), "printed");
        scn.PassAllResponses();
        assertEquals(8, scn.GetPower(star));
    }

    @Test
    public void ComScanDetectionLeavesThePowerReducedWhenNotPlayed() {
        var scn = GetScenario();
        assertTrue(resetOfferedAfterPreciseHit(scn));
        scn.PassAllResponses();
        assertEquals(4, scn.GetPower(scn.GetDSCard("star")));
    }

    /** Passes optional responses until this response is offered to this player; false if there are none left. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 80; i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().contains("ptional response")) {
                return false;
            }
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, text)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
