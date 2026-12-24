package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_109_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("jungle", "1_137");
                    put("ruins", "2_68");
                    put("throne", "1_138");
                    put("headquarters", "7_134");
                    put("r2", "2_14");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("snake", "4_109");
                    put("water", "2_119");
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
    public void DragonsnakeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("snake").getBlueprint();

        assertEquals("Dragonsnake", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        assertEquals(3, card.getSpecialDefenseValue(), scn.epsilon);
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.SWAMP); }});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.CREATURE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Yavin 4: Jungle with the given sites next to it, the Dragonsnake and R2-D2 there. */
    private VirtualTableScenario SnakeInJungle(String... neighbors) {
        var scn = GetScenario();
        var jungle = scn.GetLSCard("jungle");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard(neighbors[0]));
        scn.MoveLocationToTable(jungle);
        if (neighbors.length > 1)
        scn.MoveLocationToTable(scn.GetLSCard(neighbors[1]));
        for (String neighbor : neighbors)
        assertTrue(scn.IsAdjacentTo(jungle, scn.GetLSCard(neighbor)));
        scn.MoveCardsToLocation(jungle, scn.GetDSCard("snake"), scn.GetLSCard("r2"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("snake"), "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DragonsnakeRelocatesDefeatedDroidToAdjacentExteriorSiteNotInteriorSite() {
        var scn = SnakeInJungle("ruins", "throne");
        assertAtLocation(scn.GetLSCard("ruins"), scn.GetLSCard("r2"));
    }

    @Test
    public void DragonsnakeOpponentOfVictimChoosesWhichAdjacentExteriorSite() {
        var scn = SnakeInJungle("ruins", "headquarters");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("ruins"), scn.GetLSCard("headquarters")));
        scn.DSChooseCard(scn.GetLSCard("headquarters"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("headquarters"), scn.GetLSCard("r2"));
    }

    @Test
    public void DragonsnakeEatsDefeatedDroidIfNoAdjacentExteriorSite() {
        var scn = SnakeInJungle("throne");
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("r2")));
    }

    @Test
    public void DragonsnakeDeploysAtJungleOrSwampOrDarkWatersOnly() {
        var scn = GetScenario();
        var snake = scn.GetDSCard("snake");
        var jungle = scn.GetLSCard("jungle");
        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(scn.GetLSCard("ruins"));
        scn.MoveCardsToDSHand(snake);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(snake);
        assertEquals(1, scn.DSGetCardChoiceCount());
        scn.DSChooseCard(jungle);
        scn.PassAllResponses();
        assertAtLocation(jungle, snake);
    }

    @Test
    public void DragonsnakeMayAttackDroidsAndOtherCharacters() {
        //test1: droid; test2: Rebel
        for (String prey : new String[]{"r2", "rebel"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("jungle"));
            scn.MoveCardsToLocation(scn.GetLSCard("jungle"), scn.GetDSCard("snake"), scn.GetLSCard(prey));
            scn.SkipToPhase(Phase.BATTLE);
            assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("snake"), "Initiate attack")); //test1 test2
        }
    }
}
