package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.common.LocationPlacementDirection;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ahsoka", "211_59");
                    put("kanan", "203_6"); // Kanan Jarrus (Padawan)
                    put("kananJedi", "217_38"); // Kanan Jarrus, Jedi Knight
                    put("luke", "1_19");
                    put("platform", "5_83"); // Cloud City: Platform 327 (Docking Bay)
                    put("backdoor", "8_69"); // Endor: Back Door
                    put("dense", "8_72"); // Endor: Dense Forest
                    put("trail", "8_75"); // Endor: Hidden Forest Trail
                }},
                new HashMap<>() {{
                    put("east", "5_169"); // Cloud City: East Platform (Docking Bay)
                    put("maul", "11_54"); // Darth Maul
                    put("vader", "1_168");
                    put("vaderSaber", "108_6"); // Darth Vader With Lightsaber
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("st1", "1_194");
                    put("tagge", "1_178");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AhsokaTanoStatsAreCorrect() {
        /**
         * Title: Ahsoka Tano
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 5
         * Power: 5
         * Ability: 6
         * Forfeit: 7
         * Icons: Rebel, Pilot, Warrior, Warrior, Virtual Set 11
         * Keywords: Female
         * Species: Togruta
         * Persona: Ahsoka
         * Set: Virtual Set 11
         * Lore: Female Togruta.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("ahsoka").getBlueprint();

        assertEquals("Ahsoka Tano", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals("Female Togruta.", card.getLore());
        assertEquals(Species.TOGRUTA, card.getSpecies());
        assertTrue(card.hasPersona(Persona.AHSOKA));
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        for (String site : List.of("dense", "backdoor", "trail")) scn.MoveLocationToTable(scn.GetLSCard(site));
        return scn;
    }

    private int DarkDestiny(VirtualTableScenario scn, String ahsokaSite) {
        scn.MoveCardsToLocation(scn.GetLSCard(ahsokaSite), scn.GetLSCard("ahsoka"));
        scn.MoveCardsToLocation(scn.GetLSCard("dense"), scn.GetLSCard("luke"), scn.GetDSCard("tagge"), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(5);
        scn.PrepareLSDestiny(4);
        scn.DSInitiateBattle(scn.GetLSCard("dense"));
        scn.SkipToDamageSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void AhsokaTanoSubtractsOneFromOpponentsBattleDestinyHere() {
        //test1: opponent's draw -1; test2: not your own; test3: not at another site
        var scn = Start();
        assertEquals(4, DarkDestiny(scn, "dense")); //test1
        assertEquals(4, scn.GetLSTotalDestiny()); //test2
        scn = Start();
        assertEquals(5, DarkDestiny(scn, "backdoor")); //test3
    }

    private boolean MayMove(VirtualTableScenario scn, String turn, PhysicalCardImpl other, String site) {
        scn.MoveCardsToLocation(scn.GetLSCard("backdoor"), scn.GetLSCard("ahsoka"));
        scn.MoveCardsToLocation(scn.GetLSCard(site), other);
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        if (turn.equals(VirtualTableScenario.DS)) StepTo(scn, turn, Phase.DEPLOY);
        if (turn.equals(VirtualTableScenario.DS)) scn.DSPass();
        return scn.LSCardActionAvailable(scn.GetLSCard("ahsoka"), "Move");
    }

    @Test
    public void AhsokaTanoMayMoveToAdjacentPadawanOrSithInAnyDeployPhase() {
        var scn = Start();
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("backdoor"), scn.GetLSCard("dense")));
        for (String turn : List.of(VirtualTableScenario.LS, VirtualTableScenario.DS)) {
            for (boolean padawan : new boolean[]{true, false}) {
                scn = Start();
                assertTrue(MayMove(scn, turn, padawan ? scn.GetLSCard("kanan") : scn.GetDSCard("maul"), "dense"));
                int force = scn.GetLSForcePileCount();
                scn.LSUseCardAction(scn.GetLSCard("ahsoka"), "Move");
                scn.LSChooseCard(scn.GetLSCard("dense"));
                scn.PassAllResponses();
                assertAtLocation(scn.GetLSCard("dense"), scn.GetLSCard("ahsoka"));
                assertEquals(force - 1, scn.GetLSForcePileCount());
            }
        }
    }

    @Test
    public void AhsokaTanoDoesNotMoveInDeployPhaseWithoutPadawanOrSithNextToHer() {
        //test1: a Jedi or a Dark Jedi who is not a Sith; test2: same site or two sites away
        var scn = Start();
        assertFalse(MayMove(scn, VirtualTableScenario.LS, scn.GetLSCard("kananJedi"), "dense")); //test1
        scn = Start();
        assertFalse(MayMove(scn, VirtualTableScenario.LS, scn.GetDSCard("vader"), "dense"));
        scn = Start();
        assertFalse(MayMove(scn, VirtualTableScenario.LS, scn.GetLSCard("kanan"), "backdoor")); //test2
    }

    @Test
    public void AhsokaTanoMovesOnlyToTheSiteWithPadawanOrSith() {
        //test1: the site on her other side is not a choice
        //test2: it is her regular move: she does not move again in the move phase
        var scn = Start();
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("backdoor"), scn.GetLSCard("trail")));
        assertTrue(MayMove(scn, VirtualTableScenario.LS, scn.GetLSCard("kanan"), "dense"));
        scn.LSUseCardAction(scn.GetLSCard("ahsoka"), "Move");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("trail"))); //test1
        scn.LSChooseCard(scn.GetLSCard("dense"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("dense"), scn.GetLSCard("ahsoka"));
        StepTo(scn, VirtualTableScenario.LS, Phase.MOVE);
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("ahsoka"))); //test2
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("kanan")));
    }

    @Test
    public void AhsokaTanoMovesUsingLandspeedOnlyBetweenDockingBays() {
        //no choice of docking bay transit
        var scn = GetScenario();
        scn.StartGame();
        var platform = scn.GetLSCard("platform");
        var east = scn.GetDSCard("east");
        scn.MoveLocationToTable(platform);
        scn.MoveLocationToTable(east, new LocationPlacement(Title.Bespin, null, null, platform, LocationPlacementDirection.RIGHT_OF));
        assertTrue(scn.IsAdjacentTo(platform, east));
        scn.MoveCardsToLocation(platform, scn.GetLSCard("ahsoka"));
        scn.MoveCardsToLocation(east, scn.GetDSCard("maul"));
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        scn.LSUseCardAction(scn.GetLSCard("ahsoka"), "Move");
        scn.LSChooseCard(east);
        scn.PassAllResponses();
        assertAtLocation(east, scn.GetLSCard("ahsoka"));
        assertTrue(scn.game().getModifiersQuerying().hasPerformedRegularMoveThisTurn(scn.GetLSCard("ahsoka")));
    }

    @Test
    public void AhsokaTanoIsNotOfferedTheMoveOutsideDeployPhase() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("backdoor"), scn.GetLSCard("ahsoka"));
        scn.MoveCardsToLocation(scn.GetLSCard("dense"), scn.GetLSCard("kanan"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("ahsoka"), "Move Ahsoka"));
    }

    @Test
    public void AhsokaTanoIsImmuneToPermanentWeapons() {
        //test1: Vader's permanent weapon may target Luke, not her; test2: an ordinary lightsaber may target her
        var scn = Start();
        var dense = scn.GetLSCard("dense");
        scn.MoveCardsToLocation(dense, scn.GetLSCard("ahsoka"), scn.GetLSCard("luke"), scn.GetDSCard("vaderSaber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dense);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("vaderSaber"), "Fire");
        scn.DSUseCardAction(scn.GetDSCard("vaderSaber"), "Fire");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("luke")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("ahsoka"))); //test1

        scn = Start();
        dense = scn.GetLSCard("dense");
        scn.MoveCardsToLocation(dense, scn.GetLSCard("ahsoka"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dense);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("saber"), "Fire");
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("ahsoka"))); //test2
    }

    @Test
    public void AhsokaTanoIsImmuneToAttritionLessThanFive() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSCard("dense"), scn.GetLSCard("ahsoka"));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("ahsoka")), scn.epsilon);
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
