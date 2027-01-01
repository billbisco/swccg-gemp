package com.gempukku.swccgo.cards.set212.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_212_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("wioslea", "1_15"); // Kal'Falnl C'ndros (alien)
                    put("uutkik", "1283_19"); // steals a weapon from opponent's Lost Pile
                }},
                new HashMap<>() {{
                    put("gideon", "212_2");
                    put("adjacent", "3_144"); // Hoth: Defensive Perimeter
                    put("eweb", "3_159"); // E-web Blaster
                    put("storm", "1_194"); // Stormtrooper
                    put("pilot", "1_166"); // Colonel Wullf Yularen (an Imperial, not a stormtrooper)
                    put("tie", "1_303"); // TIE Advanced x1
                    put("cannon", "1_312"); // Blaster Rifle
                    put("naboo", "12_169");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("3_149"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void MoffGideonStatsAreCorrect() {
        /**
         * Title: Moff Gideon
         * Side: Dark
         * Type: Imperial
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 4
         * Power: 3
         * Ability: 4
         * Forfeit: 6
         * Icons: Imperial, Pilot, Warrior, Virtual Set 12
         * Keywords: Leader, Moff
         * Persona: Gideon
         * Set: Virtual Set 12
         * Lore: ISB leader.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("gideon").getBlueprint();

        assertEquals("Moff Gideon", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("ISB leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.GIDEON));
        assertEquals(ExpansionSet.SET_12, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_12);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.MOFF);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void MoffGideonAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("tie"));
        int power = scn.GetPower(scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("gideon"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("tie")));
    }

    private VirtualTableScenario WithRebels() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("adjacent"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("gideon"), scn.GetLSCard("luke"), scn.GetLSCard("wioslea"));
        scn.MoveCardsToLocation(scn.GetDSCard("adjacent"), scn.GetLSCard("trooper"));
        return scn;
    }

    @Test
    public void MoffGideonMakesRebelsHerePowerMinusOne() {
        //test1: a Rebel here; test2: not an alien; test3: not at an adjacent site
        var scn = WithRebels();
        assertEquals(3 - 1, scn.GetPower(scn.GetLSCard("luke"))); //test1
        assertEquals(1, scn.GetPower(scn.GetLSCard("wioslea"))); //test2
        assertEquals(1, scn.GetPower(scn.GetLSCard("trooper"))); //test3
    }

    @Test
    public void MoffGideonWithYourEWebBlasterHereMakesRebelsAtAdjacentSitesPowerMinusOne() {
        var scn = WithRebels();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("eweb"));
        assertEquals(0, scn.GetPower(scn.GetLSCard("trooper")));
        assertEquals(3 - 1, scn.GetPower(scn.GetLSCard("luke")));
    }

    @Test
    public void MoffGideonGetsNothingFromAnEWebBlasterOpponentStole() {
        var scn = WithRebels();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("uutkik"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("eweb"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("uutkik"));
        scn.LSChooseCard(scn.GetDSCard("eweb"));
        scn.PassAllResponses();
        assertEquals(VirtualTableScenario.LS, scn.GetDSCard("eweb").getOwner());

        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("eweb"));
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetDSCard("eweb")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("trooper")));
    }

    private VirtualTableScenario Deployed(int force) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("adjacent"));
        scn.MoveCardsToDSHand(scn.GetDSCard("gideon"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.DSActivateForceCheat(force);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("eweb"), scn.GetDSCard("storm"), scn.GetDSCard("cannon"), scn.GetDSCard("pilot"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("gideon"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("gideon"), "Deploy");
        return scn;
    }

    @Test
    public void MoffGideonWhenDeployedDeploysEWebBlasterOrStormtrooperHereForMinusTwoForce() {
        //test1: E-web blaster or stormtrooper, no other weapon or Imperial; test2: only here; test3: E-web blaster (3) for 1
        var scn = Deployed(6);
        scn.DSUseCardAction(scn.GetDSCard("gideon"));
        assertTrue(DSMayChoose(scn, "eweb")); //test1
        assertTrue(DSMayChoose(scn, "storm"));
        assertTrue(DSOnlySees(scn, "cannon"));
        assertTrue(DSOnlySees(scn, "pilot"));
        int force = scn.GetDSForcePileCount();
        scn.DSChooseCard(scn.GetDSCard("eweb"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("adjacent"))); //test2
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetDSCard("eweb")));
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test3
    }

    @Test
    public void MoffGideonDeployedMayDecline() {
        var scn = Deployed(6);
        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(Zone.RESERVE_DECK, scn.GetDSCard("eweb").getZone());
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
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
