package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_278_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("square", "7_278");
                    put("emperor", "9_109");
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("bossk", "4_92");
                    put("bay", "7_276");
                    put("officer", "1_178");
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
    public void ImperialSquareStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("square").getBlueprint();

        assertEquals("Coruscant: Imperial Square", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertArrayEquals(new int[]{2, 0}, new int[]{card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario SquareOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("square"));
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        return scn;
    }

    private int ForceUsedToDeploy(String name, String site, boolean moff) {
        var scn = SquareOnTable();
        var card = scn.GetDSCard(name);
        if (moff)
        scn.MoveCardsToLocation(scn.GetDSCard("square"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToDSHand(card);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(card, scn.GetDSCard(site));
        assertAtLocation(scn.GetDSCard(site), card);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void ImperialSquareEmperorDeploysFreeHere() {
        assertEquals(0, ForceUsedToDeploy("emperor", "square", false));
        assertEquals(5, ForceUsedToDeploy("emperor", "bay", false));
    }

    @Test
    public void ImperialSquareImperialsDeployMinusOneAtSitesIfYourMoffHere() {
        //test1: at another site; test2: no moff; test3: not an Imperial
        assertEquals(3 - 1, ForceUsedToDeploy("officer", "bay", true)); //test1
        assertEquals(3, ForceUsedToDeploy("officer", "bay", false)); //test2
        assertEquals(4, ForceUsedToDeploy("bossk", "bay", true)); //test3
    }

    @Test
    public void ImperialSquareLightSideForceDrainIsPlusOneHere() {
        var scn = SquareOnTable();
        var square = scn.GetDSCard("square");
        scn.MoveCardsToLocation(square, scn.GetLSCard("rebel"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(square);
        scn.PassAllResponsesUntil("Choose Force to lose");
        assertEquals(2 + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void ImperialSquareEmperorMayNotDeployToCoruscantIfLightSideControls() {
        //test1: Light Side controls; he may deploy elsewhere; test2: it does not
        for (boolean control : new boolean[]{true, false}) {
            var scn = SquareOnTable();
            var emperor = scn.GetDSCard("emperor");
            if (control)
            scn.MoveCardsToLocation(scn.GetDSCard("square"), scn.GetLSCard("rebel"));
            scn.MoveCardsToDSHand(emperor);
            scn.DSActivateForceCheat(5);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSDeployCard(emperor);
            assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
            assertEquals(!control, scn.DSHasCardChoiceAvailable(scn.GetDSCard("bay"))); //test1 test2
        }
    }
}
