package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_209_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dodonna", "209_5");
                    put("warroom", "1_139"); // Yavin 4: Massassi War Room
                    put("bay", "1_136"); // Yavin 4: Docking Bay (battleground)
                    put("jungle", "1_137"); // Yavin 4: Jungle (not a battleground)
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                    put("ywing", "1_147");
                    put("xwing", "1_146");
                    put("run", "2_42"); // Attack Run
                }},
                new HashMap<>() {{
                    put("garindan", "1_177"); // Garindan (spy)
                    put("storm", "1_194");
                    put("storm2", "1_194");
                    put("ignition", "2_130"); // Commence Primary Ignition
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GeneralDodonnaStatsAreCorrect() {
        /**
         * Title: General Dodonna
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 2
         * Forfeit: 5
         * Icons: Rebel, Pilot, Warrior, Virtual Set 9
         * Keywords: General, Leader, Captain
         * Set: Virtual Set 9
         * Lore: Skilled tactician and natural leader. Planned attack on Death Star after analyzing technical readouts provided by Princess Leia. Star Destroyer captain during Old Republic.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("dodonna").getBlueprint();

        assertEquals("General Dodonna", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Skilled tactician and natural leader. Planned attack on Death Star after analyzing technical readouts provided by Princess Leia. Star Destroyer captain during Old Republic.", card.getLore());
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
            add(Keyword.CAPTAIN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario AtWarRoom(boolean there) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("warroom"));
        scn.MoveCardsToLocation(there ? scn.GetLSCard("warroom") : scn.GetDSStartingLocation(), scn.GetLSCard("dodonna"));
        return scn;
    }

    @Test
    public void GeneralDodonnaTakesRelatedBattlegroundOrYWingIntoHandOncePerGameAtWarRoom() {
        //test1: a related battleground or a Y-wing; test2: once per game
        var scn = AtWarRoom(true);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("bay"), scn.GetLSCard("jungle"), scn.GetLSCard("eisley"), scn.GetLSCard("ywing"), scn.GetLSCard("xwing"));
        scn.LSUseCardAction(scn.GetLSCard("dodonna"), "Take");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "bay"); i++) Step(scn);
        assertTrue(LSMayChoose(scn, "ywing")); //test1
        assertTrue(LSOnlySees(scn, "jungle"));
        assertTrue(LSOnlySees(scn, "eisley"));
        assertTrue(LSOnlySees(scn, "xwing"));
        scn.LSChooseCard(scn.GetLSCard("bay"));
        Settle(scn);
        assertInHand(scn.GetLSCard("bay"));
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("dodonna"), "Take")); //test2
    }

    @Test
    public void GeneralDodonnaDoesNotTakeCardAwayFromWarRoom() {
        var scn = AtWarRoom(false);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("dodonna"), "Take"));
    }

    private boolean DeploysToWarRoom(String card, boolean dodonnaThere) {
        var scn = AtWarRoom(dodonnaThere);
        scn.MoveCardsToLocation(scn.GetLSCard("warroom"), scn.GetDSCard("storm2"));
        scn.MoveCardsToDSHand(scn.GetDSCard(card));
        DSReady(scn, 4);
        scn.DSDeployCard(scn.GetDSCard(card));
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("warroom"));
    }

    @Test
    public void GeneralDodonnaPresentAtWarRoomStopsOpponentsSpiesFromDeployingHere() {
        assertFalse(DeploysToWarRoom("garindan", true));
        assertTrue(DeploysToWarRoom("garindan", false));
        assertTrue(DeploysToWarRoom("storm", true));
    }

    private float EpicBonus(boolean there, boolean yours) {
        var scn = AtWarRoom(there);
        var epic = yours ? scn.GetLSCard("run") : scn.GetDSCard("ignition");
        var query = scn.game().getModifiersQuerying();
        return (float) query.getModifiersAffectingCard(scn.gameState(), ModifierType.EACH_EPIC_EVENT_DESTINY_DRAW, epic).stream()
                .mapToDouble(m -> m.getEpicEventDestinyModifier(yours ? VirtualTableScenario.LS : VirtualTableScenario.DS, scn.gameState(), query, epic)).sum();
    }

    @Test
    public void GeneralDodonnaPresentAtWarRoomAddsOneToYourEpicEventDestinyDraws() {
        assertEquals(1, EpicBonus(true, true), 0);
        assertEquals(0, EpicBonus(false, true), 0);
        assertEquals(0, EpicBonus(true, false), 0);
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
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
