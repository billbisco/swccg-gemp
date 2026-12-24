package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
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

public class Card_217_013_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("menace", "9_38"); // Menace Fades (Immune to Alter)
                    put("effect", "1_45");
                }},
                new HashMap<>() {{
                    put("lando", "217_13");
                    put("storm", "1_194");
                    put("ponda", "1_190");
                    put("blast", "1_210"); // Blast Door Controls
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void LandoCalrissianVadersBrokerStatsAreCorrect() {
        /**
         * Title: Lando Calrissian, Vader's Broker
         * Side: Dark
         * Type: Alien, Imperial
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 2
         * Power: 3
         * Ability: 3
         * Forfeit: 3
         * Icons: Alien, Imperial, Pilot, Warrior, Cloud City, Virtual Set 17
         * Keywords: Gambler
         * Persona: Lando
         * Set: Virtual Set 17
         * Lore: Scoundrel and gambler. Petty administrator of a small Tibanna gas mining operation. Easily coerced. Has problems of his own. Had dealings with the Tonnika sisters - twice.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("lando").getBlueprint();

        assertEquals("Lando Calrissian, Vader's Broker", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Scoundrel and gambler. Petty administrator of a small Tibanna gas mining operation. Easily coerced. Has problems of his own. Had dealings with the Tonnika sisters - twice.", card.getLore());
        assertTrue(card.hasPersona(Persona.LANDO));
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario With(String companion, boolean cloudCity) {
        var scn = Start();
        scn.MoveCardsToLocation(cloudCity ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetDSCard("lando"));
        if (companion != null) scn.MoveCardsToLocation(cloudCity ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetDSCard(companion));
        return scn;
    }

    @Test
    public void LandoCalrissianVadersBrokerActivatesOneForceOnceDuringOpponentsTurnIfWithImperialOnCloudCity() {
        //test1: not during your turn; test2: 1 Force; test3: once
        var scn = With("storm", true);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("lando"), "Activate 1 Force")); //test1
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("lando"), "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSForcePileCount() - force); //test2
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("lando"), "Activate 1 Force")); //test3
    }

    private boolean MayActivate(String companion, boolean cloudCity) {
        var scn = With(companion, cloudCity);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        return scn.DSCardActionAvailable(scn.GetDSCard("lando"), "Activate 1 Force");
    }

    @Test
    public void LandoCalrissianVadersBrokerActivatesOnlyWithImperialOnCloudCity() {
        assertTrue(MayActivate("storm", true));
        assertFalse(MayActivate("ponda", true));
        assertFalse(MayActivate(null, true));
        assertFalse(MayActivate("storm", false));
    }

    @Test
    public void LandoCalrissianVadersBrokerDrawsTopCardOfReserveDeckOnceDuringYourTurnIfWithAlienOnCloudCity() {
        var scn = With("ponda", true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("blast"));
        scn.DSUseCardAction(scn.GetDSCard("lando"), "Draw top card");
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("blast"));
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("lando"), "Draw top card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("lando"), "Draw top card"));
    }

    @Test
    public void LandoCalrissianVadersBrokerDrawsOnlyWithAlienOnCloudCity() {
        for (int i = 0; i < 3; i++) {
            var scn = With(i == 0 ? "storm" : i == 1 ? null : "ponda", i < 2);
            scn.SkipToPhase(Phase.CONTROL);
            assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("lando"), "Draw top card"));
        }
    }

    @Test
    public void LandoCalrissianVadersBrokerPlacesEffectNotImmuneToAlterInOwnersUsedPileOncePerGame() {
        //test1: either player's Effect, but not one immune to Alter; test2: owner's Used Pile; test3: once per game
        var scn = With(null, false);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("blast"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("menace"), scn.GetLSCard("effect"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("lando"), "Place Effect");
        assertTrue(DSMayChoose(scn, "blast")); //test1
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("effect")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("menace")));
        scn.DSChooseCard(scn.GetLSCard("effect"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("effect")); //test2
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("blast"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("lando"), "Place Effect")); //test3
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
