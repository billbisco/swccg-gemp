package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_085_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("clouds", "5_85");
                    put("bespin", "5_76");
                    put("corridor", "5_82");
                    put("cloudcity", "5_77");
                    put("falcon", "1_143");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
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
    public void CloudsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("clouds").getBlueprint();

        assertEquals("Clouds", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.DIAMOND_3, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("clouds")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("clouds")));
        assertEquals(CardSubtype.SECTOR, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_SECTOR);
        }});
    }

    private void Setup(VirtualTableScenario scn) {
        var bespin = scn.GetLSCard("bespin");
        var cloudcity = scn.GetLSCard("cloudcity");
        var corridor = scn.GetLSCard("corridor");
        var clouds = scn.GetLSCard("clouds");
        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveLocationToTable(cloudcity);
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(clouds);
    }

    /** Passes responses to the Force drain until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void CloudsStarshipsOfBothPlayersArePowerAndManeuverMinusTwoHere() {
        var scn = GetScenario();
        var tie = scn.GetDSCard("tie");
        var clouds = scn.GetLSCard("clouds");
        var bespin = scn.GetLSCard("bespin");
        var xwing = scn.GetLSCard("xwing");
        Setup(scn);
        scn.MoveCardsToLocation(bespin, xwing, tie);
        assertEquals(3, scn.GetPower(xwing));
        scn.MoveCardsToLocation(clouds, xwing, tie);
        assertEquals(1, scn.GetPower(xwing));
        assertEquals(2, scn.GetManeuver(xwing));
        assertEquals(0, scn.GetPower(tie));
        assertEquals(1, scn.GetManeuver(tie));
    }

    @Test
    public void CloudsLightSideMayAddOneToForceDrainAtRelatedSiteOncePerTurnIfControls() {
        var scn = GetScenario();
        //test1: Force drain at the related site is increased by 1
        //test2: not a second time in the turn
        var clouds = scn.GetLSCard("clouds");
        var falcon = scn.GetLSCard("falcon");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var corridor = scn.GetLSCard("corridor");
        var walkway = scn.GetLSStartingLocation();
        Setup(scn);
        scn.MoveCardsToLocation(clouds, falcon);
        scn.BoardAsPilot(falcon, luke);
        scn.MoveCardsToLocation(corridor, trooper);
        scn.MoveCardsToLocation(walkway, trooper2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(corridor);
        assertTrue(Offered(scn, VirtualTableScenario.LS, clouds));
        scn.LSUseCardAction(clouds);
        scn.PassAllResponses();
        assertEquals(2 + 1, scn.GetForceDrainTotal()); //test1
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSForceDrainAt(walkway);
        assertFalse(Offered(scn, VirtualTableScenario.LS, clouds)); //test2
    }

    @Test
    public void CloudsLightSideMayNotAddToForceDrainWithoutControl() {
        var scn = GetScenario();
        var clouds = scn.GetLSCard("clouds");
        var trooper = scn.GetLSCard("trooper");
        var corridor = scn.GetLSCard("corridor");
        Setup(scn);
        scn.MoveCardsToLocation(corridor, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(corridor);
        assertFalse(Offered(scn, VirtualTableScenario.LS, clouds));
    }

    @Test
    public void CloudsDarkSideForceDrainsForOneMoreHere() {
        var scn = GetScenario();
        var clouds = scn.GetLSCard("clouds");
        var tie = scn.GetDSCard("tie");
        Setup(scn);
        scn.MoveCardsToLocation(clouds, tie);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(clouds);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }
}
