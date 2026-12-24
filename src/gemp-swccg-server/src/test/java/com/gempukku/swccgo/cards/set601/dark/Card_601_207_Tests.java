package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_207_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("pilot", "1_29"); // Red Leader
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("card", "601_207");
                    put("onyx2", "200_136"); // Onyx 2
                    put("cannon", "7_324"); // SFS Lx-9.3 Laser Cannons (deploy on a TIE Defender)
                    put("blaster", "1_317"); // Imperial Blaster (a character weapon)
                    put("devastator", "1_301"); // Devastator
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ColonelJendonInOnyx1StatsAreCorrect() {
        /**
         * Title: Colonel Jendon In Onyx 1
         * Side: Dark
         * Type: Starship
         * Subtype: STARFIGHTER
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 5
         * Maneuver: 5
         * Hyperspeed: 3
         * Forfeit: 6
         * Icons: Starship, Death Star II, Pilot, Nav Computer, Legacy Block 6
         * Keywords: Onyx Squadron
         * Persona: Onyx 1
         * Set: Legacy
         * Lore: Designed to emulate Rebel starfighter advantages. Production began shortly before the Battle of Endor. Armed with laser cannons, ion cannons and missile launchers.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Colonel Jendon In Onyx 1", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Designed to emulate Rebel starfighter advantages. Production began shortly before the Battle of Endor. Armed with laser cannons, ion cannons and missile launchers.", card.getLore());
        assertTrue(card.hasPersona(Persona.ONYX_1));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ONYX_SQUADRON);
        }});
    }

    private VirtualTableScenario Table() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        return scn;
    }

    @Test
    public void ColonelJendonInOnyx1HasPermanentPilotJendonOfAbilityTwo() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("card"));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetLSCard("tatooine")));
        assertEquals(5, scn.GetPower(scn.GetDSCard("card")));
        var pilots = scn.GetDSCard("card").getBlueprint().getPermanentsAboard(scn.GetDSCard("card"));
        assertEquals(1, pilots.size());
        assertTrue(pilots.getFirst().hasPersona(scn.game(), Persona.JENDON));
    }

    @Test
    public void ColonelJendonInOnyx1MayDeployAsReact() {
        //test1: offered to a battle at a system; test2: taken, it joins that battle for its deploy cost
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("devastator"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("pilot"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(8);
        scn.LSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.LSInitiateBattle(scn.GetLSCard("tatooine"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("card"), "react"); //test1
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        for (int i = 0; i < 20 && !mayChoose(scn, VirtualTableScenario.DS, scn.GetLSCard("tatooine")); i++) Step(scn);
        scn.DSChooseCard(scn.GetLSCard("tatooine"));
        for (int i = 0; i < 20 && scn.GetDSCard("card").getZone() != Zone.AT_LOCATION; i++) Step(scn);
        assertAtLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("card")); //test2
        assertEquals(force - 4, scn.GetDSForcePileCount());
        for (int i = 0; i < 20 && !scn.DecisionAvailable(scn.GetDecidingPlayer(), "weapons segment action"); i++) Step(scn);
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("card")));
    }

    private VirtualTableScenario Deploy() {
        var scn = Table();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        DSReady(scn, 8);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSFiller(1), scn.GetDSCard("cannon"), scn.GetDSCard("blaster"));
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetLSCard("tatooine"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("card"), "Reserve Deck");
        return scn;
    }

    @Test
    public void ColonelJendonInOnyx1MayDeployWeaponOnOnyx1FromReserveDeckWhenDeployed() {
        //test1: a weapon that deploys on it, no character weapon; test2: declined, nothing deploys and it is not offered again
        var scn = Deploy();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Reserve Deck");
        for (int i = 0; i < 10 && !DSMayChoose(scn, "cannon"); i++) Step(scn);
        assertFalse(DSMayChoose(scn, "blaster"));
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        for (int i = 0; i < 20 && !scn.IsAttachedTo(scn.GetDSCard("card"), scn.GetDSCard("cannon")); i++) {
            if (DSMayChoose(scn, "card")) scn.DSChooseCard(scn.GetDSCard("card"));
            else Step(scn);
        }
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("card"), scn.GetDSCard("cannon"))); //test1

        scn = Deploy();
        scn.DSPass();
        Settle(scn);
        StepTo(scn, VirtualTableScenario.DS, Phase.BATTLE);
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("cannon")); //test2
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Reserve Deck"));
    }

    private int BattleDestinies(boolean here) {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("card"), scn.GetDSCard("devastator"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("pilot"));
        if (here) scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("onyx2"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("tatooine"));
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void ColonelJendonInOnyx1AddsOneBattleDestinyOnlyIfWithOnyx2() {
        assertEquals(BattleDestinies(false) + 1, BattleDestinies(true));
    }

    @Test
    public void ColonelJendonInOnyx1IsImmuneToAttritionLessThanFour() {
        var scn = Table();
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("card"));
        assertEquals(4, Immunity(scn, scn.GetDSCard("card")), scn.epsilon);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
