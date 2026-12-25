package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.cards.ResponseSteps;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Wedge Antilles, Red Squadron Leader */
public class Card_9_031_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("red2", "2_70"); // Red 2
                    put("ywing", "1_147"); // Y-wing
                    put("xwing", "1_146"); // X-wing
                    put("biggs", "1_3"); // Biggs Darklighter
                    put("luke", "1_19"); // Luke Skywalker
                    put("han", "1_11"); // Han Solo
                    put("card", "9_31"); // Wedge Antilles, Red Squadron Leader
                }},
                new HashMap<>() {{
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void WedgeAntillesRedSquadronLeaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Wedge Antilles, Red Squadron Leader", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
            add(Keyword.LEADER);
            add(Keyword.RED_SQUADRON);
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    @Test
    public void WedgeAntillesRedSquadronLeaderAddsThreeToPowerAndTwoToManeuverOfRed2Only() {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetLSCard("red2"), scn.GetLSCard("ywing"));
        scn.BoardAsPilot(scn.GetLSCard("red2"), scn.GetLSCard("card"));
        assertEquals(6, scn.GetPower(scn.GetLSCard("red2")));
        assertEquals(6, scn.GetManeuver(scn.GetLSCard("red2")));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("card"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("ywing")));
        assertEquals(3, scn.GetManeuver(scn.GetLSCard("ywing")));
    }

    /** Wedge pilots the Y-wing; the other X-wing has Biggs (Red Squadron) or Han (no squadron). */
    private VirtualTableScenario GetDraw(String other) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetLSCard("ywing"), scn.GetDSCard("isd"));
        scn.BoardAsPilot(scn.GetLSCard("ywing"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("isd"), scn.GetDSCard("vader"));
        if (other != null) {
            scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"));
            scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard(other));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(system);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void WedgeAntillesRedSquadronLeaderDrawsOneBattleDestinyIfUnableToOtherwise() {
        assertEquals(1, GetDraw(null).GetLSBattleDestinyCount());
    }

    private boolean MayCancel(String other) {
        var scn = GetDraw(other);
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        scn.PrepareDSDestiny(5);
        scn.DSChooseYes();
        return ResponseSteps.isOfferedInResponses(scn, scn.GetLSCard("card"));
    }

    @Test
    public void WedgeAntillesRedSquadronLeaderMayCancelABattleDestinyWithAnotherRedOrRogueSquadronPilot() {
        assertTrue(MayCancel("biggs"));
        var scn = GetDraw("biggs");
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        scn.PrepareDSDestiny(5);
        scn.DSChooseYes();
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        assertFalse(ResponseSteps.isOfferedInResponses(scn, scn.GetLSCard("card")));
        assertEquals(0, Math.round(scn.GetDSTotalDestiny()));
    }

    @Test
    public void WedgeAntillesRedSquadronLeaderMayNotCancelWithoutAnotherSquadronPilot() {
        assertFalse(MayCancel("han"));
        assertFalse(MayCancel(null));
    }
}
