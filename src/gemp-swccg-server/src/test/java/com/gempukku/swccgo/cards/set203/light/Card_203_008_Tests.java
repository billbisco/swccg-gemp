package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_203_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("derlin", "203_8");
                    put("charge", "8_90"); // Explosive Charge
                    put("stew", "1_72"); // Beru Stew
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("endor", "1112_9"); // Endor: Ewok Village
                    put("hoth", "1104_10"); // Hoth: Echo Med Lab
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("walker", "1104_30"); // Blizzard Scout 1 (may move as a 'react')
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MajorBrenDerlinStatsAreCorrect() {
        /**
         * Title: Major Bren Derlin
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 5
         * Icons: Rebel, Hoth, Warrior, Virtual Set 3
         * Keywords: Scout
         * Set: Virtual Set 3
         * Lore: Hero of Nentan. Supervised construction of Echo Base on Hoth. Head of base security. At the Mos Eisley Cantina, everyone knows his name.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("derlin").getBlueprint();

        assertEquals("Major Bren Derlin", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Hero of Nentan. Supervised construction of Echo Base on Hoth. Head of base security. At the Mos Eisley Cantina, everyone knows his name.", card.getLore());
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.HOTH);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        return scn;
    }

    private int Cost(String site) {
        var scn = Table();
        scn.MoveCardsToLSHand(scn.GetLSCard("derlin"));
        LSReady(scn, 5);
        return LSPays(scn, "derlin", site == null ? scn.GetDSStartingLocation() : scn.GetLSCard(site));
    }

    @Test
    public void MajorBrenDerlinDeploysFreeToCantinaEndorOrHoth() {
        for (String site : List.of("cantina", "endor", "hoth")) assertEquals(0, Cost(site));
        assertEquals(2, Cost(null));
    }

    @Test
    public void MajorBrenDerlinIsPowerPlusTwoAtCantinaEndorOrHoth() {
        var scn = Table();
        for (String site : List.of("cantina", "endor", "hoth")) {
            scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard("derlin"));
            assertEquals(2 + 2, scn.GetPower(scn.GetLSCard("derlin")));
        }
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("derlin"));
        assertEquals(2, scn.GetPower(scn.GetLSCard("derlin")));
    }

    private boolean MayReact(String derlinAt) {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("cantina"), scn.GetDSCard("walker"));
        if (derlinAt != null) scn.MoveCardsToLocation(derlinAt.equals("to") ? scn.GetDSStartingLocation() : derlinAt.equals("from") ? scn.GetLSCard("cantina") : scn.GetLSStartingLocation(), scn.GetLSCard("derlin"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 10 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("walker"), "react")) return true;
            Step(scn);
        }
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return false;
    }

    @Test
    public void MajorBrenDerlinPreventsOpponentsReactsToOrFromHere() {
        //test1: to here; test2: from here; test3: elsewhere they may
        assertFalse(MayReact("to")); //test1
        assertFalse(MayReact("from")); //test2
        assertTrue(MayReact("elsewhere")); //test3
        assertTrue(MayReact(null));
    }

    @Test
    public void MajorBrenDerlinRetrievesExplosiveChargeIntoHandOncePerGame() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("derlin"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("charge"), scn.GetLSCard("stew"));
        scn.LSUseCardAction(scn.GetLSCard("derlin"), "Explosive Charge");
        scn.PassAllResponses();
        if (scn.LSDecisionAvailable("Choose")) scn.LSChooseCard(scn.GetLSCard("charge"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("charge"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("stew"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("derlin"), "Explosive Charge"));
    }

    private void LSReady(VirtualTableScenario scn, int force) {
        scn.SkipToLSTurn();
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private int LSPays(VirtualTableScenario scn, String card, PhysicalCardImpl target) {
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(card));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
