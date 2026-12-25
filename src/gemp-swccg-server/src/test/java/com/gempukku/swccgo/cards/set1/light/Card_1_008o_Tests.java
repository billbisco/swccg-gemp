package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_1_008o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_8o");
                    put("ship", "1_141");
                    put("other", "1_140");
                    put("car", "5_88");
                    put("tatooine", "1_127");
                    put("mate", "1_23");
                    put("stranger", "1_3");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void DutchPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Dutch", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void DutchPrintedAddsPowerOnlyToStarshipHePilots() {
        for (String ship : new String[]{"ship", "other", "car"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            var card = scn.GetLSCard(ship);
            scn.MoveCardsToLocation(ship.equals("car") ? scn.GetDSStartingLocation() : scn.GetLSCard("tatooine"), card);
            scn.BoardAsPilot(card, scn.GetLSCard("card"));
            assertEquals(card.getBlueprint().getPower().intValue() + (ship.equals("car") ? 0 : 2), scn.GetPower(card));
        }
    }

    @Test
    public void DutchPrintedAddsManeuverAndBattleDestinyOnlyOnGold1() {
        for (String ship : new String[]{"ship", "other"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            var card = scn.GetLSCard(ship);
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), card, scn.GetDSCard("tie"));
            scn.BoardAsPilot(card, scn.GetLSCard("card"));
            if (ship.equals("ship"))
                assertEquals(card.getBlueprint().getManeuver() + 1, scn.GetManeuver(card), scn.epsilon);
            scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
            assertEquals(ship.equals("ship") ? 1 : 0, scn.GetLSBattleDestinyCount());
        }
    }

    @Test
    public void DutchPrintedAddsOneToForfeitOfOtherSquadronPilotsAtSameLocation() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("mate"), scn.GetLSCard("stranger"));
        int mate = scn.GetLSCard("mate").getBlueprint().getForfeit().intValue();
        assertEquals(mate + 1, scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetLSCard("mate")), scn.epsilon);
        assertEquals(scn.GetLSCard("card").getBlueprint().getForfeit(), scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        assertEquals(scn.GetLSCard("stranger").getBlueprint().getForfeit(), scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetLSCard("stranger")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("mate"));
        assertEquals(mate, scn.game().getModifiersQuerying().getForfeit(scn.gameState(), scn.GetLSCard("mate")), scn.epsilon);
    }
}
