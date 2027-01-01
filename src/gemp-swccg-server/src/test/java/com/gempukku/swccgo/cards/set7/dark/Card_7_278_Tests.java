package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Coruscant: Imperial Square */
public class Card_7_278_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("trooper", "1_194"); // Stormtrooper
                    put("dock", "7_276"); // Coruscant: Docking Bay
                    put("card", "7_278"); // Coruscant: Imperial Square
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CoruscantImperialSquareStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Coruscant: Imperial Square", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    private int GetCost(String character, boolean toTheSquare, boolean moffHere) {
        var scn = GetScenario();
        scn.StartGame();
        var square = scn.GetDSCard("card");
        scn.MoveLocationToTable(square);
        if (moffHere)
            scn.MoveCardsToLocation(square, scn.GetDSCard("tarkin"));
        scn.MoveCardsToDSHand(scn.GetDSCard(character));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(8);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(character), toTheSquare ? square : scn.GetDSStartingLocation());
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void CoruscantImperialSquareEmperorDeploysFreeHere() {
        assertEquals(0, GetCost("emperor", true, false));
        assertEquals(5, GetCost("emperor", false, false));
    }

    @Test
    public void CoruscantImperialSquareImperialsDeployForOneLessAtSitesIfYourMoffIsHere() {
        assertEquals(1, GetCost("trooper", false, false));
        assertEquals(0, GetCost("trooper", false, true));
    }

    @Test
    public void CoruscantImperialSquareLightDrainsForOneMoreAndKeepsTheEmperorAwayInControl() {
        var scn = GetScenario();
        scn.StartGame();
        var square = scn.GetDSCard("card");
        scn.MoveLocationToTable(square);
        scn.MoveLocationToTable(scn.GetDSCard("dock"));
        scn.MoveCardsToLocation(square, scn.GetLSCard("luke"));
        assertEquals(scn.GetDSIconsOnLocation(square) + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), square, scn.LS), VirtualTableScenario.epsilon);
        scn.MoveCardsToDSHand(scn.GetDSCard("emperor"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(8);
        scn.DSPass();
        scn.LSPass();
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("emperor"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(square));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("dock")));
    }
}
