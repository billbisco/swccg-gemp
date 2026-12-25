package com.gempukku.swccgo.cards.set5.dark;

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

public class Card_5_174_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("falcon", "1_143");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("clouds", "5_174");
                    put("bespin", "5_164");
                    put("corridor", "5_171");
                    put("cloudcity", "5_165");
                    put("tie", "1_304");
                    put("trooper", "1_194");
                    put("guard", "1_170");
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
        var card = scn.GetDSCard("clouds").getBlueprint();

        assertEquals("Clouds", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_3, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("clouds")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("clouds")));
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
        var bespin = scn.GetDSCard("bespin");
        var cloudcity = scn.GetDSCard("cloudcity");
        var corridor = scn.GetDSCard("corridor");
        var clouds = scn.GetDSCard("clouds");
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
        var clouds = scn.GetDSCard("clouds");
        var bespin = scn.GetDSCard("bespin");
        var tie = scn.GetDSCard("tie");
        var xwing = scn.GetLSCard("xwing");
        Setup(scn);
        scn.MoveCardsToLocation(bespin, tie, xwing);
        assertEquals(3, scn.GetPower(xwing));
        scn.MoveCardsToLocation(clouds, tie, xwing);
        assertEquals(1, scn.GetPower(xwing));
        assertEquals(2, scn.GetManeuver(xwing));
        assertEquals(0, scn.GetPower(tie));
        assertEquals(1, scn.GetManeuver(tie));
    }

    @Test
    public void CloudsDarkSideMayAddOneToForceDrainAtRelatedSiteOncePerTurnIfControls() {
        var scn = GetScenario();
        //test1: Force drain of 1 at the related site becomes 2
        //test2: not a second time in the turn
        var clouds = scn.GetDSCard("clouds");
        var tie = scn.GetDSCard("tie");
        var trooper = scn.GetDSCard("trooper");
        var guard = scn.GetDSCard("guard");
        var corridor = scn.GetDSCard("corridor");
        var walkway = scn.GetLSStartingLocation();
        Setup(scn);
        scn.MoveCardsToLocation(clouds, tie);
        scn.MoveCardsToLocation(corridor, trooper);
        scn.MoveCardsToLocation(walkway, guard);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(corridor);
        assertTrue(Offered(scn, VirtualTableScenario.DS, clouds));
        scn.DSUseCardAction(clouds);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal()); //test1
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSForceDrainAt(walkway);
        assertFalse(Offered(scn, VirtualTableScenario.DS, clouds)); //test2
    }

    @Test
    public void CloudsDarkSideMayNotAddToForceDrainWithoutControlOrAtUnrelatedSite() {
        var scn = GetScenario();
        //test1: clouds not controlled
        //test2: unrelated site
        var clouds = scn.GetDSCard("clouds");
        var tie = scn.GetDSCard("tie");
        var trooper = scn.GetDSCard("trooper");
        var corridor = scn.GetDSCard("corridor");
        Setup(scn);
        scn.MoveCardsToLocation(corridor, trooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(corridor);
        assertFalse(Offered(scn, VirtualTableScenario.DS, clouds)); //test1
        scn = GetScenario();
        Setup(scn);
        scn.MoveCardsToLocation(scn.GetDSCard("clouds"), scn.GetDSCard("tie"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("clouds"))); //test2
    }

    @Test
    public void CloudsLightSideForceDrainsForOneMoreHere() {
        var scn = GetScenario();
        var clouds = scn.GetDSCard("clouds");
        var falcon = scn.GetLSCard("falcon");
        var luke = scn.GetLSCard("luke");
        Setup(scn);
        scn.MoveCardsToLocation(clouds, falcon);
        scn.BoardAsPilot(falcon, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(clouds);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }
}
