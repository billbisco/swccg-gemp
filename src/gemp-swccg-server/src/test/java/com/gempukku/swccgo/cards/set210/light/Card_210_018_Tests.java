package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trick", "210_18");
                    put("obiwan", "1111_11"); // Obi-Wan Kenobi, Jedi Knight
                    put("luke", "1_19"); // Luke Skywalker (not a Jedi)
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("fett", "105_4");
                    put("rifle", "200_141"); // Blaster Rifle (V)
                    put("vader", "1_168"); // Darth Vader (Dark Jedi)
                    put("jabba", "112_14"); // Mighty Jabba (Hutt)
                    put("watto", "11_65"); // Watto (Toydarian)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void JediMindTrickStatsAreCorrect() {
        /**
         * Title: Jedi Mind Trick
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Interrupt, Jabbas Palace, Virtual Set 10
         * Set: Virtual Set 10
         * Lore: 'You will bring Captain Solo and the Wookiee to me.'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("trick").getBlueprint();

        assertEquals("Jedi Mind Trick", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("'You will bring Captain Solo and the Wookiee to me.'", card.getLore());
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario OpponentInitiates(boolean battle, int force) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("trick"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fett"));
        if (battle) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        if (battle) scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.DrainDSForcePileTo(battle ? force + 1 : force);
        if (battle) scn.DSInitiateBattle(scn.GetDSStartingLocation());
        else scn.DSForceDrainAt(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("trick"), "opponent use 2 Force");
        scn.LSPlayCard(scn.GetLSCard("trick"), "opponent use 2 Force");
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void JediMindTrickMakesOpponentUseTwoForceToKeepBattle() {
        var scn = OpponentInitiates(true, 3);
        scn.DSChooseOption("Use 2 Force");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSForcePileCount());
        assertTrue(scn.IsActiveBattle());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("trick"));
    }

    @Test
    public void JediMindTrickCancelsBattleIfOpponentDoesNotUseTwoForce() {
        //test1: opponent declines; test2: opponent has only 1 Force
        var scn = OpponentInitiates(true, 3);
        scn.DSChooseOption("Cancel battle");
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSForcePileCount());
        assertFalse(scn.IsActiveBattle()); //test1
        assertFalse(OpponentInitiates(true, 1).IsActiveBattle()); //test2
    }

    @Test
    public void JediMindTrickMakesOpponentUseTwoForceToKeepForceDrain() {
        var scn = OpponentInitiates(false, 3);
        scn.DSChooseOption("Use 2 Force");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSForcePileCount());
        assertTrue(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void JediMindTrickCancelsForceDrainIfOpponentDoesNotUseTwoForce() {
        var scn = OpponentInitiates(false, 3);
        scn.DSChooseOption("Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertFalse(OpponentInitiates(false, 1).AwaitingLSForceLossPayment());
    }

    @Test
    public void JediMindTrickDoesNotAnswerYourOwnBattleOrForceDrain() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("trick"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fett"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        for (int i = 0; i < 12 && !scn.AwaitingDSControlPhaseActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("trick"), ""));
            Step(scn);
        }
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 12 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("trick"), ""));
            Step(scn);
        }
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
    }

    private VirtualTableScenario WeaponDestiny(int destiny, String light, String dark) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("trick"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetLSCard(light));
        if (dark != null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(dark));
        scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("rifle"));
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(light));
        for (int i = 0; i < 12 && !scn.DecisionAvailable(VirtualTableScenario.LS, "Just drew") && !scn.DecisionAvailable(VirtualTableScenario.LS, "DESTINY_DRAWN"); i++) Step(scn);
        assertTrue(scn.DecisionAvailable(VirtualTableScenario.LS, "Just drew") || scn.DecisionAvailable(VirtualTableScenario.LS, "DESTINY_DRAWN"));
        return scn;
    }

    private boolean ObiWanHit(int destiny, String choice) {
        var scn = WeaponDestiny(destiny, "obiwan", null);
        scn.LSPlayCard(scn.GetLSCard("trick"), choice);
        for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trick"));
        return scn.GetLSCard("obiwan").isHit();
    }

    @Test
    public void JediMindTrickAddsOrSubtractsTwoFromOpponentsDestinyIfYourJediInBattle() {
        //Obi-Wan has defense value 6 and the rifle adds 1: destiny 7 - 2 misses, destiny 4 + 2 hits
        assertFalse(ObiWanHit(7, "Subtract"));
        assertTrue(ObiWanHit(4, "Add"));
    }

    @Test
    public void JediMindTrickDoesNotWaveHandWithoutJediOrWithDarkJediHuttOrToydarian() {
        var scn = WeaponDestiny(4, "luke", null);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("trick")));
        for (String dark : List.of("vader", "jabba", "watto")) assertFalse(WeaponDestiny(4, "obiwan", dark).LSCardPlayAvailable(scn.GetLSCard("trick")));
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
