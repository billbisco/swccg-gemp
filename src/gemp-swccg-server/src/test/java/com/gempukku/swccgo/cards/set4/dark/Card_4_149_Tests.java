package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_4_149_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("error", "4_50");
                    put("nowhere", "1_102");
                    put("collision", "1_74");
                    put("cocky", "1_76");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("evasive", "4_149");
                    put("devastator", "1_302");
                    put("devastator2", "1_302");
                    put("tie", "1_304");
                    put("field", "4_155");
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
    public void TakeEvasiveActionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("evasive").getBlueprint();

        assertEquals("Take Evasive Action", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String CANCEL = "Cancel";
    private static final String SUBTRACT = "Subtract 3";

    /** Both players have a starfighter in an asteroid sector: the TIE has maneuver 3 and the X-wing has maneuver 4. */
    private VirtualTableScenario starfightersInAsteroids(int darkForce) {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("evasive"));
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("field"));
        scn.MoveCardsToLocation(scn.GetDSCard("field"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.DSActivateForceCheat(darkForce);
        return scn;
    }

    /** Light Side draws asteroid destiny against the TIE in Dark Side's control phase. */
    private void drawAgainstTie(VirtualTableScenario scn, int destiny) {
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetDSCard("tie"), "Draw asteroid destiny");
        scn.PassAllResponses();
    }

    @Test
    public void TakeEvasiveActionSubtractsThreeForOneForce() {
        var scn = starfightersInAsteroids(1);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("evasive"), SUBTRACT);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("evasive"));
        drawAgainstTie(scn, 6);
        assertAtLocation(scn.GetDSCard("field"), scn.GetDSCard("tie"));
    }

    @Test
    public void TakeEvasiveActionSubtractsNoMoreThanThree() {
        var scn = starfightersInAsteroids(1);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("evasive"), SUBTRACT);
        drawAgainstTie(scn, 7);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tie"));
    }

    @Test
    public void TakeEvasiveActionDoesNotSubtractFromDrawsAgainstOpponent() {
        var scn = starfightersInAsteroids(1);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("evasive"), SUBTRACT);
        scn.LSPass();
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetLSCard("xwing"), "Draw asteroid destiny");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("xwing"));
    }

    @Test
    public void TakeEvasiveActionLastsOnlyForRemainderOfTurn() {
        var scn = starfightersInAsteroids(1);
        scn.SkipToLSTurn(Phase.DRAW);
        scn.LSPass();
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("evasive"), SUBTRACT);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        drawAgainstTie(scn, 4);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("tie"));
    }

    @Test
    public void TakeEvasiveActionNotPlayableToSubtractWithoutForce() {
        var scn = starfightersInAsteroids(0);
        assertEquals(0, scn.GetDSForcePileCount());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("evasive")));
    }

    private void assertCanceled(VirtualTableScenario scn, String card) {
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("evasive"), CANCEL);
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard(card), scn.GetDSCard("evasive"));
    }

    @Test
    public void TakeEvasiveActionCancelsCollision() {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("evasive"));
        scn.MoveCardsToLSHand(scn.GetLSCard("collision"));
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard("devastator"), scn.GetDSCard("devastator2"));
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("collision"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.LSChooseCards(scn.GetDSCard("devastator"), scn.GetDSCard("devastator2"));
        scn.PassForceUseResponses();
        assertCanceled(scn, "collision");
        assertAtLocation(system, scn.GetDSCard("devastator"), scn.GetDSCard("devastator2"));
    }

    @Test
    public void TakeEvasiveActionCancelsEgregiousPilotError() {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("evasive"));
        scn.MoveCardsToLSHand(scn.GetLSCard("error"));
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard("devastator"), scn.GetDSCard("devastator2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSPlayCard(scn.GetLSCard("error"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        assertCanceled(scn, "error");
    }

    private VirtualTableScenario darkInitiatesAtSystem(String interrupt) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("evasive"));
        scn.MoveCardsToLSHand(scn.GetLSCard(interrupt));
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard("devastator"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.LSPlayCard(scn.GetLSCard(interrupt));
        return scn;
    }

    @Test
    public void TakeEvasiveActionCancelsOutOfNowhere() {
        var scn = darkInitiatesAtSystem("nowhere");
        scn.PassForceUseResponses();
        assertCanceled(scn, "nowhere");
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void TakeEvasiveActionCancelsDontGetCocky() {
        var scn = darkInitiatesAtSystem("cocky");
        scn.LSChooseCard(scn.GetDSCard("tie"));
        assertCanceled(scn, "cocky");
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tie"));
    }
}
