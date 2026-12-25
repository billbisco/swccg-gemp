package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_145_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hoth", "3_55");
                    put("kessel", "1_126");
                    put("xwing", "1_146");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("center", "3_145");
                    put("ridge", "3_149");
                    put("ignition", "2_130");
                    put("deathstar", "2_143");
                    put("laser", "2_161");
                    put("corridor", "1_284");
                    put("dbay", "1_285");
                    put("warroom", "1_287");
                    put("core", "1_283");
                    put("stormtrooper", "1_194");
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
    public void EchoCommandCenterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("center").getBlueprint();

        assertEquals("Hoth: Echo Command Center (War Room)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("center")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("center")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.UNDERGROUND);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.WAR_ROOM);
        }});
    }

    /** The Death Star with four sites fires at the system while the given Hoth site is on table; the destiny drawn is 5. */
    private boolean IsBlownAway(String target, String hothSite) {
        var scn = GetScenario();
        var ignition = scn.GetDSCard("ignition");
        var deathstar = scn.GetDSCard("deathstar");
        var laser = scn.GetDSCard("laser");
        var system = scn.GetLSCard(target);
        scn.StartGame();
        for (var location : List.of("deathstar", "corridor", "dbay", "warroom", "core", hothSite)) scn.MoveLocationToTable(scn.GetDSCard(location));
        scn.MoveLocationToTable(system);
        scn.AttachCardsTo(deathstar, laser);
        deathstar.setSystemOrbited(system.getBlueprint().getTitle());
        scn.MoveCardsToDSHand(ignition);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(5);
        scn.DSPlayCard(ignition);
        scn.PassAllResponses();
        scn.LSChooseOption("Total sites at Hoth");
        scn.PassAllResponses();
        // Light Side loses Force for a system that is 'blown away'
        return scn.AwaitingLSForceLossPayment();
    }

    @Test
    public void EchoCommandCenterAddsOneToCommencePrimaryIgnitionTargetingHothSystemOnly() {
        // 5 + 4 Death Star sites - 1 site at the Rebel Base = 8, one short
        assertTrue(IsBlownAway("hoth", "center"));
        assertFalse(IsBlownAway("hoth", "ridge"));
        assertFalse(IsBlownAway("kessel", "center"));
    }

    /** What an X-wing uses to take off from North Ridge to the Hoth system. */
    private int TakeOffCost(boolean controlled) {
        var scn = GetScenario();
        var center = scn.GetDSCard("center");
        var ridge = scn.GetDSCard("ridge");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var hoth = scn.GetLSCard("hoth");
        var xwing = scn.GetLSCard("xwing");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(center);
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(center, trooper);
        if (!controlled) scn.MoveCardsToLocation(center, stormtrooper);
        scn.MoveCardsToLocation(ridge, xwing);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(xwing, "Take off");
        scn.LSChooseCard(hoth);
        scn.PassAllResponses();
        assertAtLocation(hoth, xwing);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void EchoCommandCenterLightSideStarshipsTakeOffForFreeWhenLightSideControls() {
        assertEquals(0, TakeOffCost(true));
        assertEquals(1, TakeOffCost(false));
    }
}
