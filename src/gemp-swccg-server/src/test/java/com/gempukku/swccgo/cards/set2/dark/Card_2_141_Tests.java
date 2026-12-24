package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_141_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rescue", "2_52");
                    put("armor", "1_59");
                    put("commission", "2_54");
                    put("alternatives", "2_44");
                    put("cell", "2_30");
                    put("ewokrescue", "8_49");
                    put("leia", "1_17");
                    put("obi", "1_21");
                    put("wicket", "8_32");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("some", "2_141");
                    put("corridor", "1_284");
                    put("trooper", "1_194");
                    put("dantooine", "1_282");
                    put("tie", "1_304");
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
    public void ThisIsSomeRescueStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("some").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        /** Light Side has just played the Interrupt; Dark Side cancels it. */
        private void Cancel(VirtualTableScenario scn, PhysicalCardImpl interrupt) {
            scn.DSPlayCard(scn.GetDSCard("some"), "Cancel");
            scn.PassAllResponses();
            assertInZone(Zone.LOST_PILE, interrupt);
            assertInZone(Zone.USED_PILE, scn.GetDSCard("some"));
        }

    @Test
    public void ThisIsSomeRescueCancelsPlastoidArmorOnTable() {
        var scn = GetScenario();
        var armor = scn.GetLSCard("armor");
        var some = scn.GetDSCard("some");

        scn.StartGame();
        var corridor = scn.GetDSCard("corridor");
        scn.MoveLocationToTable(corridor);
        scn.AttachCardsTo(corridor, armor);
        scn.MoveCardsToDSHand(some);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(some, "Cancel");
        scn.DSChooseCard(armor);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, armor);
        assertInZone(Zone.USED_PILE, some);
    }

    @Test
    public void ThisIsSomeRescueCancelsCell2187AsItIsPlayed() {
        var scn = GetScenario();
        var cell = scn.GetLSCard("cell");
        var leia = scn.GetLSCard("leia");
        var some = scn.GetDSCard("some");
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        scn.MoveCardsToLSHand(cell);
        scn.MoveCardsToDSHand(some);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(cell);
        scn.LSChooseCard(corridor);
        scn.LSChooseCard(leia);
        Cancel(scn, cell);
    }

    @Test
    public void ThisIsSomeRescueCancelsImHereToRescueYou() {
        var scn = GetScenario();
        var rescue = scn.GetLSCard("rescue");
        var leia = scn.GetLSCard("leia");
        var obi = scn.GetLSCard("obi");
        var some = scn.GetDSCard("some");
        var corridor = scn.GetDSCard("corridor");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, leia, trooper);
        scn.CaptureCardWith(trooper, obi);
        scn.MoveCardsToLSHand(rescue);
        scn.MoveCardsToDSHand(some);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(rescue, "Attempt");
        scn.LSChooseCard(leia);
        scn.LSChooseCard(obi);
        Cancel(scn, rescue);

        assertTrue(obi.isCaptive());
        assertFalse(leia.isCaptive());
    }

    @Test
    public void ThisIsSomeRescueCancelsOutOfCommission() {
        var scn = GetScenario();
        //test1: the card in Dark Side's Lost Pile stays there
        var commission = scn.GetLSCard("commission");
        var some = scn.GetDSCard("some");

        scn.StartGame();
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1));
        scn.MoveCardsToLSHand(commission);
        scn.MoveCardsToDSHand(some);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(commission);
        Cancel(scn, commission);

        assertInZone(Zone.LOST_PILE, scn.GetDSFiller(1)); //test1
    }

    @Test
    public void ThisIsSomeRescueCancelsAlternativesToFighting() {
        var scn = GetScenario();
        //test1: the battle goes on
        var alternatives = scn.GetLSCard("alternatives");
        var xwing = scn.GetLSCard("xwing");
        var some = scn.GetDSCard("some");
        var dantooine = scn.GetDSCard("dantooine");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, xwing, tie);
        scn.MoveCardsToLSHand(alternatives);
        scn.MoveCardsToDSHand(some);
        scn.LSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(dantooine, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        scn.LSPlayCard(alternatives);
        scn.PassForceUseResponses();
        Cancel(scn, alternatives);

        assertTrue(scn.IsActiveBattle()); //test1
    }

    @Test
    public void ThisIsSomeRescueCancelsEwokRescue() {
        var scn = GetScenario();
        var ewokrescue = scn.GetLSCard("ewokrescue");
        var wicket = scn.GetLSCard("wicket");
        var obi = scn.GetLSCard("obi");
        var some = scn.GetDSCard("some");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, wicket, trooper);
        scn.CaptureCardWith(trooper, obi);
        scn.MoveCardsToLSHand(ewokrescue);
        scn.MoveCardsToDSHand(some);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(ewokrescue);
        scn.LSChooseCard(wicket);
        scn.LSChooseCard(obi);
        Cancel(scn, ewokrescue);

        assertTrue(obi.isCaptive());
    }

    @Test
    public void ThisIsSomeRescueCannotBePlayedWithNothingToCancel() {
        var scn = GetScenario();
        var some = scn.GetDSCard("some");

        scn.StartGame();
        scn.MoveCardsToDSHand(some);
        scn.SkipToDSTurn(Phase.CONTROL);

        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(some));
    }
}
