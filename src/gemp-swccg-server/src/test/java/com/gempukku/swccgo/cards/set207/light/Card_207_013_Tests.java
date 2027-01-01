package com.gempukku.swccgo.cards.set207.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_207_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("myself", "207_13");
                    put("rey", "204_9"); // Rey
                    put("leia", "1_17");
                    put("luke", "1_19");
                    put("cb23", "223_33"); // CB-23 (female droid)
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324"); // Dark Jedi Lightsaber
                    put("trooper", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IThinkICanHandleMyselfStatsAreCorrect() {
        /**
         * Title: I Think I Can Handle Myself
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Episode Vii, Virtual Set 7
         * Set: Virtual Set 7
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("myself").getBlueprint();

        assertEquals("I Think I Can Handle Myself", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Battle(boolean defending, String... lightCards) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        for (String card : lightCards) scn.MoveCardsToLocation(site, scn.GetLSCard(card));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("myself"));
        if (defending) {
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.DSPass();
        } else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
        }
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn;
    }

    private void AddsDestinyToPower(String woman, boolean immune) {
        var scn = Battle(true, woman);
        int power = scn.GetLSTotalPower();
        scn.LSPlayCard(scn.GetLSCard("myself"), "Add one destiny");
        scn.PassAllResponses();
        assertEquals(immune ? Float.MAX_VALUE : 2, AttritionImmunity(scn, scn.GetLSCard(woman)), scn.epsilon);
        scn.PrepareLSDestiny(6);
        for (int i = 0; i < 40 && scn.GetLSTotalPower() == power && scn.IsActiveBattle(); i++) Step(scn);
        assertEquals(power + 6, scn.GetLSTotalPower());
    }

    @Test
    public void IThinkICanHandleMyselfAddsDestinyToPowerAndMakesReyImmuneToAttrition() {
        AddsDestinyToPower("rey", true);
    }

    @Test
    public void IThinkICanHandleMyselfAddsDestinyToPowerOfOtherFemaleWithoutImmunity() {
        AddsDestinyToPower("leia", false);
    }

    @Test
    public void IThinkICanHandleMyselfNeedsFemaleDefendingAlone() {
        //test1: not when you initiated; test2: not with a companion; test3: not a male character
        for (String[] cards : new String[][]{{"rey"}, {"rey", "luke"}, {"luke"}}) {
            var scn = Battle(cards.length > 1 || cards[0].equals("luke"), cards);
            assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("myself"), "Add one destiny"));
        }
    }

    private VirtualTableScenario Fired(String target) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("myself"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetLSCard(target));
        return scn;
    }

    @Test
    public void IThinkICanHandleMyselfCancelsWeaponDestinyTargetingYourFemaleCharacter() {
        var scn = Fired("leia");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("myself"), "Cancel weapon destiny");
        scn.LSPlayCard(scn.GetLSCard("myself"), "Cancel weapon destiny");
        scn.PrepareDSDestiny(0);
        for (int i = 0; i < 20 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        assertFalse(scn.GetLSCard("leia").isHit());
    }

    @Test
    public void IThinkICanHandleMyselfMayNotCancelWeaponDestinyTargetingMale() {
        var scn = Fired("luke");
        for (int i = 0; i < 40 && !scn.GetLSCard("luke").isHit(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("myself"), "Cancel weapon destiny"));
            Step(scn);
        }
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    private boolean MayAddToYourForceDrain(String character) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard(character));
        scn.MoveCardsToLSHand(scn.GetLSCard("myself"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        for (int i = 0; i < 3 && scn.IsActiveForceDrain() && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("myself"), "Add 1 to Force drain"); i++) Step(scn);
        if (!Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("myself"), "Add 1 to Force drain")) return false;
        scn.LSPlayCard(scn.GetLSCard("myself"), "Add 1 to Force drain");
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
        return true;
    }

    @Test
    public void IThinkICanHandleMyselfAddsOneToYourForceDrainWhereYouHaveFemaleCharacter() {
        assertTrue(MayAddToYourForceDrain("leia"));
        assertFalse(MayAddToYourForceDrain("luke"));
    }

    @Test
    public void IThinkICanHandleMyselfMayNotAddToOpponentsForceDrain() {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("cb23"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("myself"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        for (int i = 0; i < 10 && scn.IsActiveForceDrain(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("myself"), "Add 1 to Force drain"));
            Step(scn);
        }
        assertFalse(scn.IsActiveForceDrain());
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
