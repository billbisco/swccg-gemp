package com.gempukku.swccgo.cards.set211.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_211_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("hallway", "211_22");
                    put("bridge", "211_20");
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
    public void Hallway328StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hallway").getBlueprint();

        assertEquals("Invisible Hand: Hallway 328", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("hallway")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("hallway")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_11);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.STARSHIP_SITE);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_I);
            add(Icon.STARSHIP_SITE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** What Rebel Trooper uses to move between Bridge and Hallway 328. */
    private int MoveCost(boolean toHallway, boolean darkOccupiesHallway) {
        var scn = GetScenario();
        var hallway = scn.GetDSCard("hallway");
        var bridge = scn.GetDSCard("bridge");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(hallway);
        scn.MoveLocationToTable(bridge);
        scn.MoveCardsToLocation(toHallway ? bridge : hallway, trooper);
        if (darkOccupiesHallway) scn.MoveCardsToLocation(hallway, stormtrooper);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSMoveCard(trooper, toHallway ? hallway : bridge);
        scn.PassAllResponses();
        assertAtLocation(toHallway ? hallway : bridge, trooper);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void Hallway328LightSideMovesHereByLandspeedForFree() {
        assertEquals(0, MoveCost(true, false));
        assertEquals(0, MoveCost(true, true));
    }

    @Test
    public void Hallway328LightSideMovesFromHereForOneMoreForceIfDarkSideOccupies() {
        assertEquals(1, MoveCost(false, false));
        assertEquals(2, MoveCost(false, true));
    }
}
