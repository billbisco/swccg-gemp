package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_213_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("qira", "213_39");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("run", "1_52"); // Kessel Run
                    put("throne", "1_138"); // Yavin 4: Massassi Throne Room (no battleground)
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("fett", "105_4");
                    put("vos", "213_4"); // Dryden Vos
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void QiraStatsAreCorrect() {
        /**
         * Title: Qi'ra
         * Side: Light
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 3
         * Power: 3
         * Ability: 4
         * Forfeit: 3
         * Icons: Alien, Pilot, Warrior, Virtual Set 13
         * Keywords: Female, Thief, Smuggler
         * Species: Corellian
         * Persona: Qira
         * Set: Virtual Set 13
         * Lore: Female thief. Corellian smuggler.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("qira").getBlueprint();

        assertEquals("Qi'ra", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Female thief. Corellian smuggler.", card.getLore());
        assertEquals(Species.CORELLIAN, card.getSpecies());
        assertTrue(card.hasPersona(Persona.QIRA));
        assertEquals(ExpansionSet.SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.THIEF);
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void QiraHasTerasKasiFive() {
        var scn = GetScenario();
        assertTrue(scn.GetLSCard("qira").getBlueprint().hasSpecialDefenseValueAttribute());
        assertEquals(5, scn.GetLSCard("qira").getBlueprint().getSpecialDefenseValue(), scn.epsilon);
    }

    private VirtualTableScenario LosingBattle(String light, String dark) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("qira"));
        if (light != null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(light));
        if (dark != null) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(dark));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        for (int i = 0; i < 40 && scn.IsActiveBattle() && !scn.AwaitingLSBattleDamagePayment() && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("qira"), "Forfeit"); i++) Step(scn);
        return scn;
    }

    @Test
    public void QiraMayBeForfeitedAtSameLocationAsHanOrVosToSatisfyAllBattleDamage() {
        for (var battle : List.of(LosingBattle("han", "fett"), LosingBattle(null, "vos"))) {
            assertTrue(battle.GetUnpaidLSBattleDamage() > 3);
            battle.LSUseCardAction(battle.GetLSCard("qira"), "Forfeit");
            battle.PassAllResponses();
            assertInZone(Zone.LOST_PILE, battle.GetLSCard("qira"));
            assertTrue(!battle.IsActiveBattle() || battle.GetUnpaidLSBattleDamage() == 0);
        }
    }

    @Test
    public void QiraNeedsHanOrVosToSatisfyAllBattleDamage() {
        var scn = LosingBattle("luke", "fett");
        assertTrue(scn.GetUnpaidLSBattleDamage() > 0);
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("qira"), "Forfeit"));
    }

    private int LostToBattle(boolean completed, String site, boolean lightInitiates) {
        var scn = Start();
        var location = site.equals("other") ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("qira"));
        scn.MoveCardsToLocation(location, scn.GetLSCard("luke"), scn.GetDSCard("storm"));
        if (completed) scn.game().getModifiersQuerying().completedUtinniEffect(VirtualTableScenario.LS, scn.GetLSCard("run"));
        if (lightInitiates) scn.SkipToLSTurn(Phase.CONTROL);
        else scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        if (lightInitiates) scn.LSInitiateBattle(location);
        else scn.DSInitiateBattle(location);
        int lost = 0;
        for (int i = 0; i < 10 && !scn.AwaitingLSWeaponsSegmentActions() && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (scn.AwaitingDSForceLossPayment()) lost++;
            Step(scn);
        }
        return lost;
    }

    @Test
    public void QiraMakesOpponentLoseOneForceIfYouInitiateBattleHereAfterKesselRun() {
        //test1: a battle you initiate here; test2: no Kessel Run completed; test3: at another site; test4: the opponent initiates
        assertEquals(1, LostToBattle(true, "here", true)); //test1
        assertEquals(0, LostToBattle(false, "here", true)); //test2
        assertEquals(0, LostToBattle(true, "other", true)); //test3
        assertEquals(0, LostToBattle(true, "here", false)); //test4
    }

    private int LostToDrain(boolean completed, String site) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("throne"));
        var location = site.equals("throne") ? scn.GetLSCard("throne") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(location, scn.GetLSCard("qira"));
        if (completed) scn.game().getModifiersQuerying().completedUtinniEffect(VirtualTableScenario.LS, scn.GetLSCard("run"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int before = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(location);
        for (int i = 0; i < 20 && !scn.AwaitingDSControlPhaseActions(); i++) Step(scn);
        return scn.GetDSLostPileCount() - before;
    }

    @Test
    public void QiraMakesOpponentLoseOneForceIfYouInitiateForceDrainAtBattlegroundHereAfterKesselRun() {
        assertEquals(LostToDrain(false, "here") + 1, LostToDrain(true, "here"));
        assertEquals(LostToDrain(false, "throne"), LostToDrain(true, "throne"));
    }

    @Test
    public void QiraImmuneToAttritionLessThanThree() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("qira"));
        assertEquals(3, AttritionImmunity(scn, scn.GetLSCard("qira")), 0.001);
    }

    private float AttritionImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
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
