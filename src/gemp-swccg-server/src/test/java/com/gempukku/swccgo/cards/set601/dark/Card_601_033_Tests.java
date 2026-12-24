package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_601_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lsclaw", "13_11"); // Colo Claw Fish
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                    put("trooper3", "1_28");
                    put("scout", "3_16");
                    put("jawa1", "1_12");
                    put("jawa2", "1_12");
                }},
                new HashMap<>() {{
                    put("sentry", "601_33");
                    put("claw", "13_60"); // Colo Claw Fish
                    put("st1", "1_194");
                    put("st2", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DeathStarSentryStatsAreCorrect() {
        /**
         * Title: Death Star Sentry
         * Side: Dark
         * Type: Defensive Shield
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Defensive Shield, Reflections Iii, Legacy Block D
         * Set: Virtual Set D
         * Lore: Death Star troopers on sentry duty observe and direct incoming starships and monitor other critical sites. They perform sensor scans for life forms and weapons.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("sentry").getBlueprint();

        assertEquals("Death Star Sentry", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals("Death Star troopers on sentry duty observe and direct incoming starships and monitor other critical sites. They perform sensor scans for life forms and weapons.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.LEGACY_BLOCK_D);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void DeathStarSentryCancelsColoClawFishOnTable() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("sentry"), scn.GetDSCard("claw"), scn.GetLSCard("lsclaw"));
        ChooseWhenAsked(scn, VirtualTableScenario.DS, scn.GetDSCard("claw"));
        for (int i = 0; i < 30 && !scn.AwaitingLSControlPhaseActions(); i++) Step(scn);
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("claw").getZone());
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("lsclaw").getZone());
    }

    @Test
    public void DeathStarSentryCancelsColoClawFishBeingDeployed() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("sentry"));
        scn.MoveCardsToLSHand(scn.GetLSCard("lsclaw"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("lsclaw"));
        for (int i = 0; i < 20 && !scn.AwaitingDSDeployPhaseActions(); i++) Step(scn);
        assertEquals(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("lsclaw").getZone());
    }

    private int CostToDeploy(boolean light, boolean sentry, String card, String... copiesHere) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        if (sentry) scn.MoveCardsToSideOfTable(scn.GetDSCard("sentry"));
        for (String copy : copiesHere) scn.MoveCardsToLocation(site, light ? scn.GetLSCard(copy) : scn.GetDSCard(copy));
        var deploying = light ? scn.GetLSCard(card) : scn.GetDSCard(card);
        scn.MoveCardsToHand(deploying);
        if (light) scn.SkipToLSTurn(Phase.CONTROL);
        else scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(6);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount();
        if (light) {
            scn.LSDeployCard(deploying);
            scn.LSChooseCard(site);
        } else {
            scn.DSDeployCard(deploying);
            scn.DSChooseCard(site);
        }
        scn.PassAllResponses();
        assertAtLocation(site, deploying);
        return force - (light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount());
    }

    @Test
    public void DeathStarSentryOpponentUsesOneMoreForceForEachCopyAtThatLocation() {
        //test1: none there; test2: one; test3: two; test4: another card there does not count; test5: without the shield
        assertEquals(1, CostToDeploy(true, true, "trooper1")); //test1
        assertEquals(1 + 1, CostToDeploy(true, true, "trooper1", "trooper2")); //test2
        assertEquals(1 + 2, CostToDeploy(true, true, "trooper1", "trooper2", "trooper3")); //test3
        assertEquals(1, CostToDeploy(true, true, "trooper1", "scout")); //test4
        assertEquals(1, CostToDeploy(true, false, "trooper1", "trooper2")); //test5
    }

    @Test
    public void DeathStarSentryDoesNotAffectYourOwnCards() {
        assertEquals(1, CostToDeploy(false, true, "st1", "st2"));
    }

    @Test
    public void DeathStarSentryDoesNotAffectJawas() {
        assertEquals(CostToDeploy(true, false, "jawa1", "jawa2"), CostToDeploy(true, true, "jawa1", "jawa2"));
    }

    private void ChooseWhenAsked(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 20 && !scn.HasCardChoiceAvailable(player, card); i++) Step(scn);
        scn.ChooseCards(player, card);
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
