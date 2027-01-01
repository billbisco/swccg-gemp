package com.gempukku.swccgo.cards.set200.dark;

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

public class Card_200_132_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing (ability 1)
                }},
                new HashMap<>() {{
                    put("onyx1", "200_132");
                    put("onyx2", "200_136"); // Onyx 2
                    put("tie", "1_304");
                    put("tie2", "1_304");
                    put("cannon", "9_181"); // SFS L-s7.2 TIE Cannon
                    put("blaster", "1_317"); // Imperial Blaster (character weapon)
                    put("jendon", "9_105"); // Colonel Jendon
                    put("dantooine", "1_282");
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
         * Icons: Starship, Death Star Ii, Pilot, Nav Computer, Virtual Set 0
         * Keywords: Onyx Squadron
         * Set: Virtual Set 0
         * Lore: Designed to emulate Rebel starfighter advantages. Production began shortly before the Battle of Endor. Armed with laser cannons, ion cannons and missile launchers.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("onyx1").getBlueprint();

        assertEquals("Colonel Jendon In Onyx 1", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Designed to emulate Rebel starfighter advantages. Production began shortly before the Battle of Endor. Armed with laser cannons, ion cannons and missile launchers.", card.getLore());
        assertEquals("May deploy as a 'react'. Permanent pilot is •Jendon who provides ability of 2. When deployed may [download] a weapon on Onyx 1. Adds one battle destiny if with Onyx 2. Immune to attrition < 4.", card.getGameText());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_DEFENDER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ONYX_SQUADRON);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Space() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        return scn;
    }

    @Test
    public void ColonelJendonInOnyx1PermanentPilotIsJendonWithAbilityOfTwo() {
        //test1: ability 2; test2: the character Jendon may not deploy meanwhile
        var scn = Space();
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("onyx1"));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSCard("dantooine"))); //test1
        scn.MoveCardsToDSHand(scn.GetDSCard("jendon"));
        DSReady(scn, 6);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("jendon"))); //test2
        var without = Space();
        without.MoveCardsToDSHand(without.GetDSCard("jendon"));
        DSReady(without, 6);
        assertTrue(without.DSDeployAvailable(without.GetDSCard("jendon")));
    }

    @Test
    public void ColonelJendonInOnyx1MayDeployAsReact() {
        var scn = Space();
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(scn.GetDSCard("onyx1"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSCard("dantooine"));
        PassUntil(scn, () -> DSOffered(scn, scn.GetDSCard("onyx1"), "react"));
        scn.DSUseCardAction(scn.GetDSCard("onyx1"), "react");
        for (int i = 0; i < 20 && scn.GetDSCard("onyx1").getZone() != Zone.AT_LOCATION; i++) {
            if (DSMayChoose(scn, scn.GetDSCard("dantooine"))) scn.DSChooseCard(scn.GetDSCard("dantooine"));
            else Step(scn);
        }
        assertAtLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("onyx1"));
        PassUntil(scn, () -> scn.IsParticipatingInBattle(scn.GetDSCard("onyx1")));
    }

    private VirtualTableScenario JustDeployed() {
        var scn = Space();
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie"));
        scn.MoveCardsToDSHand(scn.GetDSCard("onyx1"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("cannon"), scn.GetDSCard("blaster"));
        DSReady(scn, 8);
        scn.DSDeployCard(scn.GetDSCard("onyx1"));
        scn.DSChooseCard(scn.GetDSCard("dantooine"));
        PassUntil(scn, () -> DSOffered(scn, scn.GetDSCard("onyx1"), "Reserve Deck"));
        return scn;
    }

    @Test
    public void ColonelJendonInOnyx1MayDeployWeaponOnlyOnOnyx1FromReserveDeckWhenDeployed() {
        //test1: not a weapon that can't be on Onyx 1; test2: only on Onyx 1
        var scn = JustDeployed();
        scn.DSUseCardAction(scn.GetDSCard("onyx1"), "Reserve Deck");
        PassUntil(scn, () -> DSMayChoose(scn, scn.GetDSCard("cannon")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("blaster"))); //test1
        scn.DSChooseCard(scn.GetDSCard("cannon"));
        for (int i = 0; i < 20 && scn.GetDSCard("cannon").getZone() != Zone.ATTACHED; i++) {
            assertFalse(DSMayChoose(scn, scn.GetDSCard("tie"))); //test2
            if (DSMayChoose(scn, scn.GetDSCard("onyx1"))) scn.DSChooseCard(scn.GetDSCard("onyx1"));
            else Step(scn);
        }
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("onyx1"), scn.GetDSCard("cannon")));
    }

    @Test
    public void ColonelJendonInOnyx1NeedNotDeployWeapon() {
        var scn = JustDeployed();
        scn.DSPass();
        Settle(scn);
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("cannon"));
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("onyx1"), "Reserve Deck"));
    }

    private int BattleDestiniesWith(String... wingmen) {
        var scn = Space();
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("onyx1"), scn.GetLSCard("xwing"));
        for (String wingman : wingmen) scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(wingman));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("dantooine"));
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void ColonelJendonInOnyx1AddsOneBattleDestinyOnlyIfWithOnyx2() {
        // an ability of 4 draws one battle destiny in both battles
        assertEquals(1 + 1, BattleDestiniesWith("onyx2"));
        assertEquals(1, BattleDestiniesWith("tie", "tie2"));
    }

    @Test
    public void ColonelJendonInOnyx1IsImmuneToAttritionLessThanFour() {
        var scn = Space();
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("onyx1"));
        assertEquals(4, ImmunityLessThan(scn, scn.GetDSCard("onyx1")), scn.epsilon);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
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

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        return mayChoose(scn, VirtualTableScenario.DS, card);
    }

    private float ImmunityLessThan(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean DSOffered(VirtualTableScenario scn, PhysicalCardImpl card, String text) {
        return VirtualTableScenario.DS.equals(scn.GetDecidingPlayer()) && scn.DSCardActionAvailable(card, text);
    }

    private void PassUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 80 && !reached.getAsBoolean(); i++) Step(scn);
        assertTrue(reached.getAsBoolean());
    }
}
