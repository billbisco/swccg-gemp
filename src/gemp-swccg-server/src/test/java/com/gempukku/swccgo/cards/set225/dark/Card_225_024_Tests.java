package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("navy", "225_24");
                    put("sftie", "209_52"); // First Order Special Forces TIE (deploy 2, room for a pilot)
                    put("steadfast", "214_9"); // Steadfast ([First Order] starship, deploy 7)
                    put("mitaka", "208_33"); // Lieutenant Dopheld Mitaka (First Order pilot, deploy 2)
                    put("trooper", "204_40"); // First Order Stormtrooper (not a pilot)
                    put("tie", "1_304"); // TIE Fighter
                    put("destroyer", "1_302");
                    put("dqar", "211_19"); // D'Qar
                    put("naboo", "12_169"); // Naboo
                    put("piett", "9_98");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void NavyOfTheFirstOrderStatsAreCorrect() {
        /**
         * Title: Navy Of The First Order
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Episode Vii, Virtual Set 25
         * Set: Virtual Set 25
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("navy").getBlueprint();

        assertEquals("Navy Of The First Order", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int CostToDeploy(String ship, String system) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dqar"));
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("navy"));
        scn.MoveCardsToDSHand(scn.GetDSCard(ship));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(9);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(ship));
        scn.DSChooseCard(scn.GetDSCard(system));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard(system), scn.GetDSCard(ship));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void NavyOfTheFirstOrderMakesFirstOrderStarshipsDeployMinusOneOrMinusTwoToDQar() {
        assertEquals(7 - 1, CostToDeploy("steadfast", "naboo"));
        assertEquals(7 - 2, CostToDeploy("steadfast", "dqar"));
        assertEquals(8, CostToDeploy("destroyer", "dqar"));
    }

    @Test
    public void NavyOfTheFirstOrderMakesFirstOrderStarshipsHyperspeedPlusOne() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("steadfast"), scn.GetDSCard("destroyer"));
        int steadfast = scn.GetHyperspeed(scn.GetDSCard("steadfast"));
        int destroyer = scn.GetHyperspeed(scn.GetDSCard("destroyer"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("navy"));
        assertEquals(steadfast + 1, scn.GetHyperspeed(scn.GetDSCard("steadfast")));
        assertEquals(destroyer, scn.GetHyperspeed(scn.GetDSCard("destroyer")));
    }

    private VirtualTableScenario WithInHand(String... cards) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("navy"));
        for (String card : cards) scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(9);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("navy"), "Reveal"));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    private void Reveal(String revealed, String found, String notFound) {
        var scn = WithInHand(revealed);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(found), scn.GetDSCard(notFound));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("navy"), "Reveal");
        scn.DSChooseCard(scn.GetDSCard(revealed));
        for (int i = 0; i < 12 && !DSMayChoose(scn, found); i++) Step(scn);
        assertTrue(DSMayChoose(scn, found));
        assertTrue(DSOnlySees(scn, notFound));
        scn.DSChooseCard(scn.GetDSCard(found));
        for (int i = 0; i < 12 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertAtLocation(scn.GetDSCard("naboo"), scn.GetDSCard("sftie"));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("sftie"), scn.GetDSCard("mitaka")));
        assertEquals(force - (2 - 1) - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("navy"), "Reveal"));
    }

    @Test
    public void NavyOfTheFirstOrderRevealedStarshipDeploysWithFirstOrderPilotFromReserveDeck() {
        Reveal("sftie", "mitaka", "piett");
    }

    @Test
    public void NavyOfTheFirstOrderRevealedPilotDeploysWithFirstOrderStarshipFromReserveDeck() {
        Reveal("mitaka", "sftie", "tie");
    }

    @Test
    public void NavyOfTheFirstOrderNeedsFirstOrderStarshipOrPilotInHand() {
        var scn = WithInHand("tie", "trooper", "piett");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("navy"), "Reveal"));
    }

    @Test
    public void NavyOfTheFirstOrderIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("navy"));
        assertTrue(ImmuneTo(scn, scn.GetDSCard("navy"), Title.Alter));
        assertFalse(ImmuneTo(scn, scn.GetDSCard("navy"), Title.Sense));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
