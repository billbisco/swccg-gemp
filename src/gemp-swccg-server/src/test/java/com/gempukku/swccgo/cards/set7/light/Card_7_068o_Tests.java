package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_068o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("legendary", "7_68o");
                    put("falcon", "1_143");
                    put("han", "1_11");
                    put("xwing", "1_146");
                    put("red5", "2_71");
                    put("liberty", "9_76");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("control", "4_139");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void LegendaryStarfighterPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("legendary").getBlueprint();

        assertEquals("Legendary Starfighter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    /** Light Side wins a battle with the Falcon and Liberty; the TIE is forfeited. */
    private boolean TieLostInBattle(VirtualTableScenario scn) {
        var legendary = scn.GetLSCard("legendary");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var liberty = scn.GetLSCard("liberty");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, falcon, liberty, tie);
        scn.BoardAsPilot(falcon, han);
        scn.MoveCardsToLSHand(legendary);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        scn.DSChooseCard(tie);
        return Offered(scn, VirtualTableScenario.LS, legendary);
    }

    @Test
    public void LegendaryStarfighterPrintedDeploysOnParticipatingStarfighterWhenOpponentJustLostStarshipInBattleYouWon() {
        var scn = GetScenario();
        //test1: only on a starfighter
        //test2: that starfighter is power +2
        var legendary = scn.GetLSCard("legendary");
        var falcon = scn.GetLSCard("falcon");
        var liberty = scn.GetLSCard("liberty");
        assertTrue(TieLostInBattle(scn));
        int power = scn.GetPower(falcon);
        scn.LSPlayCard(legendary);
        assertFalse(scn.LSHasCardChoiceAvailable(liberty)); //test1
        scn.LSChooseCard(falcon);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(falcon, legendary)); //test1
        assertEquals(power + 2, scn.GetPower(falcon)); //test2
    }

    /** Attaches the Effect to the starfighter and returns the Force Dark Side loses in its move phase. */
    private int ForceLostInDarkSideMovePhase(VirtualTableScenario scn, String starfighter, boolean useAction) {
        var legendary = scn.GetLSCard("legendary");
        var ship = scn.GetLSCard(starfighter);
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ship);
        scn.AttachCardsTo(ship, legendary);
        scn.SkipToPhase(Phase.MOVE);
        int lost = scn.GetDSLostPileCount();
        scn.DSPass();
        if (useAction) {
            scn.LSUseCardAction(legendary);
            scn.PassAllResponses();
        }
        else
            scn.LSPass();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        if (useAction) {
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(legendary)); //once
        }
        scn.SkipToLSTurn(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(legendary)); //your own move phase
        return scn.GetDSLostPileCount() - lost;
    }

    @Test
    public void LegendaryStarfighterPrintedOpponentLosesOneForceInEachOfItsMovePhases() {
        var scn = GetScenario();
        assertEquals(1, ForceLostInDarkSideMovePhase(scn, "xwing", true));
    }

    @Test
    public void LegendaryStarfighterPrintedOpponentLosesTheForceEvenIfTheActionIsNotUsed() {
        var scn = GetScenario();
        assertEquals(1, ForceLostInDarkSideMovePhase(scn, "xwing", false));
    }

    @Test
    public void LegendaryStarfighterPrintedOpponentLosesTwoForceIfStarfighterIsFalconOrRed5() {
        var scn = GetScenario();
        assertEquals(2, ForceLostInDarkSideMovePhase(scn, "falcon", true));
        assertEquals(2, ForceLostInDarkSideMovePhase(GetScenario(), "red5", true));
    }

    @Test
    public void LegendaryStarfighterPrintedIsImmuneToControl() {
        var scn = GetScenario();
        var legendary = scn.GetLSCard("legendary");
        var xwing = scn.GetLSCard("xwing");
        var control = scn.GetDSCard("control");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), xwing);
        scn.AttachCardsTo(xwing, legendary);
        scn.MoveCardsToDSHand(control);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(control));
    }
}
