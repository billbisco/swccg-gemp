package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("k3po", "3_12");
                    put("artoo", "2_14");
                    put("threepio", "1_5");
                    put("corridor", "3_58");
                    put("yavin", "1_136");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("droid", "3_90");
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
    public void K3POStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("k3po").getBlueprint();

        assertEquals("K-3PO (Kay-Threepio)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintModelTypeCheck(card, new ArrayList<>(List.of(ModelType.PROTOCOL)));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void K3POMayInitiateBattleAndBeBattledAlone() {
        var scn = GetScenario();
        //test1: Light Side may initiate battle with him alone
        //test2: Dark Side may battle him alone
        //test3: neither is possible with another droid alone
        for (var name : new String[] {"k3po", "threepio"}) {
            scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard(name), scn.GetDSCard("trooper"));
            scn.SkipToPhase(Phase.BATTLE);
            assertEquals(name.equals("k3po"), scn.DSCanInitiateBattle(site)); //test2 test3
            scn.SkipToLSTurn(Phase.BATTLE);
            assertEquals(name.equals("k3po"), scn.LSCanInitiateBattle(site)); //test1 test3
        }
    }

    @Test
    public void K3POIsPowerPlusOneForEachOfYourOtherDroidsAtSameHothOrYavin4Site() {
        var scn = GetScenario();
        //test1: Hoth site with two other droids
        //test2: Yavin 4 site with one
        //test3: not elsewhere
        var k3po = scn.GetLSCard("k3po");
        var artoo = scn.GetLSCard("artoo");
        var threepio = scn.GetLSCard("threepio");
        var corridor = scn.GetLSCard("corridor");
        var yavin = scn.GetLSCard("yavin");
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(corridor, k3po, rebel);
        assertEquals(1, scn.GetPower(k3po));
        scn.MoveCardsToLocation(corridor, artoo, threepio, scn.GetDSCard("droid"));
        assertEquals(1 + 2, scn.GetPower(k3po)); //test1
        scn.MoveCardsToLocation(yavin, k3po, artoo);
        assertEquals(1 + 1, scn.GetPower(k3po)); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), k3po, artoo);
        assertEquals(1, scn.GetPower(k3po)); //test3
    }

    @Test
    public void K3POFunctionsAsLeaderIfPresentWithAnotherOfYourDroids() {
        var scn = GetScenario();
        var k3po = scn.GetLSCard("k3po");
        var artoo = scn.GetLSCard("artoo");
        var rebel = scn.GetLSCard("rebel");
        var droid = scn.GetDSCard("droid");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, k3po, rebel, droid);
        assertFalse(scn.HasKeyword(k3po, Keyword.LEADER));
        scn.MoveCardsToLocation(site, artoo);
        assertTrue(scn.HasKeyword(k3po, Keyword.LEADER));
    }
}
