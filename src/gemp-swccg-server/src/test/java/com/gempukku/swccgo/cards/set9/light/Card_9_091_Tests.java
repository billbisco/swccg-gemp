package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_091_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mine", "9_91");
                    put("bwing", "9_66");
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                    put("dantooine", "1_122");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("isd", "1_302");
                    put("dsbomber", "4_173");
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
    public void OrbitalMineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mine").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.AUTOMATED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MINE);
        }});
    }

    @Test
    public void OrbitalMineDeploysAtSameSystemAsYourBomberOnly() {
        var scn = GetScenario();
        //test1: not at a system with only the opponent's bomber or your other starship
        var mine = scn.GetLSCard("mine");
        var bwing = scn.GetLSCard("bwing");
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var dantooine = scn.GetLSCard("dantooine");
        var dsbomber = scn.GetDSCard("dsbomber");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(yavin, bwing);
        scn.MoveCardsToLocation(dantooine, dsbomber, xwing);
        scn.MoveCardsToLSHand(mine);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(mine);
        assertTrue(scn.LSHasCardChoiceAvailable(yavin));
        assertFalse(scn.LSHasCardChoiceAvailable(dantooine)); //test1
        scn.LSChooseCard(yavin);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(yavin, mine));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    /** Dark Side deploys the starship to the system with the mine and Light Side draws this destiny. */
    private void DSDeploysStarshipToMine(VirtualTableScenario scn, PhysicalCardImpl starship, int destiny) {
        var mine = scn.GetLSCard("mine");
        var yavin = scn.GetLSCard("yavin");
        scn.MoveLocationToTable(yavin);
        scn.AttachCardsTo(yavin, mine);
        scn.MoveCardsToDSHand(starship);
        scn.EnsureDSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PrepareLSDestiny(destiny);
        scn.DSDeployCardAndPassResponses(starship, yavin);
        assertInZone(Zone.LOST_PILE, mine);
    }

    @Test
    public void OrbitalMineExplodesWhenOpponentsStarfighterDeploysAndDestinyExceedsDefenseValue() {
        var scn = GetScenario();
        //test1: 4 against maneuver 3
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        DSDeploysStarshipToMine(scn, tie, 4);
        assertInZone(Zone.LOST_PILE, tie); //test1
    }

    @Test
    public void OrbitalMineAddsNothingAgainstStarfighter() {
        var scn = GetScenario();
        //test1: 3 against maneuver 3; the mine is lost all the same
        var yavin = scn.GetLSCard("yavin");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        DSDeploysStarshipToMine(scn, tie, 3);
        assertAtLocation(yavin, tie); //test1
    }

    @Test
    public void OrbitalMineAddsTwoWhenTargetingCapitalStarship() {
        var scn = GetScenario();
        //test1: 5 + 2 against armor 6
        var isd = scn.GetDSCard("isd");

        scn.StartGame();
        DSDeploysStarshipToMine(scn, isd, 5);
        assertInZone(Zone.LOST_PILE, isd); //test1
    }

    @Test
    public void OrbitalMineMissesCapitalStarshipWhenDestinyPlusTwoOnlyEqualsDefenseValue() {
        var scn = GetScenario();
        //test1: 4 + 2 against armor 6
        var yavin = scn.GetLSCard("yavin");
        var isd = scn.GetDSCard("isd");

        scn.StartGame();
        DSDeploysStarshipToMine(scn, isd, 4);
        assertAtLocation(yavin, isd); //test1
    }

    @Test
    public void OrbitalMineExplodesWhenOpponentsStarshipMovesHere() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var yavin = scn.GetLSCard("yavin");
        var dantooine = scn.GetLSCard("dantooine");
        var isd = scn.GetDSCard("isd");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.MoveLocationToTable(dantooine);
        scn.AttachCardsTo(yavin, mine);
        scn.MoveCardsToLocation(dantooine, isd);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareLSDestiny(5);
        scn.DSMoveCard(isd, yavin);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, isd, mine);
    }

    @Test
    public void OrbitalMineIgnoresYourOwnStarship() {
        var scn = GetScenario();
        var mine = scn.GetLSCard("mine");
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");

        scn.StartGame();
        scn.MoveLocationToTable(yavin);
        scn.AttachCardsTo(yavin, mine);
        scn.MoveCardsToLSHand(xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(xwing, yavin);
        assertAtLocation(yavin, xwing);
        assertTrue(scn.IsAttachedTo(yavin, mine));
    }
}
