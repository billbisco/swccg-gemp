package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_233_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("eye", "601_233");
                    put("bespin", "5_76"); // Bespin
                    put("objective", "109_4"); // Quiet Mining Colony
                    put("outrider", "10_17"); // Outrider (unique [Independent] starfighter)
                    put("dash", "10_6"); // Dash Rendar
                    put("skate", "10_20"); // Pulsar Skate
                    put("mirax", "10_12");
                    put("falcon", "1_143"); // Millennium Falcon
                    put("han", "1_11");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("slave", "5_177"); // Slave I ([Independent])
                    put("vader", "1_168");
                    put("alter", "1_234");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void BeldonsEyeStatsAreCorrect() {
        /**
         * Title: Beldon's Eye
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 6
         * Icons: Effect, Cloud City, Legacy Block 2
         * Set: Legacy
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("eye").getBlueprint();

        assertEquals("Beldon's Eye", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario StartWithEffect() {
        var scn = GetScenario();
        scn.MoveOutOfPlay(scn.GetLSCard("objective"));
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("eye"));
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        return scn;
    }

    @Test
    public void BeldonsEyeAddsTwoToDefenseValueOfYourIndependentStarshipsAtBespinLocations() {
        var scn = StartWithEffect();
        scn.MoveOutOfPlay(scn.GetLSCard("eye"));
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetLSCard("outrider"), scn.GetLSCard("falcon"), scn.GetDSCard("slave"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("skate"));
        int outrider = scn.GetDefense(scn.GetLSCard("outrider"));
        int falcon = scn.GetDefense(scn.GetLSCard("falcon"));
        int slave = scn.GetDefense(scn.GetDSCard("slave"));
        int skate = scn.GetDefense(scn.GetLSCard("skate"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("eye"));
        assertEquals(outrider + 2, scn.GetDefense(scn.GetLSCard("outrider")));
        assertEquals(falcon, scn.GetDefense(scn.GetLSCard("falcon")));
        assertEquals(slave, scn.GetDefense(scn.GetDSCard("slave")));
        assertEquals(skate, scn.GetDefense(scn.GetLSCard("skate")));
    }

    @Test
    public void BeldonsEyeIsImmuneToAlter() {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    @Test
    public void BeldonsEyeDeploysOnlyDuringYourDeployPhaseWithQuietMiningColony() {
        var scn = StartWithEffect();
        scn.MoveCardsToLSHand(scn.GetLSCard("outrider"), scn.GetLSCard("dash"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("eye"), "Deploy starfighter"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("objective"));
        StepTo(scn, VirtualTableScenario.LS, Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("eye"), "Deploy starfighter"));
    }

    private VirtualTableScenario ReadyToDeploy(String starfighterFrom, String pilotFrom) {
        var scn = StartWithEffect();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("objective"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(12);
        scn.LSActivateMaxForceAndPass();
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("skate"), scn.GetLSCard("mirax"), scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        if (starfighterFrom.equals("hand")) scn.MoveCardsToLSHand(scn.GetLSCard("outrider"));
        else scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("outrider"));
        if (pilotFrom.equals("hand")) scn.MoveCardsToLSHand(scn.GetLSCard("dash"));
        else scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("dash"));
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        return scn;
    }

    @Test
    public void BeldonsEyeDeploysStarfighterFromHandAndPilotFromReserveDeckForOneLessEach() {
        //test1: only unique [Independent] starfighters, then only its matching pilot; test2: each for -1 Force; test3: once per game
        var scn = ReadyToDeploy("hand", "reserve");
        var eye = scn.GetLSCard("eye");
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(eye, "Deploy starfighter");
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("falcon"))); //test1
        scn.LSChooseCard(scn.GetLSCard("outrider"));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("mirax")));
        scn.LSChooseCards(scn.GetLSCard("outrider"), scn.GetLSCard("dash"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("outrider"), scn.GetLSCard("dash")));
        assertAtLocation(scn.GetLSCard("bespin"), scn.GetLSCard("outrider"));
        assertEquals(force - 1 - 2, scn.GetLSForcePileCount()); //test2
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(eye, "Deploy starfighter")); //test3
    }

    @Test
    public void BeldonsEyeDeploysBothFromHandWithoutSearching() {
        var scn = ReadyToDeploy("hand", "hand");
        scn.LSUseCardAction(scn.GetLSCard("eye"), "Deploy starfighter");
        scn.LSExpectDecision("Do you want to search Reserve Deck as well?");
        scn.LSChooseNo();
        scn.LSChooseCard(scn.GetLSCard("outrider"));
        scn.LSChooseCard(scn.GetLSCard("dash"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(scn.GetLSCard("outrider"), scn.GetLSCard("dash")));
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
        else scn.PlayerPass(decider);
    }
}
