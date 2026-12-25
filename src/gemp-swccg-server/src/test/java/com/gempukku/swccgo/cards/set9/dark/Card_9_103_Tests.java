package com.gempukku.swccgo.cards.set9.dark;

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

public class Card_9_103_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("yorr", "9_103");
                    put("defender", "9_161");
                    put("tie", "9_164");
                    put("jendon", "9_105");
                    put("star", "1_302");
                    put("tatooine", "1_289");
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
    public void CaptainYorrStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("yorr").getBlueprint();

        assertEquals("Captain Yorr", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAPTAIN);
        }});
    }

    @Test
    public void CaptainYorrAddsThreeToPowerOfStarfighterAndTwoToOthersHePilots() {
        for (String ship : new String[]{"defender", "star"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard(ship));
            scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("yorr"));
            assertEquals(ship.equals("star") ? 8 + 2 : 3 + 3, scn.GetPower(scn.GetDSCard(ship)));
        }
    }

    @Test
    public void CaptainYorrAddsOneBattleDestinyWhenPilotingTieDefenderWithJendon() {
        for (String mode : new String[]{"both", "alone", "star"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
            var ship = mode.equals("star") ? scn.GetDSCard("star") : scn.GetDSCard("defender");
            scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), ship, scn.GetLSCard("xwing"));
            scn.BoardAsPilot(ship, scn.GetDSCard("yorr"));
            if (!mode.equals("alone")) {
                scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("tie"));
                scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("jendon"));
            }
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("tatooine"));
            assertEquals(mode.equals("alone") ? 0 : mode.equals("both") ? 2 : 1, scn.GetDSBattleDestinyCount());
        }
    }
}
