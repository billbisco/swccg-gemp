package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "204_13");
                    put("ematt", "207_7"); // Major Caluan Ematt
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TuanulVillagerStatsAreCorrect() {
        /**
         * Title: Tuanul Villager
         * Side: Light
         * Type: Resistance
         * Uniqueness: RESTRICTED_3
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 1
         * Forfeit: 3
         * Icons: Resistance, Warrior, Episode VII, Virtual Set 4
         * Set: Virtual Set 4
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tuanul Villager", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TuanulVillagerAddsOneToYourForceDrainsHereOnlyWithYourOtherResistanceCharacter() {
        //test1: +1 with a Resistance character; test2: not with a Rebel; test3: not if the other one is elsewhere; test4: not to the opponent's Force drain
        var scn = Start();
        var here = scn.GetDSStartingLocation();
        float plain = Drain(scn, here, VirtualTableScenario.LS);
        float opponents = Drain(scn, here, VirtualTableScenario.DS);
        scn.MoveCardsToLocation(here, scn.GetLSCard("card"), scn.GetLSCard("trooper"));
        assertEquals(plain, Drain(scn, here, VirtualTableScenario.LS), scn.epsilon); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ematt"));
        assertEquals(plain, Drain(scn, here, VirtualTableScenario.LS), scn.epsilon); //test3
        scn.MoveCardsToLocation(here, scn.GetLSCard("ematt"));
        assertEquals(plain + 1, Drain(scn, here, VirtualTableScenario.LS), scn.epsilon); //test1
        assertEquals(opponents, Drain(scn, here, VirtualTableScenario.DS), scn.epsilon); //test4
    }

    private VirtualTableScenario Fire(String companion, boolean villagerHere) {
        var scn = Start();
        var here = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(here, scn.GetDSCard("storm"), scn.GetLSCard(companion));
        scn.MoveCardsToLocation(villagerHere ? here : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("blaster"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(here);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("blaster"), "Fire");
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(companion));
        return scn;
    }

    private boolean CancelOffered(VirtualTableScenario scn) {
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("card"), "Used Pile", () -> scn.DecisionAvailable(scn.GetDecidingPlayer(), "weapons segment action") || !scn.IsActiveBattle());
    }

    @Test
    public void TuanulVillagerGoesToUsedPileToCancelWeaponDestinyHere() {
        //test1: taken, the villager is in Used Pile and the target is not hit; test2: declined, it is hit
        var scn = Fire("ematt", true);
        assertTrue(CancelOffered(scn));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Used Pile");
        Settle(scn);
        assertTrue(scn.GetLSUsedPile().contains(scn.GetLSCard("card"))); //test1
        assertFalse(scn.GetLSCard("ematt").isHit());

        scn = Fire("ematt", true);
        assertTrue(CancelOffered(scn));
        scn.LSPass();
        Settle(scn);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card")); //test2
        assertTrue(scn.GetLSCard("ematt").isHit());
    }

    @Test
    public void TuanulVillagerMayNotCancelWeaponDestinyWithoutOtherResistanceCharacterOrElsewhere() {
        assertFalse(CancelOffered(Fire("trooper", true)));
        assertFalse(CancelOffered(Fire("ematt", false)));
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private float Drain(VirtualTableScenario scn, PhysicalCardImpl site, String player) {
        return scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, player);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
