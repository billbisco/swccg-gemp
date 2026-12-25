package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_108_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cave", "4_85");
                    put("swamp", "4_87");
                    put("jungle", "4_86");
                    put("training", "4_88");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "4_108");
                    put("trooper", "1_194");
                }},
                15, 15,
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
    public void BogWingDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertTrue(card.hasForfeitAttribute());
        assertEquals(0, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CREATURE);
            add(Icon.DAGOBAH);
            add(Icon.SELECTIVE_CREATURE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PARASITE);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.AVIAN);
        }});
    }

    /** Four neighbouring Dagobah sites, left to right. */
    private void DagobahSites(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cave"));
        scn.MoveLocationToTable(scn.GetLSCard("jungle"));
        scn.MoveLocationToTable(scn.GetLSCard("swamp"));
        scn.MoveLocationToTable(scn.GetLSCard("training"));
    }

    @Test
    public void BogWingDarkDeploysOnlyToDagobahSitesForTwoForce() {
        var scn = GetScenario();
        //test1: not to a Tatooine site
        var bogwing = scn.GetDSCard("card");
        var jungle = scn.GetLSCard("jungle");
        DagobahSites(scn);
        scn.MoveCardsToDSHand(bogwing);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        int before = scn.GetDSForcePileCount();
        scn.DSDeployCard(bogwing);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation())); //test1
        scn.DSChooseCard(jungle);
        scn.PassAllResponses();
        assertAtLocation(jungle, bogwing);
        assertEquals(2, before - scn.GetDSForcePileCount());
    }

    @Test
    public void BogWingDarkHasFerocityOfDestinyMinusOneAndRelocatesHostWhereOpponentOfVictimChooses() {
        var scn = GetScenario();
        //test1: Luke attacked in the Bog Clearing; its opponent may choose a site up to two away
        //test2: not three away
        //test3: Bog-wing is detached afterwards
        var bogwing = scn.GetDSCard("card");
        var victim = scn.GetLSCard("luke");
        var cave = scn.GetLSCard("cave");
        var jungle = scn.GetLSCard("jungle");
        var swamp = scn.GetLSCard("swamp");
        var training = scn.GetLSCard("training");
        DagobahSites(scn);
        assertTrue(scn.IsAdjacentTo(cave, jungle));
        assertTrue(scn.IsAdjacentTo(jungle, swamp));
        assertTrue(scn.IsAdjacentTo(swamp, training));
        scn.MoveCardsToLocation(cave, bogwing, victim);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(bogwing, "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(jungle, swamp)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(training)); //test2
        scn.DSChooseCard(swamp);
        scn.PassAllResponses();
        assertAtLocation(swamp, victim, bogwing); //test1
        assertFalse(scn.IsAttachedTo(victim, bogwing)); //test3
    }
}
