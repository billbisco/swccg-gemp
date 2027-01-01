package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_213_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("han", "1_11");
                    put("skiff", "1_149"); // Luke's X-34 Landspeeder (may move as a 'react')
                    put("luke", "1_19");
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("vos", "213_4");
                    put("qira", "217_19"); // Qi'ra, Top Lieutenant
                    put("blaster", "1_312"); // Assault Rifle
                    put("storm", "1_194");
                    put("card1", "1_244");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DrydenVosStatsAreCorrect() {
        /**
         * Title: Dryden Vos
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 4
         * Ability: 3
         * Armor: 5
         * Forfeit: 6
         * Icons: Alien, Pilot, Warrior, Virtual Set 13
         * Keywords: Crimson Dawn, Leader, Gangster
         * Persona: Vos
         * Set: Virtual Set 13
         * Lore: Crimson Dawn leader. Gangster.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("vos").getBlueprint();

        assertEquals("Dryden Vos", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Crimson Dawn leader. Gangster.", card.getLore());
        assertTrue(card.hasPersona(Persona.VOS));
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CRIMSON_DAWN);
            add(Keyword.LEADER);
            add(Keyword.GANGSTER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Deploy() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("vos"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("blaster"), scn.GetDSCard("card1"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
        scn.DSDeployCard(scn.GetDSCard("vos"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("vos"), "Deploy weapon");
        return scn;
    }

    @Test
    public void DrydenVosWhenDeployedMayDeployWeaponOnHimselfFromReserveDeck() {
        var scn = Deploy();
        scn.DSUseCardAction(scn.GetDSCard("vos"), "Deploy weapon");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "blaster"));
        assertTrue(DSOnlySees(scn, "card1"));
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vos"), scn.GetDSCard("blaster")));
    }

    @Test
    public void DrydenVosWhenDeployedMayDecline() {
        var scn = Deploy();
        scn.DSPass();
        scn.PassAllResponses();
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("blaster"));
    }

    private int BattleDestinies(boolean armed) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vos"), scn.GetLSCard("ben"));
        if (armed) scn.AttachCardsTo(scn.GetDSCard("vos"), scn.GetDSCard("blaster"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void DrydenVosDrawsOneBattleDestinyIfUnableToOtherwiseOnlyWhileArmed() {
        assertEquals(1, BattleDestinies(true));
        assertEquals(0, BattleDestinies(false));
    }

    private boolean OpponentMayReact(boolean armed, boolean toHere) {
        var scn = Start();
        var here = scn.GetDSStartingLocation();
        var other = scn.GetLSCard("dunes");
        scn.MoveLocationToTable(other);
        assertTrue(scn.IsAdjacentTo(here, other));
        var battle = toHere ? here : other;
        var from = toHere ? other : here;
        scn.MoveCardsToLocation(here, scn.GetDSCard("vos"));
        if (armed) scn.AttachCardsTo(scn.GetDSCard("vos"), scn.GetDSCard("blaster"));
        scn.MoveCardsToLocation(from, scn.GetLSCard("skiff"));
        scn.BoardAsPilot(scn.GetLSCard("skiff"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(battle, scn.GetLSCard("ben"), scn.GetDSCard("storm"));
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(battle);
        for (int i = 0; i < 12 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("skiff"), "react")) return true;
            Step(scn);
        }
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return false;
    }

    @Test
    public void DrydenVosWhileArmedStopsOpponentReactingToOrFromHere() {
        assertTrue(OpponentMayReact(false, true));
        assertTrue(OpponentMayReact(false, false));
        assertFalse(OpponentMayReact(true, true));
        assertFalse(OpponentMayReact(true, false));
    }

    @Test
    public void DrydenVosIsImmuneToAttritionLessThanFiveOrThreeWithQira() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vos"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("qira"));
        assertEquals(5, AttritionImmunity(scn, scn.GetDSCard("vos")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("qira"));
        assertEquals(3, AttritionImmunity(scn, scn.GetDSCard("vos")), scn.epsilon);
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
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
