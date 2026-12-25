package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("saber", "219_34");
                    put("ezra", "219_33"); // Ezra, Hero Of Phoenix Squadron
                    put("luke", "1_19");
                    put("kabe", "1_14"); // Kabe (alien, not a Rebel)
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader (ability 6)
                    put("fett", "105_4"); // Boba Fett (ability 3)
                    put("storm", "1_194"); // Stormtrooper
                    put("rifle", "200_141"); // Blaster Rifle (V)
                    put("rifle2", "200_141");
                    put("storm2", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void EzrasBlasterLightsaberStatsAreCorrect() {
        /**
         * Title: Ezra's Blaster Lightsaber
         * Side: Light
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Icons: Weapon, Virtual Set 19
         * Keywords: Blaster, Lightsaber
         * Persona: Ezras Blaster Lightsaber
         * Set: Virtual Set 19
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("saber").getBlueprint();

        assertEquals("Ezra's Blaster Lightsaber", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.EZRAS_BLASTER_LIGHTSABER));
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
            add(Keyword.LIGHTSABER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void EzrasBlasterLightsaberDeploysOnEzraOnly() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("saber"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ezra"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("saber"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("ezra")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke")));
    }

    private VirtualTableScenario Battle(String... light) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ezra"), scn.GetDSCard("storm"), scn.GetDSCard("vader"), scn.GetDSCard("fett"));
        for (String name : light) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(name));
        scn.AttachCardsTo(scn.GetLSCard("ezra"), scn.GetLSCard("saber"));
        scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("rifle"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm2"));
        scn.AttachCardsTo(scn.GetDSCard("storm2"), scn.GetDSCard("rifle2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    private VirtualTableScenario Fire(String target, int destiny) {
        var scn = Battle();
        scn.DSPass();
        scn.DrainLSForcePileTo(0);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        for (int i = 0; i < 30 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        return scn;
    }

    @Test
    public void EzrasBlasterLightsaberHitsForFreeIfDestinyPlusThreeIsMoreThanDefenseValue() {
        //test1: Vader (defense value 6) with destiny 4: hit, forfeit = 0, no Force used; test2: destiny 3 misses
        var scn = Fire("vader", 4);
        assertTrue(scn.GetDSCard("vader").isHit()); //test1
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader")));
        scn = Fire("vader", 3);
        assertFalse(scn.GetDSCard("vader").isHit()); //test2
        assertEquals(8, scn.GetForfeit(scn.GetDSCard("vader")));
    }

    @Test
    public void EzrasBlasterLightsaberMakesUserPowerPlusTwoUntilEndOfTurnIfTargetsAbilityMoreThanFour() {
        //test1: ability 6; test2: ability 3; test3: missed; test4: only until end of turn
        var scn = Fire("vader", 4);
        int power = 4;
        assertEquals(power + 2, scn.GetPower(scn.GetLSCard("ezra"))); //test1
        for (int i = 0; i < 80 && scn.GetCurrentPlayer().equals(VirtualTableScenario.DS); i++) Step(scn);
        assertEquals(power, scn.GetPower(scn.GetLSCard("ezra"))); //test4
        assertEquals(power, Fire("fett", 6).GetPower(scn.GetLSCard("ezra"))); //test2
        assertEquals(power, Fire("vader", 3).GetPower(scn.GetLSCard("ezra"))); //test3
    }

    private VirtualTableScenario OpponentFiresAt(String target) {
        var scn = Battle("luke", "kabe");
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        for (int i = 0; i < 12 && !scn.DecisionAvailable(VirtualTableScenario.LS, "Just drew") && !scn.DecisionAvailable(VirtualTableScenario.LS, "DESTINY_DRAWN"); i++) Step(scn);
        assertTrue(scn.DecisionAvailable(VirtualTableScenario.LS, "Just drew") || scn.DecisionAvailable(VirtualTableScenario.LS, "DESTINY_DRAWN"));
        return scn;
    }

    @Test
    public void EzrasBlasterLightsaberReturnsToHandToCancelAndRedrawDestinyTargetingRebelHere() {
        //test1: returns to hand; test2: destiny 6 replaced by 1, which misses
        var scn = OpponentFiresAt("luke");
        scn.PrepareDSDestiny(1);
        scn.LSUseCardAction(scn.GetLSCard("saber"), "re-draw");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("saber")); //test1
        assertFalse(scn.GetLSCard("luke").isHit()); //test2
    }

    @Test
    public void EzrasBlasterLightsaberMayBeKeptAndDoesNotHelpNonRebel() {
        //test1: declined; test2: target is not a Rebel
        var scn = OpponentFiresAt("luke");
        assertTrue(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "re-draw"));
        for (int i = 0; i < 12 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        assertTrue(scn.GetLSCard("luke").isHit()); //test1
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("ezra"), scn.GetLSCard("saber")));
        scn = OpponentFiresAt("kabe");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"), "re-draw")); //test2
    }

    /** The opponent fires at Luke twice this turn and misses; the lightsaber is back on Ezra for the second shot. */
    private boolean MayRedrawSecondDestinyThisTurn(boolean usedForFirst) {
        var scn = Battle("luke");
        var saber = scn.GetLSCard("saber");
        FireAtLuke(scn, "rifle");
        assertTrue(Offered(scn, VirtualTableScenario.LS, saber, "re-draw"));
        if (usedForFirst) {
            scn.PrepareDSDestiny(1);
            scn.LSUseCardAction(saber, "re-draw");
        }
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        if (usedForFirst) {
            assertInHand(saber);
            scn.AttachCardsTo(scn.GetLSCard("ezra"), saber);
        }
        scn.LSPass();
        FireAtLuke(scn, "rifle2");
        return Offered(scn, VirtualTableScenario.LS, saber, "re-draw");
    }

    private void FireAtLuke(VirtualTableScenario scn, String weapon) {
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(scn.GetDSCard(weapon), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 12 && !scn.DecisionAvailable(VirtualTableScenario.LS, "Just drew") && !scn.DecisionAvailable(VirtualTableScenario.LS, "DESTINY_DRAWN"); i++) Step(scn);
        assertTrue(scn.DecisionAvailable(VirtualTableScenario.LS, "Just drew") || scn.DecisionAvailable(VirtualTableScenario.LS, "DESTINY_DRAWN"));
    }

    @Test
    public void EzrasBlasterLightsaberReturnsToHandOnlyOncePerTurnEvenIfRedeployed() {
        assertTrue(MayRedrawSecondDestinyThisTurn(false));
        assertFalse(MayRedrawSecondDestinyThisTurn(true));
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
