package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.*;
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

public class Card_223_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("beggar", "1_44");
                    put("colo", "13_11"); // Colo Claw Fish
                    put("frozen", "5_23"); // Frozen Assets
                    put("goo", "7_62"); // Goo Nee Tay
                    put("revolution", "1_62");
                    put("dunes", "1_130");
                    put("trooper1", "1_28");
                    put("lando", "5_5");
                    put("blaster", "1_152");
                    put("sabacc1", "7_109"); // Trooper Sabacc
                    put("sabacc2", "5_39"); // Cloud City Sabacc
                }},
                new HashMap<>() {{
                    put("shield", "223_26");
                    put("sabaccDS1", "7_267"); // Trooper Sabacc
                    put("sabaccDS2", "5_134"); // Cloud City Sabacc
                    put("st1", "1_194");
                    put("evazan", "1_172"); // Dr. Evazan (a smuggler)
                    put("rifle", "1_312");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WellLetFateADecideHuhStatsAreCorrect() {
        /**
         * Title: We'll Let Fate-a Decide, Huh?
         * Side: Dark
         * Type: Defensive Shield
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Defensive Shield, Reflections Iii, Episode I, Virtual Defensive Shield
         * Set: Virtual Set 23
         * Lore: Qui-Gon was not one to leave the success of an elaborate plan to chance.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("We'll Let Fate-a Decide, Huh?", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals("Qui-Gon was not one to leave the success of an elaborate plan to chance.", card.getLore());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void WellLetFateADecideHuhCancelsFiveEffectsOnTable() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.AttachCardsTo(scn.GetLSCard("dunes"), scn.GetLSCard("beggar"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("revolution"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("colo"), scn.GetLSCard("frozen"), scn.GetLSCard("goo"));
        scn.SkipToPhase(Phase.CONTROL);
        var effects = new PhysicalCardImpl[]{scn.GetLSCard("beggar"), scn.GetLSCard("revolution"), scn.GetLSCard("colo"), scn.GetLSCard("frozen"), scn.GetLSCard("goo")};
        for (var effect : effects) assertTrue(effect.getZone().isInPlay());
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        for (int i = 0; i < 12 && scn.GetCurrentPhase() == Phase.CONTROL; i++) Step(scn);
        for (int i = 0; i < 12 && !scn.AwaitingDSDeployPhaseActions(); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, effects);
    }

    @Test
    public void WellLetFateADecideHuhCancelsGooNeeTayAsItIsPlayed() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLSHand(scn.GetLSCard("goo"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(scn.GetLSCard("goo"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("goo"));
    }

    private void PlaySabacc(VirtualTableScenario scn) {
        scn.LSPlayCard(scn.GetLSCard("sabacc1"));
        scn.LSChooseCard(scn.GetLSCard("trooper1"));
    }

    private VirtualTableScenario ReadyForSabacc() {
        var scn = Start();
        var walkway = scn.GetLSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("shield"));
        scn.MoveCardsToLocation(walkway, scn.GetLSCard("lando"), scn.GetLSCard("trooper1"), scn.GetDSCard("evazan"), scn.GetDSCard("st1"));
        scn.AttachCardsTo(scn.GetLSCard("lando"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("evazan"), scn.GetDSCard("rifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("sabacc1"), scn.GetLSCard("sabacc2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sabaccDS1"), scn.GetDSCard("sabaccDS2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    private void PlaySabaccAndLetShieldCancelIt(VirtualTableScenario scn) {
        PlaySabacc(scn);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("shield"), "Cancel");
        scn.DSUseCardAction(scn.GetDSCard("shield"), "Cancel");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
    }

    @Test
    public void WellLetFateADecideHuhMayLoseForceToCancelSabaccAsItIsPlayed() {
        var scn = ReadyForSabacc();
        int lost = scn.GetDSLostPileCount();
        PlaySabaccAndLetShieldCancelIt(scn);
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("sabacc1"));
    }

    @Test
    public void WellLetFateADecideHuhMayLoseForceToCancelYourOwnSabacc() {
        var scn = ReadyForSabacc();
        int lost = scn.GetDSLostPileCount();
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("sabaccDS1"));
        scn.DSChooseCard(scn.GetDSCard("st1"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("shield"), "Cancel");
        scn.DSUseCardAction(scn.GetDSCard("shield"), "Cancel");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("sabaccDS1"));
        assertEquals(lost + 1 + 1, scn.GetDSLostPileCount()); // the Force and the canceled card
    }

    @Test
    public void WellLetFateADecideHuhMayDeclineToCancelSabacc() {
        var scn = ReadyForSabacc();
        int lost = scn.GetDSLostPileCount();
        PlaySabacc(scn);
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose character to play sabacc");
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    @Test
    public void WellLetFateADecideHuhLimitsEachPlayerToOneSabaccCardPerTurn() {
        //test1: a second 'sabacc' card may not be played that turn by the same player
        //test2: the other player still may play one; test3: allowed again next turn
        var scn = ReadyForSabacc();
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("sabacc2")));
        PlaySabaccAndLetShieldCancelIt(scn);
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("sabaccDS2"))); //test2
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sabacc2"))); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("sabacc2"))); //test3
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
