package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Victory-Class Star Destroyer */
public class Card_2_155_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                    put("tatooine", "12_175"); // Tatooine
                    put("tie", "1_304"); // TIE Fighter
                    put("card", "2_155"); // Victory-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void VictoryClassStarDestroyerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Victory-Class Star Destroyer", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.NAV_COMPUTER);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.VICTORY_CLASS_STAR_DESTROYER);
        }});
    }
    private int PowerInBattleAt(VirtualTableScenario scn, PhysicalCardImpl site, boolean starshipPresent) {
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        if (starshipPresent) scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("storm"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn.GetDSTotalPower();
    }
    @Test
    public void VictoryClassStarDestroyerAddsOneToTotalPowerInBattleAtRelatedPlanetSite() {
        var without = GetScenario();
        without.StartGame();
        int power = PowerInBattleAt(without, without.GetDSStartingLocation(), false);
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(power + 1, PowerInBattleAt(scn, scn.GetDSStartingLocation(), true));
    }
    @Test
    public void VictoryClassStarDestroyerDoesNotAddPowerAtUnrelatedSite() {
        var without = GetScenario();
        without.StartGame();
        int power = PowerInBattleAt(without, without.GetLSStartingLocation(), false);
        var scn = GetScenario();
        scn.StartGame();
        assertEquals(power, PowerInBattleAt(scn, scn.GetLSStartingLocation(), true));
    }

    @Test
    public void VictoryClassStarDestroyerPermanentPilotAndCapacities() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("card"));
        assertEquals(1, scn.GetDSAbilityAtLocation(scn.GetDSCard("tatooine")));
        assertEquals(6, scn.GetPassengerCapacity(scn.GetDSCard("card")));
        scn.MoveCardsToDSHand(scn.GetDSCard("tie"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("tie"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("card")));
    }
}
