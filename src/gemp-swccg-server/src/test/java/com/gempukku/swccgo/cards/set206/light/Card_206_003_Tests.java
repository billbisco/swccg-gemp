package com.gempukku.swccgo.cards.set206.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_206_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cassian", "206_3");
                    put("leia", "1_17"); // Leia Organa (Rebel leader)
                    put("luke", "1_19"); // Luke Skywalker (Rebel, no leader)
                    put("han", "1_11");
                    put("stew", "1_72"); // Beru Stew (not a character)
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("storm2", "1_194");
                    put("rifle", "200_141"); // Blaster Rifle (V)
                    put("rifle2", "200_141"); // Blaster Rifle (V)
                    put("vader", "1_168");
                    put("fett", "105_4");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CaptainCassianAndorStatsAreCorrect() {
        /**
         * Title: Captain Cassian Andor
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 4
         * Ability: 2
         * Forfeit: 5
         * Icons: Rebel, Pilot, Warrior, Virtual Set 6
         * Keywords: Information Broker, Spy, Captain
         * Persona: Cassian
         * Set: Virtual Set 6
         * Lore: Information broker and spy.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("cassian").getBlueprint();

        assertEquals("Captain Cassian Andor", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Information broker and spy.", card.getLore());
        assertTrue(card.hasPersona(Persona.CASSIAN));
        assertEquals(ExpansionSet.SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFORMATION_BROKER);
            add(Keyword.SPY);
            add(Keyword.CAPTAIN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int Cost(String onTable) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(onTable));
        scn.MoveCardsToLSHand(scn.GetLSCard("cassian"));
        LSReady(scn, 6);
        return LSPays(scn, "cassian", scn.GetDSStartingLocation());
    }

    @Test
    public void CaptainCassianAndorDeploysMinusOneIfRebelLeaderOnTable() {
        assertEquals(3, Cost("leia"));
        assertEquals(4, Cost("luke"));
    }

    private void FireAtLuke(VirtualTableScenario scn, String weapon) {
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard(weapon), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 12 && !scn.DecisionAvailable(VirtualTableScenario.LS, "Just drew") && !scn.DecisionAvailable(VirtualTableScenario.LS, "DESTINY_DRAWN"); i++) Step(scn);
        assertTrue(scn.DecisionAvailable(VirtualTableScenario.LS, "Just drew") || scn.DecisionAvailable(VirtualTableScenario.LS, "DESTINY_DRAWN"));
    }

    private VirtualTableScenario WeaponBattle(boolean cassianHere, String... lostPile) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetDSCard("storm2"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(cassianHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("cassian"));
        scn.AttachCardsTo(scn.GetDSCard("storm"), scn.GetDSCard("rifle"));
        scn.AttachCardsTo(scn.GetDSCard("storm2"), scn.GetDSCard("rifle2"));
        for (String name : lostPile) scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard(name));
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        FireAtLuke(scn, "rifle");
        return scn;
    }

    @Test
    public void CaptainCassianAndorPlacesCharacterFromLostPileOutOfPlayToCancelWeaponDestinyHereOncePerGame() {
        //test1: only a character; test2: destiny canceled; test3: once per game
        var scn = WeaponBattle(true, "han", "trooper", "stew");
        scn.LSUseCardAction(scn.GetLSCard("cassian"), "out of play");
        assertTrue(LSMayChoose(scn, "han"));
        assertTrue(LSOnlySees(scn, "stew")); //test1
        scn.LSChooseCard(scn.GetLSCard("han"));
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("han"));
        assertFalse(scn.GetLSCard("luke").isHit()); //test2
        scn.LSPass();
        FireAtLuke(scn, "rifle2");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("cassian"), "out of play")); //test3
    }

    @Test
    public void CaptainCassianAndorMayLetWeaponDestinyStand() {
        var scn = WeaponBattle(true, "han");
        assertTrue(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("cassian"), "out of play"));
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("han"));
    }

    @Test
    public void CaptainCassianAndorDoesNotCancelWeaponDestinyElsewhere() {
        var scn = WeaponBattle(false, "han");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("cassian"), "out of play"));
    }

    @Test
    public void CaptainCassianAndorNeedsCharacterInLostPileToCancelDestiny() {
        var scn = WeaponBattle(true, "stew");
        if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("cassian"), "out of play")) scn.LSUseCardAction(scn.GetLSCard("cassian"), "out of play");
        for (int i = 0; i < 30 && !scn.AwaitingLSWeaponsSegmentActions(); i++) Step(scn);
        assertTrue(scn.GetLSCard("luke").isHit());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("stew"));
    }

    @Test
    public void CaptainCassianAndorCancelsBattleDestinyHere() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("cassian"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("han"));
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("cassian"), "out of play");
        scn.LSUseCardAction(scn.GetLSCard("cassian"), "out of play");
        scn.LSChooseCard(scn.GetLSCard("han"));
        for (int i = 0; i < 30 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertEquals(0, scn.GetDSTotalDestiny());
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("han"));
    }

    @Test
    public void CaptainCassianAndorMayActivateOneForceIfJustLost() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("fett"), scn.GetLSCard("cassian"));
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(6);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("cassian"), "Activate 1 Force");
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("cassian"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("cassian"), "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
    }

    @Test
    public void CaptainCassianAndorImmuneToAttritionLessThanFourAtOpponentsLocation() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("cassian"));
        assertEquals(4, AttritionImmunity(scn, scn.GetLSCard("cassian")), 0.001);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("cassian"));
        assertEquals(0, AttritionImmunity(scn, scn.GetLSCard("cassian")), 0.001);
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
