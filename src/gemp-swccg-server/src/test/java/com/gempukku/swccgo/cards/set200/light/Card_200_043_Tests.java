package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Maneuvering Flaps */
public class Card_200_043_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_43"); // Maneuvering Flaps
                    put("luke", "200_7"); // Commander Luke Skywalker
                    put("rogue", "3_66"); // Rogue 1
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ManeuveringFlapsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Maneuvering Flaps", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    private void DeployBoth(String inHand, String inReserveDeck) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard(inHand), scn.GetLSCard("leia"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(inReserveDeck));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Reveal pilot or unpiloted combat vehicle");
        scn.LSChooseCard(scn.GetLSCard(inHand));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard(inReserveDeck));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rogue"));
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("rogue"), scn.GetLSCard("luke")));
    }

    @Test
    public void ManeuveringFlapsRevealsCombatVehicleFromHandToDeployMatchingPilotFromReserveDeckSimultaneouslyOrViceVersa() {
        DeployBoth("rogue", "luke");
        DeployBoth("luke", "rogue");
    }

    @Test
    public void ManeuveringFlapsMayNotBeSuspended() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().isProhibitedFromBeingSuspended(scn.gameState(), scn.GetLSCard("card")));
    }
}
