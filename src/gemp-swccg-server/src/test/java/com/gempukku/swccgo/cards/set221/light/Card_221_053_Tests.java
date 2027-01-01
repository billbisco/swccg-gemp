package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_221_053_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "221_53");
                    put("system", "221_52"); // Christophsis
                    put("tatooine", "1_127"); // Tatooine
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                    put("red1", "1_144"); // Red 1
                    put("pilot", "1_29"); // Red Leader
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("ventress", "221_8"); // Asajj Ventress
                    put("storm", "1_194"); // Stormtrooper
                    put("devastator", "1_301"); // Devastator
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ChristophsisChaleydoniaStatsAreCorrect() {
        /**
         * Title: Christophsis: Chaleydonia
         * Side: Light
         * Type: Location
         * Subtype: Site
         * Uniqueness: UNIQUE
         * Icons: Dark Force, Light Force x2, Exterior Site, Planet, Clone Army, Episode I, Virtual Set 21
         * Set: Virtual Set 21
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Christophsis: Chaleydonia", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("card"), Icon.DARK_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("card"), Icon.LIGHT_FORCE));
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("trooper"), scn.GetDSCard("storm"));
        return scn;
    }

    @Test
    public void ChristophsisChaleydoniaAddsOneToYourTotalPowerForEachOfYourPilotedStarshipsAtChristophsisSystem() {
        //test1: not an unpiloted one; test2: +1 for each piloted one; test3: not the opponent's; test4: not at another system; test5: not the opponent's total power; test6: only here
        var scn = Table();
        var here = scn.GetLSCard("card");
        assertEquals(1, TotalPower(scn, here, VirtualTableScenario.LS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("red1"));
        assertEquals(1, TotalPower(scn, here, VirtualTableScenario.LS), scn.epsilon); //test1
        scn.BoardAsPilot(scn.GetLSCard("red1"), scn.GetLSCard("pilot"));
        assertEquals(1 + 1, TotalPower(scn, here, VirtualTableScenario.LS), scn.epsilon); //test2
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("xwing"));
        assertEquals(1 + 2, TotalPower(scn, here, VirtualTableScenario.LS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetDSCard("devastator"));
        assertEquals(1 + 2, TotalPower(scn, here, VirtualTableScenario.LS), scn.epsilon); //test3
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing2"));
        assertEquals(1 + 2, TotalPower(scn, here, VirtualTableScenario.LS), scn.epsilon); //test4
        assertEquals(1, TotalPower(scn, here, VirtualTableScenario.DS), scn.epsilon); //test5
        assertEquals(0, TotalPower(scn, scn.GetDSStartingLocation(), VirtualTableScenario.LS), scn.epsilon); //test6
    }

    @Test
    public void ChristophsisChaleydoniaMakesDarkSideForceDrainMinusOneHere() {
        //test1: the Dark Side drains for 2 icons -1; test2: the Light Side for its 1 icon
        var scn = Table();
        assertEquals(2 - 1, Drain(scn, scn.GetLSCard("card"), VirtualTableScenario.DS), scn.epsilon); //test1
        assertEquals(1, Drain(scn, scn.GetLSCard("card"), VirtualTableScenario.LS), scn.epsilon); //test2
    }

    @Test
    public void ChristophsisChaleydoniaMakesVentressPowerPlusTwoHere() {
        //test1: here; test2: not elsewhere; test3: not another character
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("ventress"));
        assertEquals(5 + 2, scn.GetPower(scn.GetDSCard("ventress"))); //test1
        assertEquals(1, scn.GetPower(scn.GetDSCard("storm"))); //test3
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("ventress"));
        assertEquals(5, scn.GetPower(scn.GetDSCard("ventress"))); //test2
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private float Drain(VirtualTableScenario scn, PhysicalCardImpl site, String player) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, player);
    }

    private float TotalPower(VirtualTableScenario scn, PhysicalCardImpl site, String player) {
        return scn.game().getModifiersQuerying().getTotalPowerAtLocation(scn.gameState(), site, player, false, false);
    }
}
