package com.gempukku.swccgo.cards.set202.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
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

/** Black 6 */
public class Card_202_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kessel", "1_126"); // Kessel
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "202_14"); // Black 6
                    put("tanbris", "1_185"); // Lieutenant Tanbris
                    put("pilot", "1_180"); // Imperial Pilot
                    put("vader", "1_168"); // Darth Vader
                    put("power", "7_246"); // All Power To Weapons
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Black6StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Black 6", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.VIRTUAL_SET_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLACK_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
        assertEquals(1, card.getPilotCapacity());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
        add(ModelType.TIE_LN);
        }});
    }

    @Test
    public void Black6PowerPlusOneWhileTanbrisPiloting() {
        var scn = GetScenario();
        //Tanbris adds 2 to power of anything he pilots
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("tanbris"));
        assertEquals(1 + 2 + 1, scn.GetPower(scn.GetDSCard("card")));
    }

    @Test
    public void Black6NoPowerBonusWhileAnotherPilotPiloting() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("pilot"));
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("card")));
    }

    @Test
    public void Black6RetrievesBottomCardOfLostPileOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("tanbris"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("pilot"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Retrieve bottom card");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("tanbris"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetDSCard("tanbris"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("pilot"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    /** Total battle destiny with Vader piloting (adds 3 to power, 1 to each battle destiny draw) after drawing a 3. */
    private int GetTotalBattleDestiny(boolean allPowerToWeapons) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("power"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("kessel"));
        if (allPowerToWeapons) {
            PassUntilActionAvailable(scn, scn.DS, scn.GetDSCard("power"));
            scn.DSPlayUsedInterrupt(scn.GetDSCard("power"));
        }
        scn.PassAllResponses();
        assertEquals(allPowerToWeapons ? 6 : 4, scn.GetPower(scn.GetDSCard("card")));
        scn.PrepareDSDestiny(3);
        scn.SkipToDamageSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void Black6AddsItsPowerMinusFiveToYourTotalBattleDestinyHere() {
        assertEquals(3 + 1 + 1, GetTotalBattleDestiny(true));
        assertEquals(3 + 1, GetTotalBattleDestiny(false));
    }

    /** Passes optional responses until the player may use the given card. */
    private void PassUntilActionAvailable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        while (!(scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))) {
            assertTrue(scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }
}
