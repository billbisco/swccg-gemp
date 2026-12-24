package com.gempukku.swccgo.cards.set202.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_202_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wedge", "202_3");
                    put("skate", "10_20"); // Pulsar Skate
                    put("outrider", "10_17"); // Outrider ([Independent] starfighter)
                    put("xwing", "1_146"); // X-wing
                    put("mirax", "10_12"); // Mirax Terrik
                    put("booster", "200_60"); // Booster In Pulsar Skate
                    put("han", "1_11");
                    put("tibrin", "6_87"); // Tibrin
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void WedgeAntillesStatsAreCorrect() {
        /**
         * Title: Wedge Antilles
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 6
         * Icons: Rebel, A New Hope, Pilot, Warrior, Virtual Set 2
         * Keywords: Smuggler
         * Species: Corellian
         * Persona: Wedge
         * Set: Virtual Set 2
         * Lore: Highly decorated Corellian. Piloted Red 2 at the Battle of Yavin. A wealthy orphan, he bought a freighter with his inheritance. First joined the Alliance as weapons smuggler.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("wedge").getBlueprint();

        assertEquals("Wedge Antilles", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals("Highly decorated Corellian. Piloted Red 2 at the Battle of Yavin. A wealthy orphan, he bought a freighter with his inheritance. First joined the Alliance as weapons smuggler.", card.getLore());
        assertEquals(Species.CORELLIAN, card.getSpecies());
        assertTrue(card.hasPersona(Persona.WEDGE));
        assertEquals(ExpansionSet.SET_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.A_NEW_HOPE);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Aboard(String ship) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard(ship));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("wedge"));
        return scn;
    }

    @Test
    public void WedgeAntillesAddsThreeToPowerOfAnythingHePilots() {
        var scn = Aboard("outrider");
        assertEquals(3 + scn.GetLSCard("outrider").getBlueprint().getPower(), scn.GetPower(scn.GetLSCard("outrider")), scn.epsilon);
    }

    @Test
    public void WedgeAntillesMakesIndependentStarfighterManeuverPlusOneOrPlusTwoIfPulsarSkate() {
        assertEquals(1, ManeuverBonus("outrider"));
        assertEquals(2, ManeuverBonus("skate"));
        assertEquals(0, ManeuverBonus("xwing"));
    }

    private int ManeuverBonus(String ship) {
        var scn = Aboard(ship);
        return Math.round(scn.GetManeuver(scn.GetLSCard(ship)) - scn.GetLSCard(ship).getBlueprint().getManeuver());
    }

    private int BattleDestinies(String ship) {
        var scn = Aboard(ship);
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetDSCard("destroyer"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tibrin"));
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void WedgeAntillesPilotingIndependentStarfighterDrawsOneBattleDestinyIfUnableToOtherwise() {
        assertEquals(1, BattleDestinies("outrider"));
        assertEquals(0, BattleDestinies("xwing"));
    }

    private int TotalDestiny(String companion) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("wedge"), scn.GetLSCard(companion), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(3);
        for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) Step(scn);
        return scn.GetLSTotalDestiny();
    }

    @Test
    public void WedgeAntillesWithMiraxAddsOneToTotalBattleDestiny() {
        assertEquals(4, TotalDestiny("mirax"));
        assertEquals(3, TotalDestiny("han"));
    }

    @Test
    public void WedgeAntillesWithBoosterInPulsarSkateAddsOneToTotalBattleDestiny() {
        for (String ship : new String[]{"booster", "xwing"}) {
            var scn = Aboard("outrider");
            scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard(ship), scn.GetDSCard("destroyer"));
            scn.EnsureDSForcePile(3);
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tibrin"));
            scn.SkipToPowerSegment();
            scn.PrepareLSDestiny(3);
            for (int i = 0; i < 60 && !scn.IsReachedDamageSegment(); i++) Step(scn);
            assertEquals(ship.equals("booster") ? 4 : 3, scn.GetLSTotalDestiny());
        }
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }
}
