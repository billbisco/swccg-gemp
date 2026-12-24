package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1116_066_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fury", "5_29");
                    put("luke", "1_19");
                    put("confront", "9_55");
                }},
                new HashMap<>() {{
                    put("shuttle", "1116_66");
                    put("vader", "1_168");
                    put("evazan", "1_172");
                    put("tatooine", "1_289");
                    put("alderaan", "1_281");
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
    public void VadersPersonalShuttleVStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("shuttle").getBlueprint();
        assertEquals("Vader's Personal Shuttle", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(3, bp.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, bp.getCardSubtype());
        assertEquals(2, bp.getPower(), scn.epsilon);
        assertEquals(3, bp.getManeuver(), scn.epsilon);
        assertEquals(5, bp.getHyperspeed(), scn.epsilon);
        assertEquals(2, bp.getDeployCost(), scn.epsilon);
        assertEquals(4, bp.getForfeit(), scn.epsilon);
        assertTrue(bp.hasPersona(Persona.VADERS_PERSONAL_SHUTTLE));
        scn.BlueprintModelTypeCheck(bp, new ArrayList<>() {{
                    add(ModelType.LAMBDA_CLASS_SHUTTLE);
                }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.SPECIAL_EDITION);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>());
    }

    private VirtualTableScenario shuttleAt(String system) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard(system));
        scn.MoveCardsToLocation(scn.GetDSCard(system), scn.GetDSCard("shuttle"));
        return scn;
    }

    private int costAboard(String character) {
        var scn = shuttleAt("tatooine");
        var card = scn.GetDSCard(character);
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        scn.DSChooseCard(scn.GetDSCard("shuttle"));
        for (int i = 0; i < 2 && scn.DSDecisionAvailable("capacity"); i++) {
            scn.DSChoose("Pilot");
        }
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetDSCard("shuttle"), card));
        return before - scn.GetDSForcePileCount();
    }

    @Test
    public void VadersPersonalShuttleVReducesDeployCostOfVaderAboardByThree() {
        assertEquals(3, costAboard("vader")); // printed 6
        assertEquals(printedCost("evazan"), costAboard("evazan"));
    }

    private int printedCost(String character) {
        return GetScenario().GetDSCard(character).getBlueprint().getDeployCost().intValue();
    }

    @Test
    public void VadersPersonalShuttleVHoldsTwoPilotsAndFourPassengers() {
        var scn = shuttleAt("tatooine");
        var shuttle = scn.GetDSCard("shuttle");
        assertEquals(2, shuttle.getBlueprint().getPilotCapacity());
        assertEquals(4, scn.GetPassengerCapacity(shuttle));
    }

    private int maneuver(String system, boolean vaderPilots) {
        var scn = shuttleAt(system);
        scn.BoardAsPilot(scn.GetDSCard("shuttle"), scn.GetDSCard(vaderPilots ? "vader" : "evazan"));
        return scn.GetManeuver(scn.GetDSCard("shuttle"));
    }

    @Test
    public void VadersPersonalShuttleVAddsTwoToManeuverOnlyWhileVaderPilotingAtBattleground() {
        assertEquals(5, maneuver("tatooine", true));
        assertEquals(3, maneuver("tatooine", false));
        assertEquals(3, maneuver("alderaan", true)); // no Light Side icons
    }

    /** Uncontrollable Fury on Vader, who does not battle during Dark Side's turn while Luke is on table. */
    private int lostToUncontrollableFury(String system, boolean vaderPilots) {
        var scn = shuttleAt(system);
        var vader = scn.GetDSCard("vader");
        if (vaderPilots) {
            scn.BoardAsPilot(scn.GetDSCard("shuttle"), vader);
        }
        else {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        }
        scn.AttachCardsTo(vader, scn.GetLSCard("fury"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        int before = scn.GetDSLostPileCount();
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetDSLostPileCount() - before;
    }

    @Test
    public void VadersPersonalShuttleVProtectsFromUncontrollableFuryOnlyWhileVaderPilotingAtBattleground() {
        assertEquals(0, lostToUncontrollableFury("tatooine", true));
        assertEquals(2, lostToUncontrollableFury("alderaan", true));
        assertEquals(2, lostToUncontrollableFury("tatooine", false));
    }

    /** You Must Confront Vader makes Dark Side lose 2 Force at the start of Light Side's turn unless Vader is at a battleground site. */
    private int lostToYouMustConfrontVader(String system) {
        var scn = shuttleAt(system);
        scn.BoardAsPilot(scn.GetDSCard("shuttle"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("confront"));
        int before = scn.GetDSLostPileCount();
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return scn.GetDSLostPileCount() - before;
    }

    @Test
    public void VadersPersonalShuttleVProtectsFromYouMustConfrontVaderOnlyWhileVaderPilotingAtBattleground() {
        assertEquals(0, lostToYouMustConfrontVader("tatooine"));
        assertEquals(2, lostToYouMustConfrontVader("alderaan"));
    }
}
