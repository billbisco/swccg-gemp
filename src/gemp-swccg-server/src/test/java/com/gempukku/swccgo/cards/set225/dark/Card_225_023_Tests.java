package com.gempukku.swccgo.cards.set225.dark;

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

public class Card_225_023_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("backdoor", "8_69"); // Endor: Back Door
                    put("dense", "8_72"); // Endor: Dense Forest
                    put("trail", "8_75"); // Endor: Hidden Forest Trail
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("leia", "1_17");
                    put("chewie", "204_4"); // Chewie With Bowcaster ([Episode VII] permanent weapon)
                }},
                new HashMap<>() {{
                    put("more", "225_23");
                    put("kylo", "204_43"); // Kylo Ren
                    put("fo1", "204_40"); // First Order Stormtrooper
                    put("fo2", "204_40");
                    put("rifle", "204_57"); // F-11D Blaster Rifle ([Episode VII] blaster)
                    put("rifle2", "204_57");
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("blaster", "1_312"); // Blaster Rifle
                    put("saber", "204_58"); // Kylo Ren's Lightsaber
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MoreMOREStatsAreCorrect() {
        /**
         * Title: More! MORE!!!!
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Episode Vii, Virtual Set 25
         * Set: Virtual Set 25
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("more").getBlueprint();

        assertEquals("More! MORE!!!!", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        for (String site : List.of("dense", "backdoor", "trail")) scn.MoveLocationToTable(scn.GetLSCard(site));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("dense"), scn.GetLSCard("backdoor")));
        assertFalse(scn.IsAdjacentTo(scn.GetLSCard("dense"), scn.GetLSCard("trail")));
        scn.MoveCardsToDSHand(scn.GetDSCard("more"));
        return scn;
    }

    private VirtualTableScenario BattleNextTo(String shooter, String weapon, String site) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("dense"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetDSCard(shooter), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard(weapon));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("dense"));
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void MoreMOREFiresEpisodeVIIBlasterIntoBattleAtAdjacentSite() {
        //test1: only at characters in the battle; test2: hits
        var scn = BattleNextTo("fo1", "rifle", "backdoor");
        scn.PrepareDSDestiny(7);
        scn.DSPlayCard(scn.GetDSCard("more"), "Fire a weapon");
        scn.DSChooseCard(scn.GetDSCard("rifle"));
        for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        assertFalse(scn.GetLSCard("han").isHit()); //test1
        assertTrue(scn.GetLSCard("luke").isHit()); //test2
        assertInZone(Zone.USED_PILE, scn.GetDSCard("more"));
    }

    @Test
    public void MoreMOREDoesNotFireOtherWeapons() {
        //test1: not [Episode VII]; test2: two sites away; test3: a lightsaber
        assertFalse(MayFireInto("st1", "blaster", "backdoor")); //test1
        assertFalse(MayFireInto("fo1", "rifle", "trail")); //test2
        assertFalse(MayFireInto("kylo", "saber", "backdoor")); //test3
    }

    private boolean MayFireInto(String shooter, String weapon, String site) {
        var scn = BattleNextTo(shooter, weapon, site);
        return scn.DSCardPlayAvailable(scn.GetDSCard("more"), "Fire a weapon");
    }

    private VirtualTableScenario BattleWith(String dark, String weapon) {
        var scn = Start();
        var dense = scn.GetLSCard("dense");
        scn.MoveCardsToLocation(dense, scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetLSCard("leia"), scn.GetDSCard(dark), scn.GetDSCard("fo2"), scn.GetDSCard("st1"));
        if (weapon != null) scn.AttachCardsTo(scn.GetDSCard(weapon.equals("rifle2") ? "fo2" : dark), scn.GetDSCard(weapon));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dense);
        return scn;
    }

    private boolean AddOffered(String dark) {
        var scn = BattleWith(dark, null);
        for (int i = 0; i < 40 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("more"), "Add 1 to destiny")) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void MoreMOREAddsOneToJustDrawnDestinyWithKyloInBattle() {
        //test1: total destiny is one higher; test2: not without Kylo
        var scn = BattleWith("kylo", null);
        scn.PrepareDSDestiny(3);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("more"), "Add 1 to destiny");
        scn.DSPlayCard(scn.GetDSCard("more"), "Add 1 to destiny");
        scn.PassAllResponses();
        for (int i = 0; i < 30 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertEquals(4, scn.GetDSTotalDestiny()); //test1
        assertFalse(AddOffered("vader")); //test2
    }

    private boolean FireAndMayFireAgain(VirtualTableScenario scn, String weapon) {
        var card = scn.GetDSCard(weapon);
        PassUntil(scn, VirtualTableScenario.DS, card, "Fire");
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(card, "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("more"), "to fire again")) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void MoreMORELetsEpisodeVIIWeaponFireAgainThisBattleOncePerGame() {
        //test1: the weapon may fire a second time; test2: not a third time; test3: once per game
        var scn = BattleWith("fo1", "rifle");
        assertTrue(FireAndMayFireAgain(scn, "rifle"));
        scn.DSPlayCard(scn.GetDSCard("more"), "to fire again");
        for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("rifle"), "Fire")); //test1
        assertFalse(FireAndMayFireAgain(scn, "rifle"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("rifle"), "Fire")); //test2
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetLSCard("dense"), scn.GetLSCard("luke"), scn.GetDSCard("fo1"));
        scn.AttachCardsTo(scn.GetDSCard("fo1"), scn.GetDSCard("rifle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("more"));
        StepTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("dense"));
        assertFalse(FireAndMayFireAgain(scn, "rifle")); //test3
    }

    @Test
    public void MoreMOREDoesNotLetOtherWeaponsFireAgain() {
        //test1: a lightsaber; test2: not [Episode VII]
        assertFalse(FireAndMayFireAgain(BattleWith("kylo", "saber"), "saber")); //test1
        assertFalse(FireAndMayFireAgain(BattleWith("vader", "blaster"), "blaster")); //test2
    }

    @Test
    public void MoreMOREIsNotOfferedAfterOpponentFires() {
        var scn = Start();
        var dense = scn.GetLSCard("dense");
        scn.MoveCardsToLocation(dense, scn.GetLSCard("chewie"), scn.GetDSCard("vader"), scn.GetDSCard("fo1"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dense);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("chewie"), "Fire");
        scn.LSUseCardAction(scn.GetLSCard("chewie"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("fo1"));
        for (int i = 0; i < 30 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("more"), "to fire again"));
            Step(scn);
        }
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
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
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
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
