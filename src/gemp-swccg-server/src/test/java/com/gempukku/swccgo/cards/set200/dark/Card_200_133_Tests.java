package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Conquest */
public class Card_200_133_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("stew", "1_72"); // Beru Stew
                    put("harvest", "1210_154"); // Harvest
                    put("xwing", "1_146"); // X-wing
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("card", "200_133"); // Conquest
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ConquestStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Conquest", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(8, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(8, card.getDeployCost(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    private VirtualTableScenario GetInterruptPlayed(boolean participating, String interrupt) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"), participating ? scn.GetDSCard("card") : scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("stew"), scn.GetLSCard("harvest"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetLSCard("tatooine"));
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard(interrupt));
        while (!scn.DSAnyDecisionsAvailable())
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void ConquestMayLoseForceToCancelInterruptDuringBattle() {
        var scn = GetInterruptPlayed(true, "stew");
        int lost = scn.GetDSLostPileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Cancel");
        while (!scn.AwaitingDSForceLossPayment())
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("stew"));
    }

    @Test
    public void ConquestMayNotCancelInterruptUnlessInBattle() {
        var scn = GetInterruptPlayed(false, "stew");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void ConquestMayNotCancelInterruptImmuneToSense() {
        var scn = GetInterruptPlayed(true, "harvest");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void ConquestMayAddSixPilotsEightPassengersTwoVehiclesAndFourTIEs() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("card"));
        assertEquals(6, scn.GetDSCard("card").getBlueprint().getPilotCapacity());
        assertEquals(8, scn.GetDSCard("card").getBlueprint().getPassengerCapacity());
        assertEquals(2, scn.GetDSCard("card").getBlueprint().getVehicleCapacity());
        assertEquals(4, scn.gameState().getAvailableStarfighterOrTIECapacity(scn.GetDSCard("card"), scn.GetDSCard("tie")));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetLSCard("tatooine")));
    }
}
