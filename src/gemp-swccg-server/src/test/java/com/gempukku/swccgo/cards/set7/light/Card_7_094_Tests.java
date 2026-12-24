package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Local Defense */
public class Card_7_094_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("localDefense", "7_94");
                    put("bespin", "5_76"); // Bespin
                    put("car", "5_88"); // Cloud Car
                    put("z95", "109_5"); // Z-95 Bespin Defense Fighter
                    put("dash", "10_6"); // Dash Rendar
                    put("xwing", "1_146"); // X-wing
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                    put("clouds", "5_85"); // Clouds
                }},
                new HashMap<>() {{
                    put("dcar", "5_178"); // Cloud Car
                    put("dcar2", "5_178"); // Cloud Car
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
    public void LocalDefenseStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("localDefense").getBlueprint();
        
        assertEquals("Local Defense", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void LocalDefenseTakesACloudCarOrIndependentStarshipIntoHandFromReserveDeck() {
        var scn = GetScenario();
        //test1: only those two may be chosen
        var localDefense = scn.GetLSCard("localDefense");
        var car = scn.GetLSCard("car");
        var z95 = scn.GetLSCard("z95");
        scn.StartGame();
        scn.MoveCardsToLSHand(localDefense);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(localDefense, "Take card into hand");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoicesAvailable(car, z95)); //test1
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(z95);
        scn.PassAllResponses();
        assertInHand(z95);
        assertInZone(Zone.USED_PILE, localDefense);
    }

    /** Opponent battles Light Side's cards at a cloud sector. */
    private void DarkSideBattlesAtClouds(VirtualTableScenario scn, PhysicalCardImpl... cards) {
        var localDefense = scn.GetLSCard("localDefense");
        var clouds = scn.GetLSCard("clouds");
        var dcar = scn.GetDSCard("dcar");
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(clouds);
        scn.MoveCardsToLSHand(localDefense);
        scn.MoveCardsToLocation(clouds, dcar);
        scn.MoveCardsToLocation(clouds, cards);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(clouds);
    }

    @Test
    public void LocalDefenseAddsOneBattleDestinyIfNoneOfYourAbilityAtTheSectorComesFromRebels() {
        var scn = GetScenario();
        var localDefense = scn.GetLSCard("localDefense");
        var car = scn.GetLSCard("car");
        scn.StartGame();
        DarkSideBattlesAtClouds(scn, car);
        int draws = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(localDefense, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LocalDefenseMayNotAddBattleDestinyWithARebelAtTheSector() {
        var scn = GetScenario();
        var car = scn.GetLSCard("car");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.BoardAsPassenger(car, luke);
        DarkSideBattlesAtClouds(scn, car);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void LocalDefenseMayNotAddBattleDestinyWithARebelStarshipAtTheSector() {
        var scn = GetScenario();
        var car = scn.GetLSCard("car");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        DarkSideBattlesAtClouds(scn, car, xwing);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }
}
