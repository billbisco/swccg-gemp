package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Firepower */
public class Card_601_036_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speeder", "1_149"); // Luke's X-34 Landspeeder
                    put("luke", "1_19"); // Luke Skywalker
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "601_36"); // Firepower
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("tatooine", "1_289"); // Tatooine
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FirepowerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Firepower", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_D);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Luke 'reacts' from the Dark Side starting location to a battle at Mos Eisley during Dark Side's turn. */
    private int GetForceLostToMovingFrom(boolean occupied) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("speeder"));
        scn.BoardAsPilot(scn.GetLSCard("speeder"), scn.GetLSCard("luke"));
        if (occupied)
            scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSCard("eisley"), scn.GetDSCard("trooper2"), scn.GetLSCard("rebel"));
        scn.EnsureDSForcePile(2);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("eisley"));
        PassUntilActionAvailable(scn, scn.LS, scn.GetLSCard("speeder"));
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("speeder"), "react");
        scn.LSChooseCard(scn.GetDSCard("eisley"));
        scn.PassAllResponses();
        if (occupied) {
            scn.LSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertAtLocation(scn.GetDSCard("eisley"), scn.GetLSCard("speeder"));
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void FirepowerMakesOpponentLoseTwoForceForMovingFromLocationYouOccupyDuringYourTurn() {
        assertEquals(2, GetForceLostToMovingFrom(true));
        assertEquals(0, GetForceLostToMovingFrom(false));
    }

    /** Light Side deploys a Rebel Trooper and starts no battle; returns at the end of that turn. */
    private VirtualTableScenario GetToEndOfOpponentsTurn(boolean controlSystem, boolean deploy) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        if (controlSystem)
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rebel"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("trooper2"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        if (deploy) {
            scn.LSDeployCardAndPassResponses(scn.GetLSCard("rebel"), scn.GetLSStartingLocation());
            scn.DSPass();
        }
        scn.SkipToPhase(Phase.DRAW);
        scn.LSPass();
        scn.DSPass();
        return scn;
    }

    @Test
    public void FirepowerMayRetrieveOneForceAtEndOfOpponentsTurn() {
        var scn = GetToEndOfOpponentsTurn(true, true);
        PassUntilActionAvailable(scn, scn.DS, scn.GetDSCard("card"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSLostPileCount());
    }

    @Test
    public void FirepowerRetrievesNothingWithoutBattlegroundSystemOrIfOpponentDeployedNoCardWithAbility() {
        for (boolean controlSystem : new boolean[]{true, false}) {
            var scn = GetToEndOfOpponentsTurn(controlSystem, !controlSystem);
            while (!scn.AwaitingDSActivatePhaseActions()) {
                assertFalse(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card")));
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
            assertEquals(1, scn.GetDSLostPileCount());
        }
    }

    /** Passes optional responses until the player may use the given card. */
    private void PassUntilActionAvailable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        while (!(scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))) {
            assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
