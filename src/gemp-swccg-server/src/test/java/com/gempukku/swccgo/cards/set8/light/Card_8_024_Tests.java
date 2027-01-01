package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_8_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("paploo", "8_24");
                    put("bike", "8_83");
                    put("ride", "8_52");
                    put("corvette", "1_140");
                    put("tatooine", "1_127");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("forest", "8_162");
                    put("vader", "1_168");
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
    public void PaplooStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("paploo").getBlueprint();

        assertEquals("Paploo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.ENDOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.THIEF);
        }});
    }

    @Test
    public void PaplooDeploysOnlyOnEndor() {
        var scn = GetScenario();
        var ewok = scn.GetLSCard("paploo");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLSHand(ewok);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(ewok);
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
        scn.LSChooseCard(scn.GetDSCard("forest"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("forest"), ewok);
    }

    @Test
    public void PaplooAddsPowerAndForfeitForLightSideIconsOnlyAtEndorSite() {
        var scn = GetScenario();
        var ewok = scn.GetLSCard("paploo");
        var forest = scn.GetDSCard("forest");
        scn.StartGame();
        scn.MoveLocationToTable(forest);
        scn.MoveCardsToLocation(forest, ewok);
        var query = scn.game().getModifiersQuerying();
        int icons = scn.GetLSIconsOnLocation(forest);
        assertTrue(icons > 0);
        assertEquals(0 + icons, query.getPower(scn.gameState(), ewok), scn.epsilon);
        assertEquals(1 + icons, query.getForfeit(scn.gameState(), ewok), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ewok);
        assertTrue(scn.GetLSIconsOnLocation(scn.GetDSStartingLocation()) > 0);
        assertEquals(0, query.getPower(scn.gameState(), ewok), scn.epsilon);
        assertEquals(1, query.getForfeit(scn.gameState(), ewok), scn.epsilon);
    }

    @Test
    public void PaplooMayPilotOnlySpeederBikes() {
        for (String vehicle : new String[]{"bike", "corvette"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveLocationToTable(scn.GetDSCard("forest"));
            scn.MoveCardsToLocation(vehicle.equals("bike") ? scn.GetDSCard("forest") : scn.GetLSCard("tatooine"), scn.GetLSCard(vehicle));
            var paploo = scn.GetLSCard("paploo");
            assertEquals(vehicle.equals("bike"), Filters.hasAvailablePilotCapacity(paploo).accepts(scn.game(), scn.GetLSCard(vehicle)));
        }
    }

    @Test
    public void PaplooTakesFreeRideIntoHandOnceDuringYourControlPhase() {
        var scn = GetScenario();
        var paploo = scn.GetLSCard("paploo");
        var ride = scn.GetLSCard("ride");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), paploo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(ride, scn.GetLSCard("luke"));
        scn.LSUseCardAction(paploo);
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(ride);
        scn.PassAllResponses();
        assertInHand(ride);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(paploo));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(paploo));
    }
}
