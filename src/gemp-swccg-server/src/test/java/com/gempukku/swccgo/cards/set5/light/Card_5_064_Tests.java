package com.gempukku.swccgo.cards.set5.light;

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

/** Punch It! */
public class Card_5_064_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                    put("han", "1_11"); // Han Solo
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                    put("lando", "5_5"); // Lando Calrissian
                    put("ywing", "1_147"); // Y-wing
                    put("card", "5_64"); // Punch It!
                }},
                new HashMap<>() {{
                    put("isd", "1_302"); // Imperial-Class Star Destroyer
                    put("lando", "5_99"); // Lando Calrissian
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PunchItStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Punch It!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** The starfighter with its pilot meets a Star Destroyer at a system; the given player starts the battle. */
    private VirtualTableScenario GetBattle(String ship, String pilot, boolean darkInitiates) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(system, scn.GetLSCard(ship), scn.GetDSCard("isd"));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard(pilot));
        if (ship.equals("falcon"))
            scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("luke")); // enough ability to draw battle destiny
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        if (darkInitiates) {
            scn.SkipToPhase(Phase.BATTLE);
            scn.EnsureDSForcePile(4);
            scn.DSInitiateBattle(system);
            scn.PassAllResponses();
            scn.DSPass();
        }
        else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(system);
            scn.PassAllResponses();
        }
        return scn;
    }

    private void AssertAddsAndMakesImmune(String ship, String pilot, int draws) {
        var scn = GetBattle(ship, pilot, true);
        int before = scn.GetLSBattleDestinyCount();
        assertFalse(scn.IsImmuneToAttrition(scn.GetLSCard(ship)));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard(ship));
        scn.PassAllResponses();
        assertEquals(before + draws, scn.GetLSBattleDestinyCount());
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard(ship)));
        scn.SkipToDamageSegment(false);
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard(ship)));
    }

    @Test
    public void PunchItAddsTwoBattleDestinyForTheFalcon() {
        AssertAddsAndMakesImmune("falcon", "han", 2);
    }

    @Test
    public void PunchItAddsOneBattleDestinyForAnotherStarfighterWithYourLando() {
        AssertAddsAndMakesImmune("ywing", "lando", 1);
    }

    @Test
    public void PunchItNeedsHanOrLandoInADefendingStarfighter() {
        var attacking = GetBattle("falcon", "han", false);
        assertFalse(attacking.LSCardPlayAvailable(attacking.GetLSCard("card")));
        var luke = GetBattle("xwing", "luke", true);
        assertFalse(luke.LSCardPlayAvailable(luke.GetLSCard("card")));
    }
}
