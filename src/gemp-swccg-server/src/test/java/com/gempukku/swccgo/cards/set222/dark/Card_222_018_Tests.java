package com.gempukku.swccgo.cards.set222.dark;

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

public class Card_222_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hut", "1_134"); // Tatooine: Obi-Wan's Hut
                    put("exile", "226_24"); // Obi-Wan Kenobi, Jedi In Exile (Jedi survivor)
                    put("rey", "209_10"); // Rey With Lightsaber (warrior with a lightsaber)
                    put("han", "1_11");
                    put("trooper", "1_28");
                    put("clash", "5_38"); // Clash Of Sabers
                    put("oldben", "1_100"); // Old Ben
                }},
                new HashMap<>() {{
                    put("weak", "222_18");
                    put("vader", "1_168");
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void YourPowersAreWeakOldManStatsAreCorrect() {
        /**
         * Title: Your Powers Are Weak, Old Man
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Interrupt, Virtual Set 22
         * Set: Virtual Set 22
         * Lore: 'You should not have come back.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("weak").getBlueprint();

        assertEquals("Your Powers Are Weak, Old Man", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'You should not have come back.'", card.getLore());
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Battle(String... light) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveCardsToDSHand(scn.GetDSCard("weak"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        for (String name : light) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(name));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    private boolean Canceled(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), card);
    }

    @Test
    public void YourPowersAreWeakOldManCancelsGameTextOfJediSurvivorDuringBattleAsUsedInterrupt() {
        var scn = Battle("exile", "trooper");
        assertFalse(Canceled(scn, scn.GetLSCard("exile")));
        scn.DSPlayCard(scn.GetDSCard("weak"), "Cancel game text");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("exile"), scn.GetLSCard("hut")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("trooper")));
        scn.DSChooseCard(scn.GetLSCard("exile"));
        scn.PassAllResponses();
        assertTrue(Canceled(scn, scn.GetLSCard("exile")));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("weak"));
    }

    @Test
    public void YourPowersAreWeakOldManCancelsGameTextOfHutDuringBattle() {
        var scn = Battle("trooper");
        scn.DSPlayCard(scn.GetDSCard("weak"), "Cancel game text");
        scn.DSChooseCard(scn.GetLSCard("hut"));
        scn.PassAllResponses();
        assertTrue(scn.game().getModifiersQuerying().isLocationGameTextCanceledForPlayer(scn.gameState(), scn.GetLSCard("hut"), VirtualTableScenario.LS));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("weak"));
    }

    @Test
    public void YourPowersAreWeakOldManCancelsGameTextOnlyDuringBattle() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("exile"));
        scn.MoveCardsToDSHand(scn.GetDSCard("weak"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("weak"), "Cancel game text"));
    }

    @Test
    public void YourPowersAreWeakOldManMakesJediPowerMinusTwoForRemainderOfTurnAsLostInterrupt() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("exile"), scn.GetLSCard("han"));
        scn.MoveCardsToDSHand(scn.GetDSCard("weak"));
        scn.SkipToPhase(Phase.CONTROL);
        int power = scn.GetPower(scn.GetLSCard("exile"));
        scn.DSPlayCard(scn.GetDSCard("weak"), "power -2");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("han")));
        scn.DSChooseCard(scn.GetLSCard("exile"));
        scn.PassAllResponses();
        assertEquals(power - 2, scn.GetPower(scn.GetLSCard("exile")));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("weak"));
        scn.SkipToLSTurn();
        assertEquals(power, scn.GetPower(scn.GetLSCard("exile")));
    }

    private VirtualTableScenario ClashOfSabers(String target) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rey"), scn.GetDSCard("vader"), scn.GetDSCard("storm"));
        scn.MoveCardsToDSHand(scn.GetDSCard("weak"));
        scn.MoveCardsToLSHand(scn.GetLSCard("clash"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.LSPlayCard(scn.GetLSCard("clash"));
        scn.LSChooseCard(scn.GetDSCard(target));
        for (int i = 0; i < 6 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("weak"), "") && !scn.AwaitingDSControlPhaseActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void YourPowersAreWeakOldManCancelsClashOfSabersTargetingYourCharacterOfAbilityMoreThanThree() {
        var scn = ClashOfSabers("vader");
        scn.DSPlayCard(scn.GetDSCard("weak"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("clash"), scn.GetDSCard("weak"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(scn.GetDSStartingLocation()));
        scn = ClashOfSabers("storm");
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("weak"), ""));
    }

    @Test
    public void YourPowersAreWeakOldManCancelsOldBen() {
        var scn = Battle("trooper");
        scn.MoveCardsToLSHand(scn.GetLSCard("oldben"));
        scn.EnsureLSForcePile(3);
        for (int i = 0; i < 80 && scn.IsActiveBattle() && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("oldben"), ""); i++) {
            if (scn.AwaitingLSBattleDamagePayment()) scn.LSChooseCard(scn.GetLSCard("trooper"));
            else Step(scn);
        }
        scn.LSPlayCard(scn.GetLSCard("oldben"));
        for (int i = 0; i < 6 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("weak"), ""); i++) Step(scn);
        scn.DSPlayCard(scn.GetDSCard("weak"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("oldben"), scn.GetDSCard("weak"));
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
