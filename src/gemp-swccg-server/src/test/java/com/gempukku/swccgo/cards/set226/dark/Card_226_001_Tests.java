package com.gempukku.swccgo.cards.set226.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_226_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "10_3"); // Chewbacca, Protector
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("lando", "109_3"); // Lando With Blaster Pistol
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("dining", "226_1");
                    put("vader", "1_168");
                    put("fett", "105_4"); // Boba Fett
                    put("lando", "217_13"); // Lando Calrissian, Vader's Broker
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void DiningRoomStatsAreCorrect() {
        var scn = Start();
        var card = scn.GetDSCard("dining").getBlueprint();
        assertEquals("Cloud City: Dining Room", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals("Bespin", card.getSystemName());
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.CLOUD_CITY);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    private int Cost(String card, boolean here) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dining"));
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(card));
        scn.DSChooseCard(here ? scn.GetDSCard("dining") : scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(here ? scn.GetDSCard("dining") : scn.GetDSStartingLocation(), scn.GetDSCard(card));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void DiningRoomMakesVaderBobaFettAndLandoDeployMinusOneHere() {
        assertEquals(5, Cost("vader", true));
        assertEquals(6, Cost("vader", false));
        assertEquals(Cost("fett", false) - 1, Cost("fett", true));
        assertEquals(Cost("lando", false) - 1, Cost("lando", true));
        assertEquals(1, Cost("storm", true));
    }

    @Test
    public void DiningRoomMayDeployLandoHereFromReserveDeck() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dining"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("lando"), scn.GetDSCard("vader"));
        scn.DSUseCardAction(scn.GetDSCard("dining"), "Deploy Lando");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "lando"));
        assertTrue(DSOnlySees(scn, "vader"));
        scn.DSChooseCard(scn.GetDSCard("lando"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("dining"), scn.GetDSCard("lando"));
    }

    private int CostToMoveHere(String card) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dining"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSStartingLocation(), scn.GetDSCard("dining")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(card));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard(card), scn.GetDSCard("dining"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("dining"), scn.GetLSCard(card));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void DiningRoomLetsChewieHanLeiaAndLandoMoveHereForFree() {
        for (String name : List.of("chewie", "han", "leia", "lando")) assertEquals(0, CostToMoveHere(name));
        assertEquals(1, CostToMoveHere("luke"));
    }

    @Test
    public void DiningRoomDoesNotMakeMovingAwayFree() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dining"));
        scn.MoveCardsToLocation(scn.GetDSCard("dining"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard("han"), scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }
}
