package com.gempukku.swccgo.cards.set2200.dark;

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

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.Vb89VersionAsserts.assertSameCard;
import static com.gempukku.swccgo.cards.Vb89VersionAsserts.assertVersion;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Firepower: original version of 1200_1 (PC website card list (2012-07-21)). Anything Goes only. */
public class Card_2200_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("escape", "1_88");
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                    put("kessel", "1_126");
                    put("trooper", "1_28");
                    put("effect", "1_62");
                }},
                new HashMap<>() {{
                    put("firepower", "2200_1");
                    put("tie", "1_304");
                    put("star", "1_302");
                    put("vader", "1_168");
                    put("lost", "1_194");
                }},
                10, 10,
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
    public void FirepowerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("firepower").getBlueprint();

        assertEquals("Firepower", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_D);
        }});
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void FirepowerPlaysOnTable() {
        var scn = GetScenario();
        var firepower = scn.GetDSCard("firepower");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(firepower);
        assertInZone(Zone.SIDE_OF_TABLE, firepower);
    }

    private VirtualTableScenario withTwoSystems() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("firepower"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        return scn;
    }

    @Test
    public void FirepowerOpponentMovingFromALocationYouOccupyDuringYourTurnLosesTwoForce() {
        var scn = withTwoSystems();
        var tatooine = scn.GetLSCard("tatooine");
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("star"));
        scn.MoveCardsToLSHand(scn.GetLSCard("escape"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(tatooine, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPlayCard(scn.GetLSCard("escape"));
        scn.PassAllResponsesUntil("Force to lose");
        assertNotAtLocation(tatooine, scn.GetLSCard("xwing"));
        assertTrue(scn.AwaitingLSForceLossPayment());
        int before = scn.GetLSLostPileCount();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(before + 2, scn.GetLSLostPileCount());
    }

    @Test
    public void FirepowerOpponentMayMoveAwayDuringTheirOwnTurn() {
        var scn = withTwoSystems();
        var tatooine = scn.GetLSCard("tatooine");
        scn.MoveCardsToLocation(tatooine, scn.GetDSCard("star"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(scn.GetLSCard("xwing"), scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("kessel"), scn.GetLSCard("xwing"));
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertTrue(scn.AwaitingDSMovePhaseActions());
    }

    /** Opponent's turn ends; you control Marketplace and maybe the Tatooine system; opponent deployed the named card. */
    private VirtualTableScenario atEndOfOpponentsTurn(boolean system, String deployed) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("firepower"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        if (system) {
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("tie"));
        }
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost"));
        if (deployed != null) {
            scn.MoveCardsToLSHand(scn.GetLSCard(deployed));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        if (deployed != null) {
            scn.LSDeployCard(scn.GetLSCard(deployed));
            scn.LSChooseCard(scn.GetLSStartingLocation());
            scn.PassAllResponses();
        }
        scn.SkipToPhase(Phase.DRAW);
        scn.LSPass();
        scn.DSPass();
        return scn;
    }

    /** Passes through the end of the turn until you may retrieve; false if that never comes. */
    private boolean mayRetrieve(VirtualTableScenario scn) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("response")
                && !(scn.DSDecisionAvailable("response") && scn.DSActionAvailable("Retrieve 1 Force")); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn.DSDecisionAvailable("response") && scn.DSActionAvailable("Retrieve 1 Force");
    }

    @Test
    public void FirepowerYouMayRetrieveAtEndOfOpponentsTurnWithoutABattle() {
        var scn = atEndOfOpponentsTurn(true, "trooper");
        assertTrue(mayRetrieve(scn));
        scn.DSUseCardAction(scn.GetDSCard("firepower"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void FirepowerRetrievalMayBeDeclined() {
        var scn = atEndOfOpponentsTurn(true, "trooper");
        assertTrue(mayRetrieve(scn));
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void FirepowerNoRetrievalWithoutABattlegroundSystem() {
        var scn = atEndOfOpponentsTurn(false, "trooper");
        assertFalse(mayRetrieve(scn));
    }

    @Test
    public void FirepowerNoRetrievalUnlessOpponentDeployedACardWithAbility() {
        //test1: nothing deployed
        var scn = atEndOfOpponentsTurn(true, null);
        assertFalse(mayRetrieve(scn));
        //test2: only an Effect deployed
        scn = atEndOfOpponentsTurn(true, "effect");
        assertTrue(scn.GetLSCard("effect").getZone().isInPlay());
        assertFalse(mayRetrieve(scn));
    }

    @Test
    public void FirepowerNoRetrievalWhenOpponentInitiatedABattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("firepower"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSFiller(1));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("lost"));
        scn.MoveCardsToLSHand(scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("trooper"), scn.GetLSStartingLocation());
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        while (scn.AwaitingDSBattleDamagePayment()) {
            scn.DSPayRemainingBattleDamageFromReserveDeck();
        }
        scn.PassDamageSegmentActions();
        scn.SkipToPhase(Phase.DRAW);
        scn.LSPass();
        scn.DSPass();
        assertFalse(mayRetrieve(scn));
    }

    @Test
    public void FirepowerVersionIdentityAndText() {
        assertVersion("2200_1", "1200_1", "Firepower",
                "Plays on table. If opponent moves from a location you occupy during your turn, they lose 2 Force. At end of opponent's turn, if you control two battlegrounds (a site and system) and opponent deployed a card with ability and did not initiate a battle, you may retrieve 1 Force.",
                "", java.time.LocalDate.of(2012, 7, 21), java.time.LocalDate.of(2013, 5, 21));
        assertSameCard("2200_1", "1200_1");
    }



}
