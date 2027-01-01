package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("assignments", "211_52");
                    put("red3", "1_145"); // Red 3
                    put("biggs", "1_3"); // Biggs Darklighter
                    put("red8", "200_66"); // Red 8 (permanent pilot)
                    put("rogue3", "3_68"); // Rogue 3 (vehicle)
                    put("wedge", "7_12"); // Commander Wedge Antilles
                    put("falcon", "1_143"); // Millennium Falcon
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SquadronAssignmentsStatsAreCorrect() {
        /**
         * Title: Squadron Assignments
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Death Star Ii, Virtual Set 11
         * Set: Virtual Set 11
         * Lore: Rebel starfighter squadrons take great pride in their proficiency and dedication. Alliance pilots train relentlessly until man and machine function as one.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("assignments").getBlueprint();

        assertEquals("Squadron Assignments", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Rebel starfighter squadrons take great pride in their proficiency and dedication. Alliance pilots train relentlessly until man and machine function as one.", card.getLore());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(String... hand) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("assignments"));
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("red3"), scn.GetLSCard("biggs"), scn.GetLSCard("rogue3"), scn.GetLSCard("wedge"), scn.GetLSCard("red8"), scn.GetLSCard("falcon"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(8);
        for (String card : hand) scn.MoveCardsToLSHand(scn.GetLSCard(card));
        return scn;
    }

    private void DeploysTogether(String revealed, String searched, String ship, String pilot, boolean space) {
        var scn = Table(revealed);
        var target = space ? scn.GetDSCard("dantooine") : scn.GetDSStartingLocation();
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("assignments"), "Reveal");
        if (LSMayChoose(scn, scn.GetLSCard(revealed))) scn.LSChooseCard(scn.GetLSCard(revealed));
        PassUntil(scn, () -> LSMayChoose(scn, scn.GetLSCard(searched)));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("falcon")));
        assertFalse(LSMayChoose(scn, scn.GetLSCard(searched.equals("wedge") ? "biggs" : searched.equals("biggs") ? "wedge" : searched.equals("red3") ? "rogue3" : "red3")));
        scn.LSChooseCard(scn.GetLSCard(searched));
        for (int i = 0; i < 20 && scn.GetLSCard(ship).getZone() != Zone.AT_LOCATION; i++) {
            if (LSMayChoose(scn, target)) scn.LSChooseCard(target);
            else Step(scn);
        }
        assertAtLocation(target, scn.GetLSCard(ship));
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard(ship), scn.GetLSCard(pilot)));
        Settle(scn);
        assertEquals(scn.GetLSCard(ship).getBlueprint().getDeployCost() + scn.GetLSCard(pilot).getBlueprint().getDeployCost(), force - scn.GetLSForcePileCount(), scn.epsilon);
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("assignments"), "Reveal"));
    }

    @Test
    public void SquadronAssignmentsRevealsRedSquadronStarfighterToDeployItWithMatchingPilotFromReserveDeck() {
        DeploysTogether("red3", "biggs", "red3", "biggs", true);
    }

    @Test
    public void SquadronAssignmentsRevealsPilotToDeployMatchingRedSquadronStarfighterFromReserveDeck() {
        DeploysTogether("biggs", "red3", "red3", "biggs", true);
    }

    @Test
    public void SquadronAssignmentsRevealsRogueSquadronVehicleToDeployItWithMatchingPilotFromReserveDeck() {
        DeploysTogether("rogue3", "wedge", "rogue3", "wedge", false);
    }

    private boolean MayReveal(String card) {
        var scn = Table(card);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn.LSCardActionAvailable(scn.GetLSCard("assignments"), "Reveal");
    }

    @Test
    public void SquadronAssignmentsRevealsOnlyUnpilotedRedOrRogueSquadronShipOrPilot() {
        //test1: Red Squadron; test2: a permanent pilot aboard; test3: another squadron; test4: a character who is no pilot
        assertTrue(MayReveal("red3")); //test1
        assertFalse(MayReveal("red8")); //test2
        assertFalse(MayReveal("falcon")); //test3
        assertFalse(MayReveal("trooper")); //test4
    }

    @Test
    public void SquadronAssignmentsWorksOnlyDuringYourDeployPhase() {
        //test1: your control phase; test2: your deploy phase; test3: the opponent's deploy phase
        var scn = Table("red3");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("assignments"), "Reveal")); //test1
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("assignments"), "Reveal")); //test2
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("assignments"), "Reveal")); //test3
    }

    @Test
    public void SquadronAssignmentsDeploysOnTableAndIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("assignments"));
        LSReady(scn, 1);
        scn.LSDeployCard(scn.GetLSCard("assignments"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("assignments"));
        assertTrue(ImmuneTo(scn, scn.GetLSCard("assignments"), Title.Alter));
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

    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        return mayChoose(scn, VirtualTableScenario.LS, card);
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private void PassUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 80 && !reached.getAsBoolean(); i++) Step(scn);
        assertTrue(reached.getAsBoolean());
    }
}
