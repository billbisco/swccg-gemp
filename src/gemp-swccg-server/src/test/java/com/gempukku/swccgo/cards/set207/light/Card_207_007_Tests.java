package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_207_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ematt", "207_7");
                    put("village", "204_31");
                }},
                new HashMap<>() {{
                    put("imperial", "1_194");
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
    public void MajorCaluanEmattStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ematt").getBlueprint();

        assertEquals("Major Caluan Ematt", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_7);
            add(Icon.RESISTANCE);
            add(Icon.EPISODE_VII);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void MajorCaluanEmattDeploysAsAReactForTwoLessToAnEpisodeVIISite() {
        var scn = GetScenario();
        var ematt = scn.GetLSCard("ematt");
        var village = scn.GetLSCard("village");
        var imperial = scn.GetDSCard("imperial");

        scn.StartGame();
        scn.MoveLocationToTable(village);
        scn.MoveCardsToLocation(village, imperial);
        scn.MoveCardsToLSHand(ematt);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.DSForceDrainAt(village);
        scn.LSPlayCard(ematt);
        scn.PassAllResponses();
        scn.LSChooseCard(village);
        scn.PassAllResponses();
        assertAtLocation(village, ematt);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void MajorCaluanEmattMayNotReactToASiteWithoutEpisodeVII() {
        var scn = GetScenario();
        var ematt = scn.GetLSCard("ematt");
        var imperial = scn.GetDSCard("imperial");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, imperial);
        scn.MoveCardsToLSHand(ematt);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(dsSite);
        assertFalse(scn.LSCardPlayAvailable(ematt));
    }

    private VirtualTableScenario GetEndOfTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ematt"));
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPass();
        scn.LSPass();
        return scn;
    }

    @Test
    public void MajorCaluanEmattMakesYouUseTwoForceAtEndOfEachTurn() {
        var scn = GetEndOfTurn();
        int force = scn.GetLSForcePileCount();
        scn.LSChooseOption("Use 2 Force");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ematt"));
    }

    @Test
    public void MajorCaluanEmattMayReturnToHandAtEndOfEachTurn() {
        var scn = GetEndOfTurn();
        scn.LSChooseOption("Return");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("ematt"));
    }
}
