package com.gempukku.swccgo.cards.set222.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_222_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fades", "9_38"); // Menace Fades
                    put("alter", "1_71"); // Alter
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("threepio", "1_5");
                }},
                new HashMap<>() {{
                    put("labs", "222_8");
                    put("ig88", "4_101"); // IG-88
                    put("guard", "211_60"); // IG MagnaGuard
                    put("guard2", "211_60"); // IG MagnaGuard
                    put("trooper", "1_194");
                    put("hand", "211_23"); // Invisible Hand
                    put("tatooine", "1_289"); // Tatooine
                    put("prisoner", "211_11"); // Insidious Prisoner
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HolowanLaboratoriesStatsAreCorrect() {
        /**
         * Title: Holowan Laboratories
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Episode I, Virtual Set 22
         * Set: Virtual Set 22
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("labs").getBlueprint();

        assertEquals("Holowan Laboratories", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("labs"));
        return scn;
    }

    private VirtualTableScenario AfterLoss(String card) {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(card));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(scn.GetDSCard("labs"), new LoseCardFromTableEffect(new TopLevelGameTextAction(scn.GetDSCard("labs"), scn.GetDSCard("labs").getCardId()), scn.GetDSCard(card)));
        for (int i = 0; i < 12 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("labs"), "Stack"); i++) {
            if (scn.AwaitingLSControlPhaseActions()) break;
            Step(scn);
        }
        return scn;
    }

    @Test
    public void HolowanLaboratoriesMayStackYourLostIG88OrMagnaGuard() {
        for (String card : new String[]{"ig88", "guard"}) {
            var scn = AfterLoss(card);
            scn.DSUseCardAction(scn.GetDSCard("labs"), "Stack");
            scn.PassAllResponses();
            assertTrue(scn.IsStackedOn(scn.GetDSCard("labs"), scn.GetDSCard(card)));
        }
        var scn = AfterLoss("trooper");
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("trooper"));
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("labs"), "Stack"));
    }

    @Test
    public void HolowanLaboratoriesStackingMayBeDeclined() {
        var scn = AfterLoss("guard");
        scn.DSPass();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("guard"));
    }

    private VirtualTableScenario DeployPhase(boolean prisoner) {
        var scn = Table();
        scn.StackCardsOn(scn.GetDSCard("labs"), scn.GetDSCard("guard"), scn.GetDSCard("guard2"));
        if (prisoner) scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("prisoner"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void HolowanLaboratoriesDeploysDroidToSameSiteAsInsidiousPrisonerOncePerTurnForItsDeployCost() {
        var scn = DeployPhase(true);
        int pile = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("labs"), "Deploy a droid");
        for (int i = 0; i < 12 && !scn.GetDSCard("guard").getZone().isInPlay() && !scn.GetDSCard("guard2").getZone().isInPlay(); i++) {
            if (DSMayChoose(scn, "guard")) scn.DSChooseCard(scn.GetDSCard("guard"));
            else if (scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation())) {
                assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
                scn.DSChooseCard(scn.GetDSStartingLocation());
            }
            else Step(scn);
        }
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("guard"));
        assertEquals(3, pile - scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("labs"), "Deploy a droid"));
    }

    @Test
    public void HolowanLaboratoriesDoesNotDeployDroidWithoutInsidiousPrisoner() {
        var scn = DeployPhase(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("labs"), "Deploy a droid"));
    }

    private boolean MenaceFadesSuspended(int guards) {
        var scn = Table();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("hand"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("fades"));
        scn.BoardAsPassenger(scn.GetDSCard("hand"), scn.GetDSCard("guard"));
        if (guards == 2) scn.BoardAsPassenger(scn.GetDSCard("hand"), scn.GetDSCard("guard2"));
        else scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("guard2"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn.GetLSCard("fades").isSuspended();
    }

    @Test
    public void HolowanLaboratoriesSuspendsMenaceFadesWhileTwoMagnaGuardsAboardInvisibleHand() {
        assertTrue(MenaceFadesSuspended(2));
        assertFalse(MenaceFadesSuspended(1));
    }

    @Test
    public void HolowanLaboratoriesIsImmuneToAlter() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ben"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
