package com.gempukku.swccgo.cards.set225.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_225_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker (warrior)
                    put("han", "1_11");
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("saber", "1_155"); // Jedi Lightsaber
                    put("clash", "5_38"); // Clash Of Sabers
                    put("nabrun", "1_97"); // Nabrun Leids
                    put("alter", "1_71"); // Alter
                    put("cody", "601_219"); // Commander Cody
                    put("rex", "200_3"); // Captain Rex, 501st Legion
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("stranded", "225_6");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void StrandedStatsAreCorrect() {
        /**
         * Title: Stranded
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNRESTRICTED
         * Destiny: 4
         * Icons: Effect, Virtual Set 25
         * Keywords: Deploys On Characters
         * Set: Virtual Set 25
         * Lore: Imperial troopers use tactics to strand and cut off fugitives. Only daring and unpredictable actions gave Luke and Leia a chance to escape.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("stranded").getBlueprint();

        assertEquals("Stranded", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Imperial troopers use tactics to strand and cut off fugitives. Only daring and unpredictable actions gave Luke and Leia a chance to escape.", card.getLore());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario StrandedOn(String bearer) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("trooper"));
        if (bearer != null) scn.AttachCardsTo(bearer.equals("trooper") ? scn.GetDSCard("trooper") : scn.GetLSCard(bearer), scn.GetDSCard("stranded"));
        return scn;
    }

    @Test
    public void StrandedDeploysOnAnyCharacter() {
        var scn = StrandedOn(null);
        scn.MoveCardsToDSHand(scn.GetDSCard("stranded"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("stranded"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("han"), scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("han"), scn.GetDSCard("stranded")));
    }

    @Test
    public void StrandedStopsLukeOrLeiaMovingExceptDuringTheirOwnersMovePhase() {
        //test1: Luke may move in the Light Side move phase; test2: not in the Dark Side one; test3: Han is not affected
        var scn = StrandedOn("luke");
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), scn.GetLSCard("han")));
        assertTrue(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), scn.GetLSCard("luke"))); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), scn.GetLSCard("luke")));
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("luke"))); //test1
        scn = StrandedOn("han");
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), scn.GetLSCard("han"))); //test3
    }

    @Test
    public void StrandedStopsClashOfSabersTargetingTheCharacter() {
        for (boolean stranded : new boolean[]{true, false}) {
            var scn = StrandedOn(stranded ? "trooper" : null);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
            scn.MoveCardsToLSHand(scn.GetLSCard("clash"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(4);
            scn.SkipToPhase(Phase.DEPLOY);
            scn.LSPlayCard(scn.GetLSCard("clash"), "Prevent");
            assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
            assertEquals(!stranded, scn.LSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        }
    }

    private boolean MayCancelDestiny(boolean stranded) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("cody"), scn.GetLSCard("rex"));
        if (stranded) scn.AttachCardsTo(scn.GetLSCard("rex"), scn.GetDSCard("stranded"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("cody"), "Cancel")) return true;
            Step(scn);
        }
        return false;
    }

    @Test
    public void StrandedStopsOpponentCancelingBattleDestinyDrawsHere() {
        assertFalse(MayCancelDestiny(true));
        assertTrue(MayCancelDestiny(false));
    }

    @Test
    public void StrandedCancelsNabrunLeids() {
        for (boolean stranded : new boolean[]{true, false}) {
            var scn = StrandedOn(stranded ? "han" : null);
            scn.MoveCardsToLSHand(scn.GetLSCard("nabrun"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(9);
            scn.LSPlayCard(scn.GetLSCard("nabrun"));
            for (int i = 0; i < 40 && scn.GetLSCard("nabrun").getZone() != Zone.LOST_PILE && scn.GetLSCard("nabrun").getZone() != Zone.USED_PILE; i++) {
                if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("han"))) scn.LSChooseCard(scn.GetLSCard("han"));
                else if (scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation())) scn.LSChooseCard(scn.GetDSStartingLocation());
                else if (scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation())) scn.LSChooseCard(scn.GetLSStartingLocation());
                else if (scn.LSDecisionAvailable("Do you want")) scn.LSChooseYes();
                else Step(scn);
                scn.PrepareLSDestiny(1);
            }
            scn.PassAllResponses();
            assertAtLocation(stranded ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        }
    }

    @Test
    public void StrandedIsImmuneToAlter() {
        var scn = StrandedOn("trooper");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ben"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
