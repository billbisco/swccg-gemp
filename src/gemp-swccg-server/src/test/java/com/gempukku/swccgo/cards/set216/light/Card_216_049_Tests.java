package com.gempukku.swccgo.cards.set216.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_216_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("yarua", "216_49");
                    put("chewie", "10_3"); // Chewbacca, Protector (Wookiee, power 6)
                    put("wookiee", "1116_18"); // Wookiee (power 4)
                    put("luke", "1_19");
                    put("haven", "1116_17"); // Kashyyyk: Wookiee Haven
                    put("dunes", "1_130");
                    put("filler", "1_90");
                }},
                new HashMap<>() {{
                    put("snoova", "10_48"); // Snoova (Wookiee)
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void YaruaStatsAreCorrect() {
        /**
         * Title: Yarua
         * Side: Light
         * Type: Republic
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 4
         * Power: 5
         * Ability: 2
         * Forfeit: 4
         * Icons: Republic, Warrior, Episode I, Coruscant, Virtual Set 16
         * Keywords: Senator
         * Species: Wookiee
         * Set: Virtual Set 16
         * Lore: Kashyyyk's senior Wookiee senator. Believes that a thorough taxation plan will assist funding of other worthwhile Republic programs. Despises the corruption around him.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("yarua").getBlueprint();

        assertEquals("Yarua", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Kashyyyk's senior Wookiee senator. Believes that a thorough taxation plan will assist funding of other worthwhile Republic programs. Despises the corruption around him.", card.getLore());
        assertEquals(Species.WOOKIEE, card.getSpecies());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
            add(Icon.VIRTUAL_SET_16);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SENATOR);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void YaruaMakesYourWookieesPowerPlusOneForRemainderOfTurnIfDrawnForDestiny() {
        //test1: your Wookiees; test2: no other character, no opponent's Wookiee; test3: until end of turn
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("chewie"), scn.GetLSCard("luke"), scn.GetDSCard("storm"), scn.GetDSCard("snoova"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wookiee"));
        int snoova = scn.GetPower(scn.GetDSCard("snoova"));
        int luke = scn.GetPower(scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("yarua"));
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertEquals(7, scn.GetPower(scn.GetLSCard("chewie"))); //test1
        assertEquals(5, scn.GetPower(scn.GetLSCard("wookiee")));
        assertEquals(luke, scn.GetPower(scn.GetLSCard("luke"))); //test2
        assertEquals(snoova, scn.GetPower(scn.GetDSCard("snoova")));
        for (int i = 0; i < 80 && scn.GetCurrentPlayer().equals(VirtualTableScenario.LS); i++) Step(scn);
        assertEquals(4, scn.GetPower(scn.GetLSCard("wookiee"))); //test3
    }

    @Test
    public void YaruaHasTaxationAgenda() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("yarua"));
        assertTrue(Filters.taxation_agenda.accepts(scn.game(), scn.GetLSCard("yarua")));
    }

    private int Drain(String site, String... others) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard(site));
        for (String name : others) scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard(name));
        scn.MoveCardsToLocation(others.length > 0 && others[0].equals("yarua") ? scn.GetLSCard(site) : scn.GetLSStartingLocation(), scn.GetLSCard("yarua"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return LSDrain(scn, scn.GetLSCard(site));
    }

    @Test
    public void YaruaAddsOneToForceDrainsAtKashyyykSitesWithTwoWookieesAndPowerMoreThanTen() {
        //test1: two Wookiees with total power 11 (Yarua may be one of them) ; test2: total power 9; test3: not at another planet; test4: one Wookiee only; test5: Yarua may be elsewhere
        int base = Drain("haven", "wookiee");
        assertEquals(base + 1, Drain("haven", "yarua", "chewie")); //test1
        assertEquals(base, Drain("haven", "yarua", "wookiee")); //test2
        assertEquals(Drain("dunes", "luke"), Drain("dunes", "yarua", "chewie")); //test3
        assertEquals(base, Drain("haven", "chewie", "luke")); //test4
        assertEquals(base + 1, Drain("haven", "chewie", "wookiee", "luke")); //test5
    }

    private int LSDrain(VirtualTableScenario scn, PhysicalCardImpl location) {
        scn.LSForceDrainAt(location);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        int amount = scn.GetForceDrainTotal();
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        return amount;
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
