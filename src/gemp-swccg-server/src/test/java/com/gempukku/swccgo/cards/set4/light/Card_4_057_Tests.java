package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Moving To Attack Position */
public class Card_4_057_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_57"); // Moving To Attack Position
                    put("red1", "1_144"); // Red 1
                    put("wedge", "2_23"); // Wedge Antilles
                    put("biggs", "1_3"); // Biggs Darklighter
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("system", "1_282"); // Dantooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MovingToAttackPositionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Moving To Attack Position", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** A battle at Dantooine where Red 1 has the given pilot, and Light Side targets Red 1. */
    private void PlayInBattle(VirtualTableScenario scn, PhysicalCardImpl pilot) {
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetLSCard("red1"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard("red1"), pilot);
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("system"));
    }

    @Test
    public void MovingToAttackPositionAddsTwoToPowerOfStarfighterPilotedByCorellian() {
        var scn = GetScenario();
        scn.StartGame();
        PlayInBattle(scn, scn.GetLSCard("wedge"));
        int power = scn.GetPower(scn.GetLSCard("red1"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("red1"));
        scn.PassAllResponses();
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("red1")));
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("red1")));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void MovingToAttackPositionDoesNotAddPowerWithoutCorellianPilotButStopsMoveForRestOfTurn() {
        var scn = GetScenario();
        scn.StartGame();
        PlayInBattle(scn, scn.GetLSCard("biggs"));
        int power = scn.GetPower(scn.GetLSCard("red1"));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("red1"));
        scn.PassAllResponses();
        assertEquals(power, scn.GetPower(scn.GetLSCard("red1")));
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("red1")));
        assertTrue(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), scn.GetLSCard("red1")));
        scn.SkipToDamageSegment(false);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.IsImmuneToAttrition(scn.GetLSCard("red1")));
        assertFalse(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), scn.GetLSCard("red1")));
    }
}
