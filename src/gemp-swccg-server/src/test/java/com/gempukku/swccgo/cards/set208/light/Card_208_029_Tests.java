package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_208_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "208_29");
                    put("luke", "1_19"); // Luke Skywalker
                    put("jedi", "9_24"); // Luke Skywalker, Jedi Knight
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("vader", "200_78"); // Darth Vader (defense value 6, immune to attrition)
                    put("storm", "1_194"); // Stormtrooper
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LukesBlasterPistolStatsAreCorrect() {
        /**
         * Title: Luke's Blaster Pistol
         * Side: Light
         * Type: Weapon
         * Subtype: CHARACTER
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Weapon, Cloud City, Virtual Set 8
         * Keywords: Blaster
         * Set: Virtual Set 8
         * Lore: Merr-Sonn Model 57. Part of an arms lot purchased for the Alliance from a black market dealer on Ord Mantell. Carried by Luke as backup for his father's lightsaber.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Luke's Blaster Pistol", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Merr-Sonn Model 57. Part of an arms lot purchased for the Alliance from a black market dealer on Ord Mantell. Carried by Luke as backup for his father's lightsaber.", card.getLore());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    private boolean MayDeployOn(String character) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        LSReady(scn, 4);
        return scn.LSCardPlayAvailable(scn.GetLSCard("card"));
    }

    @Test
    public void LukesBlasterPistolDeploysOnlyOnNonJediLuke() {
        assertTrue(MayDeployOn("luke"));
        assertFalse(MayDeployOn("jedi"));
        assertFalse(MayDeployOn("leia"));
    }

    private VirtualTableScenario Battle() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("storm"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("card"), "Fire");
        return scn;
    }

    private VirtualTableScenario Fire(int destiny) {
        var scn = Battle();
        assertEquals(5, Immunity(scn, scn.GetDSCard("vader")), scn.epsilon);
        assertEquals(6, scn.GetDefense(scn.GetDSCard("vader")));
        scn.PrepareLSDestiny(destiny);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        for (int i = 0; i < 40 && !scn.DecisionAvailable(scn.GetDecidingPlayer(), "weapons segment action"); i++) Step(scn);
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void LukesBlasterPistolHitsForFreeAndMakesForfeitZeroIfDestinyPlusTwoExceedsDefenseValue() {
        //test1: 4 + 2 is not more than 6; test2: 5 + 2 is
        var scn = Fire(4);
        assertFalse(scn.GetDSCard("vader").isHit()); //test1
        assertEquals(8, scn.GetForfeit(scn.GetDSCard("vader")));
        scn = Fire(5);
        assertTrue(scn.GetDSCard("vader").isHit()); //test2
        assertEquals(0, scn.GetForfeit(scn.GetDSCard("vader")));
        assertFalse(scn.GetDSCard("storm").isHit());
    }

    @Test
    public void LukesBlasterPistolMakesTargetLoseImmunityToAttritionForRemainderOfTurnEvenIfNotHit() {
        //test1: missed, but no longer immune; test2: immune again next turn
        var scn = Fire(4);
        assertEquals(0, Immunity(scn, scn.GetDSCard("vader")), scn.epsilon); //test1
        for (int i = 0; i < 100 && !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("storm")); i++) Step(scn);
        scn.DSChooseCard(scn.GetDSCard("storm"));
        for (int i = 0; i < 100 && scn.IsActiveBattle(); i++) Step(scn);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(0, Immunity(scn, scn.GetDSCard("vader")), scn.epsilon);
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertEquals(5, Immunity(scn, scn.GetDSCard("vader")), scn.epsilon); //test2
    }

    private VirtualTableScenario AboutToBeLost() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSFiller(1), scn.GetLSFiller(2));
        var action = new TopLevelGameTextAction(scn.GetLSCard("card"), scn.GetLSCard("card").getCardId());
        scn.LSExecuteAdHocEffect(scn.GetLSCard("card"), new LoseCardFromTableEffect(action, scn.GetLSCard("card")));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("card"), "Used Pile");
        return scn;
    }

    @Test
    public void LukesBlasterPistolGoesToBottomOfUsedPileForOneForceIfAboutToBeLost() {
        //test1: taken: 1 Force lost, at the bottom of Used Pile; test2: declined: lost
        var scn = AboutToBeLost();
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Used Pile");
        for (int i = 0; i < 20 && !scn.DecisionAvailable(scn.GetDecidingPlayer(), "Choose Control action"); i++) Step(scn);
        assertEquals(lost + 1, scn.GetLSLostPileCount()); //test1
        assertEquals(scn.GetLSCard("card"), scn.GetLSUsedPile().getLast());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));

        scn = AboutToBeLost();
        scn.LSPass();
        for (int i = 0; i < 20 && !scn.DecisionAvailable(scn.GetDecidingPlayer(), "Choose Control action"); i++) Step(scn);
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card"))); //test2
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
