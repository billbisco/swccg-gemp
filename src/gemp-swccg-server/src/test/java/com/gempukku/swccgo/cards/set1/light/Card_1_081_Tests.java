package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Full Throttle */
public class Card_1_081_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_81"); // Full Throttle
                    put("xwing", "1_146"); // X-wing
                    put("xwing2", "1_146"); // X-wing
                    put("red5", "2_71"); // Red 5
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void FullThrottleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Full Throttle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side battles at Dantooine. Red 5 is piloted by Luke if it takes part. Light Side holds Full Throttle. */
    private VirtualTableScenario GetBattle(boolean lsInitiates, String... starships) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tie"));
        for (String starship : starships) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(starship));
        if (scn.GetLSCard("red5").getZone() == Zone.AT_LOCATION) scn.BoardAsPilot(scn.GetLSCard("red5"), scn.GetLSCard("luke"));
        scn.StartBattleAndSkipToWeaponsSegment(lsInitiates ? scn.LS : scn.DS, scn.GetDSStartingLocation());
        if (!lsInitiates) scn.DSPass();
        return scn;
    }
    @Test
    public void FullThrottleAddsOneBattleDestinyForPermanentPilotDefendingAloneAtSystem() {
        var scn = GetBattle(false, "xwing");
        assertEquals(0, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false));
        int power = scn.GetLSTotalPower();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Add 1 to power"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(1, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false));
        assertEquals(power, scn.GetLSTotalPower());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
    @Test
    public void FullThrottleAddsOneToPowerAndOneBattleDestinyForLukeDefendingAlone() {
        var scn = GetBattle(false, "red5");
        int draws = scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false);
        int power = scn.GetLSTotalPower();
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Add one battle destiny"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Add 1 to power");
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false));
        assertEquals(power + 1, scn.GetLSTotalPower());
    }
    @Test
    public void FullThrottleMayNotBePlayedWhenPilotIsNotAlone() {
        var scn = GetBattle(false, "xwing", "xwing2");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
    @Test
    public void FullThrottleMayNotBePlayedWhenPilotIsNotDefending() {
        var scn = GetBattle(true, "xwing");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
    @Test
    public void FullThrottleMayNotBePlayedForPilotAloneAtSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSFiller(1));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
