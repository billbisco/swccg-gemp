package com.gempukku.swccgo.cards.set217.dark;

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
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("karrde", "10_24"); // Talon Karrde (information broker)
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("grummgar", "217_11");
                    put("daroe", "202_9"); // Daroe (information broker)
                    put("sleen", "4_111"); // Sleen
                    put("bay", "12_166"); // Coruscant: Docking Bay
                    put("blaster", "1_317"); // Imperial Blaster
                    put("rifle", "12_189"); // Naboo Blaster Rifle
                    put("stun", "112_19"); // Stun Blaster ("lost" in game text)
                    put("saber", "1_314"); // Dark Jedi Lightsaber
                    put("stormtrooper", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GrummgarStatsAreCorrect() {
        /**
         * Title: Grummgar
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 6
         * Ability: 2
         * Forfeit: 5
         * Icons: Alien, Warrior, Episode Vii, Virtual Set 17
         * Keywords: Mercenary
         * Set: Virtual Set 17
         * Lore: Dowutin mercenary.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("grummgar").getBlueprint();

        assertEquals("Grummgar", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(Species.DOWUTIN, card.getSpecies());
        assertEquals("Dowutin mercenary.", card.getLore());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MERCENARY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int DestinyToPowerWith(String broker) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("grummgar"), scn.GetLSCard("trooper"));
        if ("daroe".equals(broker)) scn.MoveCardsToLocation(site, scn.GetDSCard("daroe"));
        if ("karrde".equals(broker)) scn.MoveCardsToLocation(site, scn.GetLSCard("karrde"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        var querying = scn.game().getModifiersQuerying();
        assertEquals(0, querying.getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), VirtualTableScenario.LS, false, false));
        return querying.getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), VirtualTableScenario.DS, false, false);
    }

    @Test
    public void GrummgarAddsOneDestinyToTotalPowerOnlyInBattleWithInformationBroker() {
        //test1: your information broker; test2: the opponent's; test3: none
        assertEquals(1, DestinyToPowerWith("daroe")); //test1
        assertEquals(1, DestinyToPowerWith("karrde")); //test2
        assertEquals(0, DestinyToPowerWith(null)); //test3
    }

    private int DestinyInAttackBy(String attacker) {
        var scn = Start();
        var site = scn.GetDSCard("bay");
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetDSCard(attacker), scn.GetDSCard("sleen"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate attack");
        PassUntil(scn, () -> scn.gameState().isDuringAttack());
        return scn.game().getModifiersQuerying().getNumAttackDestinyDraws(scn.gameState(), VirtualTableScenario.DS, false, false);
    }

    @Test
    public void GrummgarAddsOneDestinyDuringAttack() {
        assertEquals(1, DestinyInAttackBy("grummgar"));
        assertEquals(0, DestinyInAttackBy("stormtrooper"));
    }

    private VirtualTableScenario Search() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToLocation(scn.GetDSCard("bay"), scn.GetDSCard("grummgar"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("sleen"), scn.GetDSCard("blaster"), scn.GetDSCard("rifle"), scn.GetDSCard("stun"), scn.GetDSCard("saber"), scn.GetDSCard("daroe"));
        DSReady(scn, 8);
        scn.DSUseCardAction(scn.GetDSCard("grummgar"), "Reserve Deck");
        PassUntil(scn, () -> DSMayChoose(scn, scn.GetDSCard("sleen")));
        return scn;
    }

    @Test
    public void GrummgarFindsOnlyCreatureOrBlasterOrRifleWithoutLostInGameText() {
        //test1: a blaster or rifle; test2: "lost" in game text; test3: other cards
        var scn = Search();
        assertTrue(DSMayChoose(scn, scn.GetDSCard("blaster"))); //test1
        assertTrue(DSMayChoose(scn, scn.GetDSCard("rifle")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("stun"))); //test2
        assertFalse(DSMayChoose(scn, scn.GetDSCard("saber"))); //test3
        assertFalse(DSMayChoose(scn, scn.GetDSCard("daroe")));
    }

    @Test
    public void GrummgarDeploysCreatureHereFromReserveDeckOncePerGame() {
        //test1: only here; test2: once per game
        var scn = Search();
        scn.DSChooseCard(scn.GetDSCard("sleen"));
        for (int i = 0; i < 20 && scn.GetDSCard("sleen").getZone() != Zone.AT_LOCATION; i++) {
            assertFalse(DSMayChoose(scn, scn.GetDSStartingLocation()));
            if (DSMayChoose(scn, scn.GetDSCard("bay"))) scn.DSChooseCard(scn.GetDSCard("bay"));
            else Step(scn);
        }
        assertAtLocation(scn.GetDSCard("bay"), scn.GetDSCard("sleen")); //test1
        Settle(scn);
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("grummgar"), "Reserve Deck")); //test2
    }

    @Test
    public void GrummgarDeploysBlasterOnlyOnCharacterHere() {
        var scn = Search();
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        for (int i = 0; i < 20 && scn.GetDSCard("blaster").getZone() != Zone.ATTACHED; i++) {
            assertFalse(DSMayChoose(scn, scn.GetDSCard("stormtrooper")));
            if (DSMayChoose(scn, scn.GetDSCard("grummgar"))) scn.DSChooseCard(scn.GetDSCard("grummgar"));
            else Step(scn);
        }
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("grummgar"), scn.GetDSCard("blaster")));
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

    private void PassUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 80 && !reached.getAsBoolean(); i++) Step(scn);
        assertTrue(reached.getAsBoolean());
    }
}
