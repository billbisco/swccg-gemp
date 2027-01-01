package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.state.WhileInPlayData;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_213_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "213_37");
                    put("falcon", "1_143"); // Millennium Falcon
                    put("kessel", "213_57");
                    put("run", "213_46"); // Kessel Run (V)
                    put("bike", "8_83"); // Speeder Bike
                    put("coax1", "1_28");
                    put("coax2", "1_28");
                    put("red1", "1_144"); // Red 1
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HanSoloStatsAreCorrect() {
        /**
         * Title: Han... Solo
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 2
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Alien, Pilot, Warrior, Virtual Set 13
         * Keywords: Gambler, Smuggler, Thief
         * Species: Corellian
         * Persona: Han
         * Set: Virtual Set 13
         * Lore: Corellian gambler, smuggler, and thief.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("han").getBlueprint();

        assertEquals("Han... Solo", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Corellian gambler, smuggler, and thief.", card.getLore());
        assertEquals(Species.CORELLIAN, card.getSpecies());
        assertTrue(card.hasPersona(Persona.HAN));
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
            add(Keyword.GAMBLER);
            add(Keyword.SMUGGLER);
            add(Keyword.THIEF);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void HanSoloAddsTwoToPowerAndManeuverOfAnythingHePilotsOrDrives() {
        //test1: starship; test2: vehicle
        var scn = Start();
        var kessel = scn.GetLSCard("kessel");
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scn.GetLSCard("falcon"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("bike"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("falcon"))); //test1
        assertEquals(4 + 2, scn.GetManeuver(scn.GetLSCard("falcon")));
        scn.MoveCardsToLSHand(scn.GetLSCard("han"));
        scn.BoardAsPilot(scn.GetLSCard("bike"), scn.GetLSCard("han"));
        assertEquals(1 + 2, scn.GetPower(scn.GetLSCard("bike"))); //test2
        assertEquals(5 + 2, scn.GetManeuver(scn.GetLSCard("bike")));
    }

    private VirtualTableScenario WithKesselRun(boolean hanThere, String... coaxium) {
        var scn = Start();
        var kessel = scn.GetLSCard("kessel");
        scn.MoveLocationToTable(kessel);
        scn.AttachCardsTo(kessel, scn.GetLSCard("run"));
        scn.GetLSCard("run").setWhileInPlayData(new WhileInPlayData(13f));
        for (String card : coaxium) {
            scn.StackCardsOn(scn.GetLSCard("run"), scn.GetLSCard(card));
            scn.GetLSCard(card).setCoaxiumCard(true);
        }
        if (hanThere) {
            scn.MoveCardsToLocation(kessel, scn.GetLSCard("falcon"));
            scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        } else {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        }
        return scn;
    }

    private boolean MayTakeCoaxium(boolean hanThere, String... coaxium) {
        var scn = WithKesselRun(hanThere, coaxium);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        return scn.LSCardActionAvailable(scn.GetLSCard("han"), "Take 'coaxium'");
    }

    @Test
    public void HanSoloMayTakeCoaxiumCardIntoHandOnlyIfExactlyOneHere() {
        assertTrue(MayTakeCoaxium(true, "coax1"));
        assertFalse(MayTakeCoaxium(true, "coax1", "coax2"));
        assertFalse(MayTakeCoaxium(false, "coax1"));
    }

    @Test
    public void HanSoloTakesCoaxiumCardIntoHand() {
        var scn = WithKesselRun(true, "coax1");
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("han"), "Take 'coaxium'");
        for (int i = 0; i < 5 && LSMayChoose(scn, "coax1"); i++) scn.LSChooseCard(scn.GetLSCard("coax1"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("coax1"));
    }

    private float DarkGenerationAtKessel(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSCard("kessel"), VirtualTableScenario.DS);
    }

    private int BattleDestinyDraws(boolean completeRun, String ship) {
        var scn = WithKesselRun(completeRun, "coax1");
        if (!completeRun) {
            scn.SkipToLSTurn(Phase.CONTROL);
        } else {
            scn.SkipToDSTurn(Phase.MOVE);
            StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
            assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("run").getZone());
        }
        if (!completeRun || !ship.equals("falcon")) {
            scn.MoveCardsToLSHand(scn.GetLSCard("han"));
            scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard(ship));
            scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("han"));
        }
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetDSCard("tie"));
        assertEquals(completeRun && ship.equals("falcon") ? 0 : 2, DarkGenerationAtKessel(scn), scn.epsilon);
        StepTo(scn, VirtualTableScenario.LS, Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("kessel"));
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void HanSoloPilotingFalconAfterKesselRunAddsBattleDestinyAndStopsOpponentsForceGenerationHere() {
        assertEquals(1, BattleDestinyDraws(true, "falcon"));
    }

    @Test
    public void HanSoloPilotingFalconWithoutCompletedKesselRunDoesNeither() {
        assertEquals(0, BattleDestinyDraws(false, "falcon"));
    }

    @Test
    public void HanSoloPilotingAnotherStarshipAfterKesselRunDoesNeither() {
        assertEquals(0, BattleDestinyDraws(true, "red1"));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
        else scn.PlayerPass(decider);
    }
}
