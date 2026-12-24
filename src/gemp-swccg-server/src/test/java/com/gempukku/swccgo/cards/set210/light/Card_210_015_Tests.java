package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("generators", "210_15");
                    put("trench", "3_63"); // Hoth: Snow Trench (2nd Marker)
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter (3rd Marker)
                    put("ridge", "3_62"); // Hoth: North Ridge (4th Marker)
                    put("atgar", "3_72"); // Atgar Laser Cannon
                    put("atgar2", "3_72");
                    put("trooper1", "1_28");
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("target", "222_13"); // Target The Main Generator
                    put("blizzard2", "3_155"); // Blizzard 2
                    put("cannon", "3_158"); // AT-AT Cannon
                    put("plains", "3_148"); // Hoth: Ice Plains (5th Marker)
                    put("eweb", "3_159"); // E-web Blaster
                    put("st1", "1_194");
                    put("st2", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void HothMainPowerGeneratorsStatsAreCorrect() {
        /**
         * Title: Hoth: Main Power Generators (1st Marker)
         * Side: Light
         * Type: Location
         * Subtype: Site
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Light Force x2, Exterior Site, Planet, Virtual Set 10
         * Keywords: Marker 1
         * Set: Virtual Set 10
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("generators").getBlueprint();
        assertEquals("Hoth: Main Power Generators (1st Marker)", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MARKER_1);
        }});
    }

    private VirtualTableScenario Start(boolean withGenerators) {
        var scn = GetScenario();
        scn.StartGame();
        if (withGenerators) scn.MoveLocationToTable(scn.GetLSCard("generators"));
        for (var site : new PhysicalCardImpl[]{scn.GetLSCard("trench"), scn.GetLSCard("perimeter"), scn.GetLSCard("ridge"), scn.GetDSCard("plains"), scn.GetLSCard("dunes")})
            scn.MoveLocationToTable(site);
        return scn;
    }

    private boolean MayDeployTo(boolean withGenerators, String site) {
        var scn = Start(withGenerators);
        scn.MoveCardsToDSHand(scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("st1"));
        return scn.DSHasCardChoiceAvailable(scn.GetLSCard(site));
    }

    @Test
    public void HothMainPowerGeneratorsPutsHothEnergyShieldRulesInEffect() {
        //test1: 1st to 3rd marker are under the shield; test2: the 4th is not; test3: no shield without this site
        for (String site : List.of("generators", "trench", "perimeter")) assertFalse(MayDeployTo(true, site)); //test1
        assertTrue(MayDeployTo(true, "ridge")); //test2
        assertTrue(MayDeployTo(false, "trench")); //test3
        assertTrue(MayDeployTo(false, "perimeter"));
    }

    @Test
    public void HothMainPowerGeneratorsPowersYourArtilleryWeaponsOnHoth() {
        //test1: on Hoth; test2: not elsewhere; test3: not opponent's; test4: not without this site
        var scn = Start(true);
        scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetLSCard("atgar"));
        scn.AttachCardsTo(scn.GetLSCard("dunes"), scn.GetLSCard("atgar2"));
        scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetDSCard("eweb"));
        var querying = scn.game().getModifiersQuerying();
        assertTrue(querying.isPowered(scn.gameState(), scn.GetLSCard("atgar"))); //test1
        assertFalse(querying.isPowered(scn.gameState(), scn.GetLSCard("atgar2"))); //test2
        assertFalse(querying.isPowered(scn.gameState(), scn.GetDSCard("eweb"))); //test3
        scn = Start(false);
        scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetLSCard("atgar"));
        assertFalse(scn.game().getModifiersQuerying().isPowered(scn.gameState(), scn.GetLSCard("atgar"))); //test4
    }

    private int CostToMove(String player, String from, String to) {
        var scn = Start(true);
        boolean light = player.equals(VirtualTableScenario.LS);
        var card = light ? scn.GetLSCard("trooper1") : scn.GetDSCard("st1");
        scn.MoveCardsToLocation(scn.GetLSCard(from), card);
        StepTo(scn, player, Phase.MOVE);
        int before = light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount();
        if (light) scn.LSMoveCard(card, scn.GetLSCard(to));
        else scn.DSMoveCard(card, scn.GetLSCard(to));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard(to), card);
        return before - (light ? scn.GetLSForcePileCount() : scn.GetDSForcePileCount());
    }

    @Test
    public void HothMainPowerGeneratorsMakesOpponentsMovementToOrFromHereCostOneMore() {
        //test1: from here and to here; test2: between other sites; test3: not your own movement
        assertEquals(2, CostToMove(VirtualTableScenario.DS, "generators", "trench")); //test1
        assertEquals(2, CostToMove(VirtualTableScenario.DS, "trench", "generators"));
        assertEquals(1, CostToMove(VirtualTableScenario.DS, "trench", "perimeter")); //test2
        assertEquals(1, CostToMove(VirtualTableScenario.LS, "trench", "generators")); //test3
    }

    @Test
    public void HothMainPowerGeneratorsCostsLightSideEightForceWhenBlownAway() {
        var scn = Start(true);
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetDSCard("st1"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetDSCard("st2"));
        scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetDSCard("target"));
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetDSCard("blizzard2"));
        scn.AttachCardsTo(scn.GetDSCard("blizzard2"), scn.GetDSCard("cannon"));
        scn.SkipToPhase(Phase.CONTROL);
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("target"), "blow away");
        scn.PrepareDSDestiny(7);
        int light = scn.GetLSLifeForceRemaining();
        scn.DSUseCardAction(scn.GetDSCard("target"), "blow away");
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        for (int i = 0; i < 60 && !scn.AwaitingDSDeployPhaseActions(); i++) Step(scn);
        assertTrue(scn.GetLSCard("generators").isBlownAway());
        assertEquals(light - 8, scn.GetLSLifeForceRemaining());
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
