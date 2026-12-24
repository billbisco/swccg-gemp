package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hand", "200_33");
                    put("luke", "208_8"); // Luke Skywalker, The Rebellion's Hope (power 3, immune to attrition < 4)
                    put("leia", "1_17");
                    put("sense", "1_109"); // Sense (Interrupt)
                    put("trooper", "1_28");
                    put("clash", "5_38"); // (Interrupt)
                    put("blaster", "1_152");
                    put("jess", "6_21");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("disarmed", "1_214");
                    put("gun", "1_317");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LukesBionicHandStatsAreCorrect() {
        /**
         * Title: Luke's Bionic Hand
         * Side: Light
         * Type: Device
         * Uniqueness: UNIQUE
         * Destiny: 7
         * Icons: Device, Cloud City, Virtual Set 0
         * Keywords: Deploys On Characters
         * Set: Virtual Set 0
         * Lore: Uses state-of-the-art digital processors. Although Luke had lost his hand, the Alliance could rebuild it. They had the technology. They could make it better, stronger, faster.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("hand").getBlueprint();

        assertEquals("Luke's Bionic Hand", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals("Uses state-of-the-art digital processors. Although Luke had lost his hand, the Alliance could rebuild it. They had the technology. They could make it better, stronger, faster.", card.getLore());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void LukesBionicHandDeploysOnlyOnLuke() {
        for (String name : List.of("luke", "leia")) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(name));
            scn.MoveCardsToLSHand(scn.GetLSCard("hand"));
            LSReady(scn, 3);
            assertEquals(name.equals("luke"), scn.LSDeployAvailable(scn.GetLSCard("hand")));
        }
    }

    @Test
    public void LukesBionicHandAddsTwoToPowerAndImmunityToAttrition() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
        assertEquals(4, AttritionImmunity(scn, scn.GetLSCard("luke")), scn.epsilon);
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("hand"));
        assertEquals(5, scn.GetPower(scn.GetLSCard("luke")));
        assertEquals(6, AttritionImmunity(scn, scn.GetLSCard("luke")), scn.epsilon);
    }

    private VirtualTableScenario Battle(boolean lukeHere) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(lukeHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("hand"));
        scn.MoveCardsToLSHand(scn.GetLSCard("jess"), scn.GetLSCard("leia"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("sense"), scn.GetLSCard("clash"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.BATTLE);
        return scn;
    }

    @Test
    public void LukesBionicHandExchangesCardInHandWithInterruptInLostPileOncePerGameDuringBattle() {
        //test1: only during battle; test2: only an Interrupt; test3: exchanged; test4: once per game
        var scn = Battle(true);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("hand"), "Exchange")); //test1
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.LSUseCardAction(scn.GetLSCard("hand"), "Exchange");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "sense"); i++) {
            if (LSMayChoose(scn, "jess")) scn.LSChooseCard(scn.GetLSCard("jess"));
            else Step(scn);
        }
        assertTrue(LSOnlySees(scn, "blaster")); //test2
        scn.LSChooseCard(scn.GetLSCard("sense"));
        for (int i = 0; i < 10 && !scn.GetLSHand().contains(scn.GetLSCard("sense")); i++) {
            if (LSMayChoose(scn, "jess")) scn.LSChooseCard(scn.GetLSCard("jess"));
            else Step(scn);
        }
        assertInHand(scn.GetLSCard("sense")); //test3
        Settle(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("jess"), scn.GetLSCard("blaster"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("clash"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetLSCard("luke"));
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("hand"), "Exchange")); //test4
    }

    @Test
    public void LukesBionicHandDoesNotExchangeDuringBattleWithoutLuke() {
        var scn = Battle(false);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("hand"), "Exchange"));
    }

    @Test
    public void LukesBionicHandIsLostIfLukeDisarmed() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("storm"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("hand"), scn.GetLSCard("blaster"));
        scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("gun"));
        scn.MoveCardsToDSHand(scn.GetDSCard("disarmed"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("disarmed"));
        for (int i = 0; i < 10 && !scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetDSCard("disarmed")); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("luke"))) scn.DSChooseCard(scn.GetLSCard("luke"));
            else Step(scn);
        }
        Settle(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("hand"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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
