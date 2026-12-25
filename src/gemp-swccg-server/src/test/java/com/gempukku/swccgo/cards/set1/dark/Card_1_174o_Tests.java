package com.gempukku.swccgo.cards.set1.dark;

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

public class Card_1_174o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("card", "1_174o");
                    put("ship", "1_300");
                    put("other", "1_302");
                    put("car", "5_178");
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
    public void DS613PrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("DS-61-3", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
        }});
    }

    @Test
    public void DS613PrintedAddsPowerOnlyToStarshipHePilots() {
        for (String ship : new String[]{"ship", "other", "car"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            var card = scn.GetDSCard(ship);
            scn.MoveCardsToLocation(ship.equals("car") ? scn.GetDSStartingLocation() : scn.GetLSCard("tatooine"), card);
            scn.BoardAsPilot(card, scn.GetDSCard("card"));
            assertEquals(card.getBlueprint().getPower().intValue() + (ship.equals("car") ? 0 : 3), scn.GetPower(card));
        }
    }

    @Test
    public void DS613PrintedAddsManeuverAndBattleDestinyOnlyOnBlack3() {
        for (String ship : new String[]{"ship", "other"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            var card = scn.GetDSCard(ship);
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), card, scn.GetLSCard("xwing"));
            scn.BoardAsPilot(card, scn.GetDSCard("card"));
            if (ship.equals("ship"))
                assertEquals(card.getBlueprint().getManeuver() + 1, scn.GetManeuver(card), scn.epsilon);
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
            assertEquals(ship.equals("ship") ? 1 : 0, scn.GetDSBattleDestinyCount());
        }
    }
}
