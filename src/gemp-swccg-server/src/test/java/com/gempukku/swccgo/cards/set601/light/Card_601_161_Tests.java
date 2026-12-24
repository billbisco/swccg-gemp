package com.gempukku.swccgo.cards.set601.light;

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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_161_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "601_161");
                    put("journal", "10_15"); // Obi-Wan's Journal
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("maul", "11_54"); // Darth Maul (Dark Jedi, may duel)
                    put("saber", "11_99"); // Maul's Lightsaber
                    put("motti", "1_164");
                    put("gun", "1_317");
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ObiWanKenobiJediKnightStatsAreCorrect() {
        /**
         * Title: Obi-Wan Kenobi, Jedi Knight
         * Side: Light
         * Type: Republic
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 7
         * Power: 6
         * Ability: 6
         * Forfeit: 8
         * Icons: Republic, Reflections Iii, Episode I, Pilot, Warrior, Legacy Block 5
         * Persona: Obiwan
         * Set: Virtual Block 5
         * Lore: Padawan learner promoted to Jedi Knight after his encounter with Darth Maul. Has sworn to train Anakin Skywalker, even if the Jedi Council forbids it.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("obiwan").getBlueprint();

        assertEquals("Obi-Wan Kenobi, Jedi Knight", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        assertEquals("Padawan learner promoted to Jedi Knight after his encounter with Darth Maul. Has sworn to train Anakin Skywalker, even if the Jedi Council forbids it.", card.getLore());
        assertTrue(card.hasPersona(Persona.OBIWAN));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int DeployCost(boolean episodeI) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("obiwan"));
        LSReady(scn, 9);
        return LSPays(scn, "obiwan", episodeI ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation());
    }

    @Test
    public void ObiWanKenobiJediKnightDeploysForOneLessToEpisodeISites() {
        assertEquals(7 - 1, DeployCost(true));
        assertEquals(7, DeployCost(false));
    }

    @Test
    public void ObiWanKenobiJediKnightImmuneToAttritionLessThanFive() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"));
        assertEquals(5, AttritionImmunity(scn, scn.GetLSCard("obiwan")), scn.epsilon);
    }

    private VirtualTableScenario Fire(String user, boolean journal) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetLSCard("trooper"), scn.GetDSCard(user));
        if (journal) scn.AttachCardsTo(scn.GetLSCard("obiwan"), scn.GetLSCard("journal"));
        scn.AttachCardsTo(scn.GetDSCard(user), user.equals("maul") ? scn.GetDSCard("saber") : scn.GetDSCard("gun"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(user.equals("maul") ? scn.GetDSCard("saber") : scn.GetDSCard("gun"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard("trooper"));
        return scn;
    }

    @Test
    public void ObiWanKenobiJediKnightLosesOneForceToCancelWeaponDestinyDuringBattleWithDarkJedi() {
        //test1: canceled for 1 Force, the target is not hit; test2: once each battle
        var scn = Fire("maul", false);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("obiwan"), "Cancel");
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("obiwan"), "Cancel");
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("obiwan"), "Cancel", scn::AwaitingLSWeaponsSegmentActions)); //test2
        assertEquals(lost + 1, scn.GetLSLostPileCount()); //test1
        assertFalse(scn.GetLSCard("trooper").isHit());
    }

    @Test
    public void ObiWanKenobiJediKnightDoesNotCancelWithoutDarkJediOrWithJournalOnTable() {
        var scn = Fire("motti", false);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("obiwan"), "Cancel", scn::AwaitingLSWeaponsSegmentActions));
        scn = Fire("maul", true);
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("obiwan"), "Cancel", scn::AwaitingLSWeaponsSegmentActions));
    }

    @Test
    public void ObiWanKenobiJediKnightDoesNotCancelBattleDestiny() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetDSCard("maul"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("obiwan"), "Cancel", scn::IsReachedDamageSegment));
        assertTrue(scn.GetDSTotalDestiny() > 0);
    }

    @Test
    public void ObiWanKenobiJediKnightCancelsDuelDestinyInDuelWithDarkJedi() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetDSCard("maul"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("maul"));
        for (int i = 0; i < 30 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("obiwan"), "Cancel"); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("obiwan"))) scn.DSChooseCard(scn.GetLSCard("obiwan"));
            else Step(scn);
        }
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("obiwan"), "Cancel");
        for (int i = 0; i < 10 && scn.GetLSLostPileCount() == lost; i++) Step(scn);
        assertEquals(lost + 1, scn.GetLSLostPileCount());
        for (int i = 0; i < 10 && !Canceled(scn); i++) Step(scn);
        assertTrue(Canceled(scn));
    }

    private boolean Canceled(VirtualTableScenario scn) {
        return scn.gameState().getLastMessages().stream().anyMatch(m -> m.contains("cancel") && m.contains("destiny"));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int LSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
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
