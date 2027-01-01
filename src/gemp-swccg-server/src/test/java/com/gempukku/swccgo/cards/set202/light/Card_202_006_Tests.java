package com.gempukku.swccgo.cards.set202.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_202_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("levitation", "202_6");
                    put("obiwan", "13_33"); // Obi-Wan Kenobi, Jedi Knight (ability 6)
                    put("luke", "1_19"); // Luke Skywalker (ability 4)
                    put("threepio", "1_5"); // (your droid)
                    put("binoculars", "1_35"); // Electrobinoculars (device)
                    put("claw", "4_11"); // Landing Claw (device)
                    put("blaster", "1_152"); // (weapon)
                }},
                new HashMap<>() {{
                    put("droid", "12_104"); // Destroyer Droid (permanent weapon)
                    put("stormtrooper", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ForceLevitationStatsAreCorrect() {
        /**
         * Title: Force Levitation
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Virtual Set 2
         * Set: Virtual Set 2
         * Lore: Telekinesis is one of the powers awakened during a Jedi's apprenticeship. Using this ability, a student of the Force can learn to levitate objects.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("levitation").getBlueprint();

        assertEquals("Force Levitation", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Telekinesis is one of the powers awakened during a Jedi's apprenticeship. Using this ability, a student of the Force can learn to levitate objects.", card.getLore());
        assertEquals(ExpansionSet.SET_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ForceLevitationTakesDeviceExceptLandingClawIntoHandFromReserveDeck() {
        //test1: a device; test2: Landing Claw; test3: another card; test4: it is a Used Interrupt
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("levitation"));
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("binoculars"), scn.GetLSCard("claw"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("levitation"), "device");
        PassUntil(scn, () -> LSMayChoose(scn, scn.GetLSCard("binoculars")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("claw"))); //test2
        assertFalse(LSMayChoose(scn, scn.GetLSCard("blaster"))); //test3
        scn.LSChooseCard(scn.GetLSCard("binoculars"));
        Settle(scn);
        assertInZone(Zone.HAND, scn.GetLSCard("binoculars")); //test1
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("levitation")); //test4
    }

    private VirtualTableScenario BattleWith(String hero) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(hero), scn.GetLSCard("threepio"), scn.GetDSCard("droid"), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("levitation"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("levitation"), "Target a droid"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    @Test
    public void ForceLevitationMakesDroidPresentWithYourJediPowerMinusOneAndUnableToFireWeapons() {
        //test1: neither your droid nor another character; test2: power -1; test3: may not fire; test4: for the turn
        var scn = BattleWith("obiwan");
        scn.LSPlayCard(scn.GetLSCard("levitation"), "Target a droid");
        assertFalse(LSMayChoose(scn, scn.GetLSCard("threepio"))); //test1
        assertFalse(LSMayChoose(scn, scn.GetDSCard("stormtrooper")));
        if (LSMayChoose(scn, scn.GetDSCard("droid"))) scn.LSChooseCard(scn.GetDSCard("droid"));
        scn.PassAllResponses();
        assertEquals(3 - 1, scn.GetPower(scn.GetDSCard("droid")), scn.epsilon); //test2
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("droid"), "Fire")); //test3
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertEquals(3, scn.GetPower(scn.GetDSCard("droid")), scn.epsilon); //test4
    }

    @Test
    public void ForceLevitationLeavesDroidAloneIfNotPlayed() {
        var scn = BattleWith("obiwan");
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("droid"), "Fire"));
        assertEquals(3, scn.GetPower(scn.GetDSCard("droid")), scn.epsilon);
    }

    @Test
    public void ForceLevitationMayNotTargetDroidWithoutYourJedi() {
        var scn = BattleWith("luke");
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("levitation"), "Target a droid"));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
    }

    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        return mayChoose(scn, VirtualTableScenario.LS, card);
    }

    private void PassUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 80 && !reached.getAsBoolean(); i++) Step(scn);
        assertTrue(reached.getAsBoolean());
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
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }
}
