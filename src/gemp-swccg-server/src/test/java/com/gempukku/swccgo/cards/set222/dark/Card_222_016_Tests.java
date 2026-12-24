package com.gempukku.swccgo.cards.set222.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_222_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                    put("ridge", "12_76"); // Coruscant: Jedi Council Chamber
                    put("alter", "1_71");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("machination", "222_16");
                    put("malediction", "221_40"); // Vader's Malediction
                    put("vader", "1_168");
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("castle", "209_50"); // Mustafar: Vader's Castle
                    put("mustafar", "210_39"); // Mustafar
                    put("kessel", "1_288");
                    put("rifle", "1_312");
                    put("desert", "6_169"); // Tatooine: Desert
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void VadersMachinationStatsAreCorrect() {
        /**
         * Title: Vader's Machination
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Cloud City, Virtual Set 22
         * Set: Virtual Set 22
         * Lore: 'Join me, and together we can rule the galaxy as father and son.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("machination").getBlueprint();

        assertEquals("Vader's Machination", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("'Join me, and together we can rule the galaxy as father and son.'", card.getLore());
        assertEquals(ExpansionSet.SET_22, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_22);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        return scn;
    }

    private VirtualTableScenario StartWithEffect() {
        var scn = Start();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("machination"));
        return scn;
    }

    @Test
    public void VadersMachinationDeploysOnlyWithVadersMalediction() {
        for (boolean malediction : new boolean[]{true, false}) {
            var scn = Start();
            if (malediction) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("malediction"));
            scn.MoveCardsToDSHand(scn.GetDSCard("machination"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(malediction, scn.DSCardPlayAvailable(scn.GetDSCard("machination")));
            if (malediction) {
                scn.DSDeployCard(scn.GetDSCard("machination"));
                scn.PassAllResponses();
                assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("machination"));
            }
        }
    }

    @Test
    public void VadersMachinationDeploysMustafarLocationOrLightsaberOncePerTurn() {
        //test1: a Mustafar location or a lightsaber; test2: once per turn
        var scn = StartWithEffect();
        var machination = scn.GetDSCard("machination");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("saber"), scn.GetDSCard("castle"), scn.GetDSCard("mustafar"), scn.GetDSCard("kessel"), scn.GetDSCard("rifle"));
        scn.DSUseCardAction(machination, "Deploy card from Reserve Deck");
        for (String card : List.of("saber", "castle", "mustafar"))
            assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))); //test1
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("kessel")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("rifle")));
        scn.DSChooseCard(scn.GetDSCard("saber"));
        for (int i = 0; i < 6 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            if (scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader"))) scn.DSChooseCard(scn.GetDSCard("vader"));
            else scn.PassAllResponses();
        }
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetDSCard("saber")));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(machination, "Deploy")); //test2
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(machination, "Deploy"));
    }

    private boolean RelocateOffered(VirtualTableScenario scn, String player, PhysicalCardImpl site, String character) {
        scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        if (player.equals(VirtualTableScenario.LS)) scn.SkipToLSTurn();
        else {
            StepTo(scn, VirtualTableScenario.LS, Phase.DRAW);
            for (int i = 0; i < 30 && !scn.GetCurrentPlayer().equals(VirtualTableScenario.DS); i++) Step(scn);
        }
        for (int i = 0; i < 12 && !(scn.GetCurrentPhase() == Phase.CONTROL && (scn.AwaitingLSControlPhaseActions() || scn.AwaitingDSControlPhaseActions())); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("machination"), "Relocate Vader")) return true;
            Step(scn);
        }
        assertEquals(Phase.CONTROL, scn.GetCurrentPhase());
        return false;
    }

    @Test
    public void VadersMachinationRelocatesVaderFromChasmWalkwayToOpponentsBattlegroundSite() {
        //test1: opponent's battleground site only: not a non-battleground, not your own; test2: for free; test3: as his regular move
        var scn = StartWithEffect();
        scn.MoveLocationToTable(scn.GetDSCard("desert"));
        assertTrue(RelocateOffered(scn, VirtualTableScenario.LS, scn.GetLSStartingLocation(), "vader"));
        int before = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("machination"), "Relocate Vader");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("ridge"))); //test1
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("desert"), scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetLSCard("dunes"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("dunes"), scn.GetDSCard("vader"));
        assertEquals(before, scn.GetDSForcePileCount()); //test2
        assertTrue(scn.game().getModifiersQuerying().hasPerformedRegularMoveThisTurn(scn.GetDSCard("vader"))); //test3
    }

    @Test
    public void VadersMachinationRelocatesVaderBackToChasmWalkway() {
        var scn = StartWithEffect();
        assertTrue(RelocateOffered(scn, VirtualTableScenario.LS, scn.GetLSCard("dunes"), "vader"));
        scn.DSUseCardAction(scn.GetDSCard("machination"), "Relocate Vader");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        if (scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation())) scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
    }

    @Test
    public void VadersMachinationDoesNotRelocateOtherwise() {
        //test1: Vader at your own site; test2: at the start of your own control phase; test3: another character
        var scn = StartWithEffect();
        assertFalse(RelocateOffered(scn, VirtualTableScenario.LS, scn.GetDSStartingLocation(), "vader")); //test1
        scn = StartWithEffect();
        assertFalse(RelocateOffered(scn, VirtualTableScenario.DS, scn.GetLSStartingLocation(), "vader")); //test2
        scn = StartWithEffect();
        assertFalse(RelocateOffered(scn, VirtualTableScenario.LS, scn.GetLSStartingLocation(), "st1")); //test3
    }

    @Test
    public void VadersMachinationIsImmuneToAlter() {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alter")));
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
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
