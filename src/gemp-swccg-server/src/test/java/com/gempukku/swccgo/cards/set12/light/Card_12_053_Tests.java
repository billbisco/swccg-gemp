package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_12_053_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("combo", "12_53");
                    put("gold5", "1_142");
                    put("xwing", "1_146");
                    put("lando", "109_2");
                    put("luke", "1_19");
                    put("corvette", "1_140");
                    put("pilot", "1_27");
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302");
                    put("tie", "1_304");
                    put("vader", "1_168");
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
    public void AllWingsReportInAndDarklighterSpinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("combo").getBlueprint();

        assertEquals("All Wings Report In & Darklighter Spin", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void DrawForBattle(VirtualTableScenario scn) {
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
    }

    @Test
    public void AllWingsReportInAndDarklighterSpinUsedTakesUniqueUnpilotedStarfighterIntoHand() {
        var scn = GetScenario();
        //test1: neither a non-unique starfighter, nor one with a permanent pilot, nor another starship
        //test2: the starfighter is in hand, the Interrupt is used
        var combo = scn.GetLSCard("combo");
        var gold5 = scn.GetLSCard("gold5");
        var xwing = scn.GetLSCard("xwing");
        var lando = scn.GetLSCard("lando");
        var corvette = scn.GetLSCard("corvette");

        scn.StartGame();
        scn.MoveCardsToLSHand(combo);
        scn.MoveCardsToBottomOfLSReserveDeck(gold5, xwing, lando, corvette);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayUsedInterrupt(combo);
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(gold5)); //test1
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(gold5);
        scn.PassAllResponses();
        assertInHand(gold5); //test2
        assertInZone(Zone.TOP_OF_USED_PILE, combo);
    }

    @Test
    public void AllWingsReportInAndDarklighterSpinLostSubstitutesManeuverOfYourUniqueStarfighterForBattleDestiny() {
        var scn = GetScenario();
        //test1: only the unique starfighter in that battle
        //test2: its maneuver is the battle destiny; no card is drawn
        //test3: the Interrupt is lost
        var combo = scn.GetLSCard("combo");
        var gold5 = scn.GetLSCard("gold5");
        var xwing = scn.GetLSCard("xwing");
        var lando = scn.GetLSCard("lando");
        var luke = scn.GetLSCard("luke");
        var destroyer = scn.GetDSCard("destroyer");

        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, gold5, xwing, destroyer);
        scn.BoardAsPilot(gold5, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lando);
        scn.MoveCardsToLSHand(combo);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        int maneuver = scn.GetManeuver(gold5);
        scn.PrepareLSDestiny(1);
        int reserve = scn.GetLSReserveDeckCount();
        DrawForBattle(scn);
        scn.LSPlayLostInterrupt(combo);
        assertTrue(scn.LSHasCardChoiceAvailable(gold5)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(xwing, lando, destroyer));
        scn.LSChooseCard(gold5);
        scn.PassAllResponses();
        assertEquals(maneuver, scn.GetLSTotalDestiny()); //test2
        assertTrue(maneuver > 1);
        assertEquals(reserve, scn.GetLSReserveDeckCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, combo); //test3
    }

    @Test
    public void AllWingsReportInAndDarklighterSpinLostNeedsUniqueStarfighterInBattle() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var gold5 = scn.GetLSCard("gold5");
        var xwing = scn.GetLSCard("xwing");
        var luke = scn.GetLSCard("luke");
        var corvette = scn.GetLSCard("corvette");
        var destroyer = scn.GetDSCard("destroyer");

        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, xwing, corvette, destroyer);
        scn.BoardAsPilot(corvette, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), gold5);
        scn.MoveCardsToLSHand(combo);
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        DrawForBattle(scn);
        scn.LSExpectDecision("ABOUT_TO_DRAW_DESTINY_CARD");
        assertFalse(scn.LSCardPlayAvailable(combo));
    }

    @Test
    public void AllWingsReportInAndDarklighterSpinLostDoesNotReplaceOpponentsBattleDestiny() {
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var gold5 = scn.GetLSCard("gold5");
        var pilot = scn.GetLSCard("pilot");
        var destroyer = scn.GetDSCard("destroyer");
        var vader = scn.GetDSCard("vader");

        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, gold5, destroyer);
        scn.BoardAsPilot(gold5, pilot);
        scn.BoardAsPilot(destroyer, vader);
        scn.MoveCardsToLSHand(combo);
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.LSExpectDecision("ABOUT_TO_DRAW_DESTINY_CARD");
        assertFalse(scn.LSCardPlayAvailable(combo));
    }
}
