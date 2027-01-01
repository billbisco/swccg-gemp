package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "227_22");
                    put("ani", "221_46"); // Anakin Skywalker, Junkyard Slave ([Tatooine])
                    put("anakin", "200_2"); // Anakin Skywalker, Padawan Learner
                    put("han", "1_11");
                    put("junkyard", "12_87"); // Tatooine: Watto's Junkyard
                    put("arena", "11_44"); // Tatooine: Podrace Arena
                    put("race", "11_24"); // Boonta Eve Podrace
                    put("podracer", "11_47"); // Anakin's Podracer
                    put("lost1", "1_72");
                    put("lost2", "1_74");
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                    put("rifle", "1_312");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void QuiGonJinnStatsAreCorrect() {
        /**
         * Title: Qui-Gon Jinn
         * Side: Light
         * Type: Jedi Master
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 7
         * Power: 6
         * Ability: 7
         * Forfeit: 9
         * Icons: Jedi Master, Tatooine, Episode I, Warrior, Virtual Set 27
         * Persona: Quigon
         * Set: Virtual Set 27
         * Lore: Accepted Obi-Wan Kenobi as his Padawan learner. Was given orders to protect Queen Amidala at all costs.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("quigon").getBlueprint();

        assertEquals("Qui-Gon Jinn", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        assertEquals("Accepted Obi-Wan Kenobi as his Padawan learner. Was given orders to protect Queen Amidala at all costs.", card.getLore());
        assertTrue(card.hasPersona(Persona.QUIGON));
        assertEquals(ExpansionSet.SET_27, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_27);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("junkyard"));
        return scn;
    }

    private int CostToDeployAnakinToJunkyard(String quigonAt) {
        var scn = Start();
        if (quigonAt != null) scn.MoveCardsToLocation(quigonAt.equals("junkyard") ? scn.GetLSCard("junkyard") : scn.GetDSStartingLocation(), scn.GetLSCard("quigon"));
        scn.MoveCardsToLSHand(scn.GetLSCard("ani"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("ani"));
        scn.LSChooseCard(scn.GetLSCard("junkyard"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("junkyard"), scn.GetLSCard("ani"));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void QuiGonJinnMakesTatooineAnakinDeployMinusTwoWherePresent() {
        assertEquals(4, CostToDeployAnakinToJunkyard(null));
        assertEquals(2, CostToDeployAnakinToJunkyard("junkyard"));
        assertEquals(4, CostToDeployAnakinToJunkyard("elsewhere"));
    }

    private int IconsHere(VirtualTableScenario scn, Icon icon) {
        return scn.GetIconCount(scn.GetLSCard("junkyard"), icon);
    }

    @Test
    public void QuiGonJinnWithTatooineAnakinAddsIconsHere() {
        //test1: +1 of each with [Tatooine] Anakin; test2: none with another Anakin, or with Anakin elsewhere
        var scn = Start();
        var site = scn.GetLSCard("junkyard");
        int dark = IconsHere(scn, Icon.DARK_FORCE);
        int light = IconsHere(scn, Icon.LIGHT_FORCE);
        scn.MoveCardsToLocation(site, scn.GetLSCard("quigon"), scn.GetLSCard("anakin"));
        assertEquals(dark, IconsHere(scn, Icon.DARK_FORCE)); //test2
        scn.MoveCardsToLSHand(scn.GetLSCard("anakin"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ani"));
        assertEquals(dark, IconsHere(scn, Icon.DARK_FORCE));
        assertEquals(light, IconsHere(scn, Icon.LIGHT_FORCE));
        scn.MoveCardsToLocation(site, scn.GetLSCard("ani"));
        assertEquals(dark + 1, IconsHere(scn, Icon.DARK_FORCE)); //test1
        assertEquals(light + 1, IconsHere(scn, Icon.LIGHT_FORCE));
    }

    @Test
    public void QuiGonJinnStopsWeaponsFromTargetingTatooineAnakin() {
        for (boolean quigonThere : new boolean[]{true, false}) {
            var scn = Start();
            var site = scn.GetLSCard("junkyard");
            scn.MoveCardsToLocation(site, scn.GetLSCard("ani"), scn.GetLSCard("han"), scn.GetDSCard("st1"));
            scn.MoveCardsToLocation(quigonThere ? site : scn.GetDSStartingLocation(), scn.GetLSCard("quigon"));
            scn.AttachCardsTo(scn.GetDSCard("st1"), scn.GetDSCard("rifle"));
            StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
            scn.DSActivateForceCheat(4);
            StepTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
            scn.DSInitiateBattle(site);
            scn.PassAllResponses();
            scn.DSUseCardAction(scn.GetDSCard("rifle"));
            assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("han")));
            assertEquals(!quigonThere, scn.DSHasCardChoiceAvailable(scn.GetLSCard("ani")));
        }
    }

    @Test
    public void QuiGonJinnStacksTopCardOfLostPileOnYourPodracerOncePerGame() {
        var scn = Start();
        var quigon = scn.GetLSCard("quigon");
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.MoveCardsToLocation(scn.GetLSCard("junkyard"), quigon);
        scn.AttachCardsTo(scn.GetLSCard("arena"), scn.GetLSCard("race"), scn.GetLSCard("podracer"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost1"), scn.GetLSCard("lost2"));
        assertFalse(scn.LSCardActionAvailable(quigon, "Stack"));
        scn.LSUseCardAction(scn.GetLSCard("race"));
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSUseCardAction(quigon, "Stack");
        scn.LSChooseCard(scn.GetLSCard("podracer"));
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(scn.GetLSCard("podracer"), scn.GetLSCard("lost2")));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("lost1"));
        assertEquals(4, scn.game().getModifiersQuerying().getHighestRaceTotal(scn.gameState(), VirtualTableScenario.LS), scn.epsilon);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(quigon, "Stack"));
    }

    @Test
    public void QuiGonJinnIsImmuneToDarkStrikeMaulStrikesAndAttrition() {
        var scn = Start();
        var quigon = scn.GetLSCard("quigon");
        scn.MoveCardsToLocation(scn.GetLSCard("junkyard"), quigon);
        var modifiers = scn.game().getModifiersQuerying();
        assertTrue(modifiers.isImmuneToCardTitle(scn.gameState(), quigon, Title.Dark_Strike));
        assertTrue(modifiers.isImmuneToCardTitle(scn.gameState(), quigon, Title.Maul_Strikes));
        assertFalse(modifiers.isImmuneToCardTitle(scn.gameState(), quigon, Title.Sense));
        assertTrue(modifiers.getImmunityToAttritionLessThan(scn.gameState(), quigon) > 1000);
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
        else scn.PlayerPass(decider);
    }
}
