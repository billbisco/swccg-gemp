package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "13_29"); // Leia, Rebel Princess ([Reflections III])
                    put("top", "1_28");
                }},
                new HashMap<>() {{
                    put("power", "221_27");
                    put("influence", "221_21"); // Hutt Influence
                    put("bib", "220_1"); // Bib Fortuna, Heir To The Palace
                    put("barge", "204_56"); // Jabba's Sail Barge
                    put("storm", "1_194");
                    put("jabba", "112_14"); // Mighty Jabba (alien)
                    put("nalhutta", "6_168"); // Nal Hutta
                    put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                    put("fett", "105_4"); // Boba Fett (alien, ability 2)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PowerOfTheHuttStatsAreCorrect() {
        /**
         * Title: Power Of The Hutt
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Premium, Virtual Set 21
         * Set: Virtual Set 21
         * Lore: Jabba runs his organization out of a palace built around a B'omarr monastery. His fortress near the border of the western Dune Sea is safe from enemies in Mos Eisley.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("power").getBlueprint();

        assertEquals("Power Of The Hutt", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Jabba runs his organization out of a palace built around a B'omarr monastery. His fortress near the border of the western Dune Sea is safe from enemies in Mos Eisley.", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void PowerOfTheHuttDeploysOnTable() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("power"));
        DSReady(scn, 2);
        scn.DSDeployCard(scn.GetDSCard("power"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("power"));
    }

    @Test
    public void PowerOfTheHuttDeploysHuttInfluenceBibOrBargeFromReserveDeckOncePerTurn() {
        var scn = Table(true, true, true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("influence"), scn.GetDSCard("bib"), scn.GetDSCard("barge"), scn.GetDSCard("storm"));
        scn.DSUseCardAction(scn.GetDSCard("power"), "Deploy");
        scn.PassAllResponses();
        for (String name : List.of("influence", "bib", "barge")) assertTrue(DSMayChoose(scn, name));
        assertTrue(DSOnlySees(scn, "storm"));
        scn.DSChooseCard(scn.GetDSCard("influence"));
        for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("influence"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("power"), "Deploy"));
    }

    private VirtualTableScenario Table(boolean effect, boolean nalHutta, boolean alienAtChamber) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        if (nalHutta) scn.MoveLocationToTable(scn.GetDSCard("nalhutta"));
        if (effect) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("power"));
        scn.MoveCardsToLocation(alienAtChamber ? scn.GetDSCard("chamber") : scn.GetLSStartingLocation(), scn.GetDSCard("jabba"));
        return scn;
    }

    private int YourAbilityWithLeia(boolean effect, boolean nalHutta, boolean alienAtChamber) {
        var scn = Table(effect, nalHutta, alienAtChamber);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetDSCard("fett"));
        return scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation());
    }

    @Test
    public void PowerOfTheHuttKeepsLeiaFromReducingYourTotalAbility() {
        //test1: ability of Boba Fett counts; test2: without the Effect, Nal Hutta or an alien at Audience Chamber it does not
        assertEquals(2, YourAbilityWithLeia(true, true, true)); //test1
        assertEquals(0, YourAbilityWithLeia(false, true, true)); //test2
        assertEquals(0, YourAbilityWithLeia(true, false, true));
        assertEquals(0, YourAbilityWithLeia(true, true, false));
    }

    private boolean LeiaMayCancelDrain(boolean effect) {
        var scn = Table(effect, true, true);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetDSCard("fett"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("top"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard("chamber"));
        for (int i = 0; i < 10 && !scn.AwaitingLSForceLossPayment(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("leia"), "")) return true;
            Step(scn);
        }
        assertTrue(scn.AwaitingLSForceLossPayment());
        return false;
    }

    @Test
    public void PowerOfTheHuttKeepsLeiaFromCancelingForceDrains() {
        assertFalse(LeiaMayCancelDrain(true));
        assertTrue(LeiaMayCancelDrain(false));
    }

    @Test
    public void PowerOfTheHuttActivatesOneForceOnceDuringOpponentsTurn() {
        //test1: 1 Force in the opponent's turn; test2: once; test3: not in your own turn; test4: not without Nal Hutta or an alien at Audience Chamber
        var scn = Table(true, true, true);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("power"), "Activate 1 Force")); //test3
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("power"), "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount()); //test1
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("power"), "Activate 1 Force")); //test2
        for (var other : List.of(Table(true, false, true), Table(true, true, false))) {
            other.SkipToLSTurn(Phase.CONTROL);
            other.LSPass();
            assertFalse(other.DSCardActionAvailable(other.GetDSCard("power"), "Activate 1 Force")); //test4
        }
    }

    @Test
    public void PowerOfTheHuttIsImmuneToAlter() {
        var scn = Table(true, true, true);
        assertTrue(ImmuneTo(scn, scn.GetDSCard("power"), Title.Alter));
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

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
