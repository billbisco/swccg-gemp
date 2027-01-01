package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_216_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nodes", "216_27");
                    put("cantina", "1_128");
                    put("jawa", "1_12");
                    put("momaw", "1_20");
                    put("kabe", "1_14");
                    put("arcona", "2_1");
                    put("rebel", "1_28");
                    put("chewie", "2_3");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("dsJawa", "1_182");
                    put("barge", "6_172");
                    put("deck", "6_167");
                }},
                20,
                20,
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
    public void FigrinDanTheModalNodesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("nodes").getBlueprint();

        assertEquals("Figrin D'an & The Modal Nodes", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_16);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
        assertEquals(Species.BITH, card.getSpecies());
    }

    @Test
    public void FigrinDanTheModalNodesPowerPlusTwoAtCantinaButNotOnSailBarge() {
        var scn = GetScenario();
        var nodes = scn.GetLSCard("nodes");
        var cantina = scn.GetLSCard("cantina");
        var barge = scn.GetDSCard("barge");
        var deck = scn.GetDSCard("deck");
        var dsSite = scn.GetDSStartingLocation();

        //test1: another site; test2: Passenger Deck of Jabba's Sail Barge; test3: Cantina, where your aliens are also power +1
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(dsSite, nodes, barge);
        assertEquals(4, scn.GetPower(nodes)); //test1
        scn.MoveLocationToTable(deck);
        scn.MoveCardsToLocation(deck, nodes);
        assertEquals(4, scn.GetPower(nodes)); //test2
        scn.MoveCardsToLocation(cantina, nodes);
        assertEquals(4 + 2 + 1, scn.GetPower(nodes)); //test3
    }

    @Test
    public void FigrinDanTheModalNodesDrawsOneBattleDestinyIfUnableToOtherwise() {
        var scn = GetScenario();
        var nodes = scn.GetLSCard("nodes");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, nodes, trooper);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        scn.PrepareLSDestiny(5);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(5, scn.GetLSTotalDestiny());
    }

    private VirtualTableScenario ControlPhaseWithAliens(String...aliens) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("nodes"), scn.GetDSCard("dsJawa"), scn.GetLSCard("rebel"));
        for (String alien : aliens) {
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(alien));
        }
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(3));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSExpectDecision("ontrol");
        return scn;
    }

    @Test
    public void FigrinDanTheModalNodesRetrievesOneForceWithAliensOfFiveSpeciesOncePerControlPhase() {
        //test1: five species; test2: once; test3: only four of your own
        var scn = ControlPhaseWithAliens("jawa", "momaw", "kabe", "arcona");
        var nodes = scn.GetLSCard("nodes");
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(nodes, "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(lost - 1, scn.GetLSLostPileCount()); //test1
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(nodes, "Retrieve")); //test2
        scn = ControlPhaseWithAliens("momaw", "kabe", "arcona");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("nodes"), "Retrieve")); //test3
    }

    @Test
    public void FigrinDanTheModalNodesRecirculatesOncePerGame() {
        var scn = GetScenario();
        var nodes = scn.GetLSCard("nodes");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, nodes);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseForceCheat(3);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToPhase(Phase.DEPLOY);
        int used = scn.GetLSUsedPileCount();
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSUseCardAction(nodes, "Re-circulate");
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSUsedPileCount());
        assertEquals(reserve + used, scn.GetLSReserveDeckCount());
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseForceCheat(1);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(nodes, "Re-circulate"));
    }
}
