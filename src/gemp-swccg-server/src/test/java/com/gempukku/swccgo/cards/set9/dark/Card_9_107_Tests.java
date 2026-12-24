package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** DS-181-3 */
public class Card_9_107_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("spiral", "7_149"); // Spiral
                }},
                new HashMap<>() {{
                    put("dS1813", "9_107");
                    put("saber", "9_164"); // Saber 3
                    put("onyx", "1_299"); // Black 2
                    put("lambda", "1_302"); // Imperial-Class Star Destroyer
                    put("kessel", "1_288"); // Kessel
                    put("tatooine", "1_289"); // Tatooine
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
    public void DS1813StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("dS1813").getBlueprint();
        
        assertEquals("DS-181-3", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SABER_SQUADRON);
        }});
    }

    @Test
    public void DS1813AddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var dS1813 = scn.GetDSCard("dS1813");
        var lambda = scn.GetDSCard("lambda");
        var kessel = scn.GetDSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, lambda);
        int power = scn.GetPower(lambda);
        scn.BoardAsPilot(lambda, dS1813);
        assertEquals(power + 2, scn.GetPower(lambda));
    }

    private int GetBattleDestinies(String ship) {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var dS1813 = scn.GetDSCard("dS1813");
        var kessel = scn.GetDSCard("kessel");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, scn.GetDSCard(ship), xwing);
        scn.BoardAsPilot(scn.GetDSCard(ship), dS1813);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(kessel);
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void DS1813PilotingSaberThreeDrawsOneBattleDestinyIfNotAbleToOtherwise() {
        var scn = GetScenario();
        assertEquals(1, GetBattleDestinies("saber"));
        assertEquals(0, GetBattleDestinies("onyx"));
    }

    /** Dark Side battles an X-wing at Kessel; returns whether Light Side may deploy Spiral there as a 'react'. */
    private boolean OpponentMayReact(boolean sameSystem) {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var spiral = scn.GetLSCard("spiral");
        var dS1813 = scn.GetDSCard("dS1813");
        var onyx = scn.GetDSCard("onyx");
        var lambda = scn.GetDSCard("lambda");
        var kessel = scn.GetDSCard("kessel");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(kessel, lambda, xwing);
        scn.MoveCardsToLocation(tatooine, onyx);
        scn.BoardAsPilot(sameSystem ? lambda : onyx, dS1813);
        scn.MoveCardsToLSHand(spiral);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(kessel);
        boolean offered = false;
        while (!scn.AwaitingDSWeaponsSegmentActions()) {
            offered |= scn.LSDecisionAvailable("Optional responses") && scn.LSCardPlayAvailable(spiral);
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return offered;
    }

    @Test
    public void DS1813OpponentMayNotReactToSameSystem() {
        var scn = GetScenario();
        //test1: DS-181-3 at the battle
        //test2: DS-181-3 at another system
        assertFalse(OpponentMayReact(true)); //test1
        assertTrue(OpponentMayReact(false)); //test2
    }
}
