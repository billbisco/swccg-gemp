package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_216_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("paige", "216_41");
                    put("ywing", "1_147");
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("tibrin", "6_87");
                    put("poe", "204_8"); // Poe Dameron (Resistance, ability 2)
                    put("finn", "204_6"); // Finn (Resistance, ability 3)
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter (maneuver 3)
                    put("vader", "1_168");
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PaigeTicoStatsAreCorrect() {
        /**
         * Title: Paige Tico
         * Side: Light
         * Type: Resistance
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 5
         * Icons: Resistance, Episode Vii, Virtual Set 16
         * Keywords: Female, Gunner
         * Persona: Paige
         * Set: Virtual Set 16
         * Lore: Female gunner.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("paige").getBlueprint();

        assertEquals("Paige Tico", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Female gunner.", card.getLore());
        assertTrue(card.hasPersona(Persona.PAIGE));
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.RESISTANCE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.RESISTANCE);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.GUNNER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Space(boolean aboard) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("ywing"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetLSCard("ywing"), scn.GetLSCard("torpedoes"));
        if (aboard) scn.BoardAsPassenger(scn.GetLSCard("ywing"), scn.GetLSCard("paige"));
        return scn;
    }

    @Test
    public void PaigeTicoAddsOneToDefenseValueOfAnythingSheIsAboardAsPassenger() {
        var scn = Space(false);
        assertEquals(scn.GetDefense(scn.GetLSCard("ywing")) + 1, Space(true).GetDefense(scn.GetLSCard("ywing")));
    }

    private boolean Hit(boolean aboard) {
        var scn = Space(aboard);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tibrin"));
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("torpedoes"), "Fire");
        Pick(scn, VirtualTableScenario.LS, scn.GetDSCard("tie"));
        Settle(scn);
        return scn.GetDSCard("tie").isHit();
    }

    @Test
    public void PaigeTicoAddsOneToWeaponDestinyDrawsOfAnythingSheIsAboardAsPassenger() {
        //destiny 3 against defense value 3
        assertFalse(Hit(false));
        assertTrue(Hit(true));
    }

    private int TotalPower(boolean outOfPlay, String character) {
        var scn = Start();
        if (outOfPlay) scn.MoveOutOfPlay(scn.GetLSCard("paige"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(character), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        return scn.GetLSTotalPower();
    }

    @Test
    public void PaigeTicoWhileOutOfPlayAddsOneToTotalPowerWhereYouHaveResistanceCharacterOfAbilityTwo() {
        assertEquals(TotalPower(false, "poe") + 1, TotalPower(true, "poe"));
        assertEquals(TotalPower(false, "finn"), TotalPower(true, "finn"));
    }

    @Test
    public void PaigeTicoMayBePlacedOutOfPlayIfJustLost() {
        for (boolean place : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("paige"), scn.GetDSCard("vader"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
            for (int i = 0; i < 60 && !scn.LSDecisionAvailable("Choose Force to lose or a card from battle"); i++) Step(scn);
            scn.LSChooseCard(scn.GetLSCard("paige"));
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("paige"), "out of play");
            if (place) scn.LSUseCardAction(scn.GetLSCard("paige"), "out of play");
            for (int i = 0; i < 40 && scn.IsActiveBattle(); i++) Step(scn);
            if (place) assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("paige").getZone());
            else assertInZone(Zone.LOST_PILE, scn.GetLSCard("paige"));
        }
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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
