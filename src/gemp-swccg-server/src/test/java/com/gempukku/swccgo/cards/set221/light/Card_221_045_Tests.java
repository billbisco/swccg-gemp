package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yularen", "221_45");
                    put("resolute", "221_71"); // Resolute ([Clone Army] capital starship)
                    put("acclamator", "200_59"); // Acclamator-Class Assault Ship ([Clone Army] capital starship)
                    put("corvette", "1_140"); // Corellian Corvette
                    put("tibrin", "6_87");
                    put("anakin", "200_2");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("deployment", "9_92"); // Battle Deployment (starships power -2)
                    put("vader", "1_168");
                    put("tarkin", "1_179"); // Grand Moff Tarkin (with Vader may cancel a destiny)
                    put("destroyer", "1_302");
                    put("tie", "1_304");
                    put("watch", "7_268"); // Watch Your Back! (substitutes maneuver for battle destiny)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AdmiralYularenStatsAreCorrect() {
        /**
         * Title: Admiral Yularen
         * Side: Light
         * Type: Republic
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 3
         * Power: 3
         * Ability: 3
         * Forfeit: 5
         * Icons: Republic, Episode I, Pilot, Warrior, Clone Army, Virtual Set 21
         * Keywords: Leader, Admiral
         * Persona: Yularen
         * Set: Virtual Set 21
         * Lore: Leader.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("yularen").getBlueprint();

        assertEquals("Admiral Yularen", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Leader.", card.getLore());
        assertTrue(card.hasPersona(Persona.YULAREN));
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.CLONE_ARMY);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.ADMIRAL);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario InSpace(String ship) {
        var scn = Start();
        var tibrin = scn.GetLSCard("tibrin");
        scn.MoveLocationToTable(tibrin);
        scn.MoveCardsToLocation(tibrin, scn.GetLSCard(ship));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("yularen"));
        return scn;
    }

    @Test
    public void AdmiralYularenAddsThreeToPowerOfAnythingHePilots() {
        assertEquals(5 + 3, InSpacePower("corvette"));
        assertEquals(6 + 3, InSpacePower("acclamator"));
    }

    private int InSpacePower(String ship) {
        var scn = InSpace(ship);
        return scn.GetPower(scn.GetLSCard(ship));
    }

    private int BattleDestinyDraws(String ship) {
        var scn = InSpace(ship);
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("tie"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tibrin"));
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void AdmiralYularenPilotingCloneArmyCapitalStarshipAddsOneBattleDestiny() {
        assertEquals(2, BattleDestinyDraws("acclamator"));
        assertEquals(1, BattleDestinyDraws("corvette"));
    }

    @Test
    public void AdmiralYularenPilotingCloneArmyCapitalStarshipStopsOpponentFromReducingItsPower() {
        //test1: not reduced; test2: another starship is reduced
        var scn = InSpace("acclamator");
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("deployment"));
        assertEquals(6 + 3, scn.GetPower(scn.GetLSCard("acclamator"))); //test1
        scn = InSpace("corvette");
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("deployment"));
        assertEquals(5 + 3 - 2, scn.GetPower(scn.GetLSCard("corvette"))); //test2
    }

    private boolean TarkinMayCancelBattleDestiny(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(location);
        for (int i = 0; i < 120 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("tarkin"), "Cancel")) return true;
            Step(scn);
        }
        assertTrue(scn.IsReachedDamageSegment());
        return false;
    }

    private boolean TarkinMayCancelAtSite(String companion) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("yularen"), scn.GetLSCard(companion), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        return TarkinMayCancelBattleDestiny(scn, site);
    }

    @Test
    public void AdmiralYularenWithAnakinStopsOpponentFromCancelingBattleDestinyHere() {
        assertTrue(TarkinMayCancelAtSite("luke"));
        assertFalse(TarkinMayCancelAtSite("anakin"));
    }

    private boolean TarkinMayCancelAtSystem(String ship) {
        var scn = InSpace(ship);
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        return TarkinMayCancelBattleDestiny(scn, scn.GetLSCard("tibrin"));
    }

    @Test
    public void AdmiralYularenPilotingResoluteStopsOpponentFromCancelingBattleDestinyHere() {
        assertTrue(TarkinMayCancelAtSystem("acclamator"));
        assertFalse(TarkinMayCancelAtSystem("resolute"));
    }

    private boolean OpponentMaySubstituteBattleDestiny(String ship) {
        var scn = InSpace(ship);
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("destroyer"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("watch"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("tibrin"));
        for (int i = 0; i < 120 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            if (Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("watch"), "")) return true;
            Step(scn);
        }
        assertTrue(scn.IsReachedDamageSegment());
        return false;
    }

    @Test
    public void AdmiralYularenPilotingResoluteStopsOpponentFromSubstitutingBattleDestinyHere() {
        assertTrue(OpponentMaySubstituteBattleDestiny("acclamator"));
        assertFalse(OpponentMaySubstituteBattleDestiny("resolute"));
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
