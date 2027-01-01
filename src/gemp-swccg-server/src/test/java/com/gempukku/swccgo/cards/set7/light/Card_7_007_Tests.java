package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_007_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bren", "7_7");
                    put("red8", "7_147");
                    put("red1", "1_144");
                    put("raithal", "4_90");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void BrenQuerseyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bren").getBlueprint();

        assertEquals("Bren Quersey", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertTrue(scn.IsMatchingPilot(scn.GetLSCard("red8"), scn.GetLSCard("bren")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
    }

    private int DestinyDrawsToTotalPower(VirtualTableScenario scn, PhysicalCardImpl starship) {
        var bren = scn.GetLSCard("bren");
        var destroyer = scn.GetDSCard("destroyer");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, starship, destroyer);
        scn.BoardAsPilot(starship, bren);
        assertEquals(5, scn.GetPower(starship));
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        return scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.LS, false, false);
    }

    private int DrainAt(VirtualTableScenario scn, PhysicalCardImpl system) {
        var bren = scn.GetLSCard("bren");
        var red8 = scn.GetLSCard("red8");
        scn.MoveCardsToLocation(system, red8);
        scn.BoardAsPilot(red8, bren);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(system);
        scn.PassAllResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void BrenQuerseyAddsTwoToPowerAndOneDestinyToTotalPowerWhenPilotingRed8InBattle() {
        var scn = GetScenario();
        var red8 = scn.GetLSCard("red8");

        assertEquals(1, DestinyDrawsToTotalPower(scn, red8));
    }

    @Test
    public void BrenQuerseyAddsOnlyPowerWhenPilotingAnotherStarfighter() {
        var scn = GetScenario();
        var red1 = scn.GetLSCard("red1");

        assertEquals(0, DestinyDrawsToTotalPower(scn, red1));
    }

    @Test
    public void BrenQuerseyAddsOneToYourForceDrainAtRaithalSystem() {
        var scn = GetScenario();
        var raithal = scn.GetLSCard("raithal");

        scn.StartGame();
        scn.MoveLocationToTable(raithal);
        assertEquals(2, DrainAt(scn, raithal));
    }

    @Test
    public void BrenQuerseyAddsNothingToForceDrainAtAnotherSystem() {
        var scn = GetScenario();
        var raithal = scn.GetLSCard("raithal");

        scn.StartGame();
        scn.MoveLocationToTable(raithal);
        assertEquals(scn.GetDSIconsOnLocation(scn.GetDSStartingLocation()), DrainAt(scn, scn.GetDSStartingLocation()));
    }
}
