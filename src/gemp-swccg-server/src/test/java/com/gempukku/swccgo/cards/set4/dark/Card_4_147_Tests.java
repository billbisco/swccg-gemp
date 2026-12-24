package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_147_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("plans", "1_46");
                    put("professor", "4_40");
                    put("tank", "3_32");
                    put("mess", "1_87");
                    put("shoo", "4_59");
                    put("maker", "1_114");
                    put("artoo", "2_14");
                    put("farm", "1_132");
                    put("eisley", "1_133");
                }},
                new HashMap<>() {{
                    put("shut", "4_147");
                    put("corridor", "1_286");
                    put("bubo", "6_138");
                    put("vader", "1_168");
                    put("moff", "1_179");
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
    public void ShutHimUpOrShutHimDownStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shut").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

        /** Light Side has just played the Interrupt; Dark Side cancels it. */
        private void Cancel(VirtualTableScenario scn, PhysicalCardImpl interrupt) {
            scn.DSPlayCard(scn.GetDSCard("shut"), "Cancel");
            scn.PassAllResponses();
            assertInZone(Zone.LOST_PILE, interrupt);
            assertInZone(Zone.USED_PILE, scn.GetDSCard("shut"));
        }

    @Test
    public void ShutHimUpOrShutHimDownCancelsDeathStarPlansOnTable() {
        var scn = GetScenario();
        var plans = scn.GetLSCard("plans");
        var shut = scn.GetDSCard("shut");

        scn.StartGame();
        var corridor = scn.GetDSCard("corridor");
        scn.MoveLocationToTable(corridor);
        scn.AttachCardsTo(corridor, plans);
        scn.MoveCardsToDSHand(shut);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(shut, "Cancel");
        scn.DSChooseCard(plans);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, plans);
        assertInZone(Zone.USED_PILE, shut);
    }

    @Test
    public void ShutHimUpOrShutHimDownCancelsTheProfessorOnTable() {
        var scn = GetScenario();
        var professor = scn.GetLSCard("professor");
        var shut = scn.GetDSCard("shut");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(professor);
        scn.MoveCardsToDSHand(shut);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(shut, "Cancel");
        scn.DSChooseCard(professor);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, professor);
        assertInZone(Zone.USED_PILE, shut);
    }

    @Test
    public void ShutHimUpOrShutHimDownCancelsBactaTankOnTable() {
        var scn = GetScenario();
        var tank = scn.GetLSCard("tank");
        var shut = scn.GetDSCard("shut");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(tank);
        scn.MoveCardsToDSHand(shut);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(shut, "Cancel");
        scn.DSChooseCard(tank);
        scn.PassAllResponses();

        assertInZone(Zone.LOST_PILE, tank);
        assertInZone(Zone.USED_PILE, shut);
    }

    @Test
    public void ShutHimUpOrShutHimDownCancelsHowDidWeGetIntoThisMess() {
        var scn = GetScenario();
        //test1: Light Side's hand is not discarded
        var mess = scn.GetLSCard("mess");
        var artoo = scn.GetLSCard("artoo");
        var farm = scn.GetLSCard("farm");
        var shut = scn.GetDSCard("shut");

        scn.StartGame();
        var card = scn.GetLSFiller(1);
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, artoo);
        scn.MoveCardsToLSHand(mess, card);
        scn.MoveCardsToDSHand(shut);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.LSPlayCard(mess);
        scn.LSChooseCard(artoo);
        scn.PassForceUseResponses();
        Cancel(scn, mess);

        assertInZone(Zone.HAND, card); //test1
    }

    @Test
    public void ShutHimUpOrShutHimDownCancelsShooShoo() {
        var scn = GetScenario();
        var shoo = scn.GetLSCard("shoo");
        var artoo = scn.GetLSCard("artoo");
        var eisley = scn.GetLSCard("eisley");
        var shut = scn.GetDSCard("shut");
        var bubo = scn.GetDSCard("bubo");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), artoo);
        scn.MoveCardsToLocation(site, bubo);
        scn.MoveCardsToLSHand(shoo);
        scn.MoveCardsToDSHand(shut);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(shoo);
        scn.LSChooseCard(bubo);
        scn.LSChooseCard(eisley);
        Cancel(scn, shoo);

        assertAtLocation(site, bubo);
    }

    @Test
    public void ShutHimUpOrShutHimDownCancelsThankTheMaker() {
        var scn = GetScenario();
        var maker = scn.GetLSCard("maker");
        var artoo = scn.GetLSCard("artoo");
        var farm = scn.GetLSCard("farm");
        var eisley = scn.GetLSCard("eisley");
        var shut = scn.GetDSCard("shut");
        var vader = scn.GetDSCard("vader");
        var moff = scn.GetDSCard("moff");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(farm);
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLocation(farm, moff);
        scn.MoveCardsToLocation(eisley, scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), artoo);
        scn.MoveCardsToLSHand(maker);
        scn.MoveCardsToDSHand(shut);
        scn.LSActivateForceCheat(2);
        scn.SkipToDSTurn(Phase.CONTROL);
        for (var location : java.util.List.of(farm, eisley, site)) {
            scn.DSForceDrainAt(location);
            scn.PassForceDrainStartResponses();
            scn.LSPayRemainingForceLossFromReserveDeck();
            scn.PassForceDrainEndResponses();
            scn.PassAllResponses();
            if (location != site)
                scn.LSPass();
        }
        scn.LSPlayCard(maker);
        scn.PassForceUseResponses();
        Cancel(scn, maker);
    }

    @Test
    public void ShutHimUpOrShutHimDownCannotBePlayedWithNothingToCancel() {
        var scn = GetScenario();
        var shut = scn.GetDSCard("shut");

        scn.StartGame();
        scn.MoveCardsToDSHand(shut);
        scn.SkipToDSTurn(Phase.CONTROL);

        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(shut));
    }
}
