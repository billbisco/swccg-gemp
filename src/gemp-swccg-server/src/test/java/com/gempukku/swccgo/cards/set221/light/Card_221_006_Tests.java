package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("planning", "221_6");
                    put("team", "8_78"); // Rebel Strike Team
                    put("endor", "8_68"); // Endor (system)
                    put("falcon", "9_68"); // Gold Squadron 1 (Falcon, [Death Star II])
                    put("oldfalcon", "1_143"); // Millennium Falcon (no [Death Star II] icon)
                    put("madine", "8_14"); // General Crix Madine ([Endor] leader)
                    put("salm", "9_9"); // Colonel Salm ([Death Star II] leader)
                    put("dutch", "1_8"); // (leader without either icon)
                    put("yutani", "8_1"); // ([Endor], no leader)
                    put("pilot", "1_27"); // Rebel Pilot (deploy 2)
                }},
                new HashMap<>() {{
                    put("darkendor", "8_157"); // Endor (system)
                    put("operations", "8_167"); // Endor Operations ([Endor] objective)
                    put("court", "7_296"); // Carbon Chamber Testing (no [Endor] icon)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void StrikePlanningStatsAreCorrect() {
        /**
         * Title: Strike Planning
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Death Star Ii, Virtual Set 21
         * Set: Virtual Set 21
         * Lore: 'General Solo, is your strike team assembled?'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("planning").getBlueprint();

        assertEquals("Strike Planning", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("'General Solo, is your strike team assembled?'", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Table(boolean strikeTeam) {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetLSCard("team"));
        scn.MoveOutOfPlay(scn.GetDSCard("operations"));
        scn.MoveOutOfPlay(scn.GetDSCard("court"));
        scn.StartGame();
        if (strikeTeam) scn.MoveCardsToSideOfTable(scn.GetLSCard("team"));
        return scn;
    }

    private float Generation(VirtualTableScenario scn, PhysicalCardImpl system, String player) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), system, player);
    }

    @Test
    public void StrikePlanningDeploysOnlyIfRebelStrikeTeamOnTable() {
        for (boolean onTable : new boolean[]{true, false}) {
            var scn = Table(onTable);
            scn.MoveCardsToHand(scn.GetLSCard("planning"));
            LSReady(scn, 3);
            assertEquals(onTable, scn.LSCardActionAvailable(scn.GetLSCard("planning"), "Deploy"));
        }
    }

    @Test
    public void StrikePlanningStopsOnlyOpponentsForceGenerationAtYourEndorSystem() {
        var scn = Table(true);
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        assertEquals(2, Generation(scn, scn.GetLSCard("endor"), VirtualTableScenario.DS), scn.epsilon);
        scn.MoveCardsToSideOfTable(scn.GetLSCard("planning"));
        assertEquals(0, Generation(scn, scn.GetLSCard("endor"), VirtualTableScenario.DS), scn.epsilon);
        assertEquals(2, Generation(scn, scn.GetLSCard("endor"), VirtualTableScenario.LS), scn.epsilon);
    }

    @Test
    public void StrikePlanningDoesNotAffectOpponentsEndorSystem() {
        var scn = Table(true);
        scn.MoveLocationToTable(scn.GetDSCard("darkendor"));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("planning"));
        assertEquals(2, Generation(scn, scn.GetDSCard("darkendor"), VirtualTableScenario.DS), scn.epsilon);
    }

    @Test
    public void StrikePlanningDoesNotStopForceGenerationWhileOpponentsEndorObjectiveOnTable() {
        for (String objective : List.of("operations", "court")) {
            var scn = Table(true);
            scn.MoveLocationToTable(scn.GetLSCard("endor"));
            scn.MoveCardsToSideOfTable(scn.GetLSCard("planning"), scn.GetDSCard(objective));
            assertEquals(objective.equals("operations") ? 2 : 0, Generation(scn, scn.GetLSCard("endor"), VirtualTableScenario.DS), scn.epsilon);
        }
    }

    private void TakeLeader(VirtualTableScenario scn, PhysicalCardImpl leader) {
        scn.LSUseCardAction(scn.GetLSCard("planning"), "Take leader");
        for (int i = 0; i < 10 && !mayChoose(scn, VirtualTableScenario.LS, leader); i++) Step(scn);
        for (String other : List.of("dutch", "yutani")) assertTrue(LSOnlySees(scn, other));
        scn.LSChooseCard(leader);
        Settle(scn);
        assertInHand(leader);
        scn.DSPass();
    }

    @Test
    public void StrikePlanningTakesEndorOrDeathStarIILeaderIntoHandTwicePerGame() {
        //test1: only an [Endor] or [Death Star II] leader; test2: not a third time
        var scn = Table(true);
        scn.MoveCardsToSideOfTable(scn.GetLSCard("planning"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("madine"), scn.GetLSCard("salm"), scn.GetLSCard("dutch"), scn.GetLSCard("yutani"));
        TakeLeader(scn, scn.GetLSCard("madine")); //test1
        TakeLeader(scn, scn.GetLSCard("salm"));
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("planning"), "Take leader")); //test2
        StepTo(scn, VirtualTableScenario.DS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("planning"), "Take leader"));
    }

    @Test
    public void StrikePlanningDeploysDeathStarIIFalconFromReserveDeckToEndorSystem() {
        //test1: only the [Death Star II] Falcon; test2: at Endor, for its deploy cost (3, less 2 at Endor, and 2 for its pilot from hand)
        var scn = Table(true);
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("planning"));
        scn.MoveCardsToHand(scn.GetLSCard("pilot"));
        LSReady(scn, 8);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("falcon"), scn.GetLSCard("oldfalcon"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("planning"), "Deploy Falcon");
        for (int i = 0; i < 10 && !LSMayChoose(scn, "falcon"); i++) Step(scn);
        assertTrue(LSOnlySees(scn, "oldfalcon")); //test1
        scn.LSChooseCard(scn.GetLSCard("falcon"));
        Settle(scn);
        assertAtLocation(scn.GetLSCard("endor"), scn.GetLSCard("falcon")); //test2
        assertEquals(1 + 2, force - scn.GetLSForcePileCount());
    }

    @Test
    public void StrikePlanningIsImmuneToAlter() {
        var scn = Table(true);
        scn.MoveCardsToSideOfTable(scn.GetLSCard("planning"));
        assertTrue(ImmuneTo(scn, scn.GetLSCard("planning"), "Alter"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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
}
