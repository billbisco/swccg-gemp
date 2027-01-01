package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_025_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("interrupt", "5_33");
                }},
                new HashMap<>() {{
                    put("back", "223_25");
                    put("allegations", "12_128");
                    put("emperor", "9_109");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("vigo", "10_53");
                    put("xizor", "10_45");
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
    public void TheEmpiresBackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("back").getBlueprint();

        assertEquals("The Empire's Back", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_23);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario BattleWith(String first, String second) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("back"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard(first), scn.GetDSCard(second));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void TheEmpiresBackRecirculatesDuringBattleWithTwoImperialsOrTwoBlackSunAgents() {
        //test1: two Imperials; test2: two Black Sun agents; test3: one of each
        var scn = BattleWith("trooper", "trooper2");
        var back = scn.GetDSCard("back");
        assertTrue(scn.GetDSUsedPileCount() > 0);
        int cards = scn.GetDSUsedPileCount() + scn.GetDSReserveDeckCount();
        scn.DSPlayCard(back, "Re-circulate");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSUsedPileCount()); //test1
        assertEquals(cards, scn.GetDSReserveDeckCount()); //test1
        assertInZone(Zone.LOST_PILE, back);
        scn = BattleWith("vigo", "xizor");
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("back"), "Re-circulate")); //test2
        scn = BattleWith("vigo", "trooper");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("back"), "Re-circulate")); //test3
    }

    private VirtualTableScenario OpponentPlaysInterrupt(boolean emperorOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("allegations"));
        if (emperorOnTable) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("back"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("interrupt"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("interrupt"), "Take card into hand");
        return scn;
    }

    @Test
    public void TheEmpiresBackStacksOpponentsJustPlayedInterruptOnAllegationsOfCorruption() {
        //test1: stacked; test2: without Emperor or Tarkin
        var scn = OpponentPlaysInterrupt(true);
        var interrupt = scn.GetLSCard("interrupt");
        var back = scn.GetDSCard("back");
        var allegations = scn.GetDSCard("allegations");
        scn.DSPlayCard(back, "Stack");
        scn.DSChooseCard(allegations);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(allegations, interrupt)); //test1
        scn = OpponentPlaysInterrupt(false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("back"))); //test2
    }
}
