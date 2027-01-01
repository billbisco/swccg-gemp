package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_12_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("phylo", "12_20");
                    put("luke", "1_19");
                    put("lsBay", "1_129");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("dsBay", "1_291");
                    put("tatooine", "1_289");
                    put("vader", "1_168");
                }},
                20,
                20,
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
    public void PhyloGandishStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("phylo").getBlueprint();

        assertEquals("Phylo Gandish", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CORUSCANT);
            add(Icon.PILOT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void PhyloGandishDeploysForFreeOnlyAtDockingBay() {
        var scn = GetScenario();
        var phylo = scn.GetLSCard("phylo");
        var dsBay = scn.GetDSCard("dsBay");

        scn.StartGame();
        scn.MoveLocationToTable(dsBay);
        scn.MoveCardsToLSHand(phylo);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(phylo);
        scn.LSChooseCard(dsBay);
        scn.PassAllResponses();
        assertAtLocation(dsBay, phylo);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void PhyloGandishDeploysForFourElsewhere() {
        var scn = GetScenario();
        var phylo = scn.GetLSCard("phylo");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(phylo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(phylo);
        scn.LSChooseCard(lsSite);
        scn.PassAllResponses();
        assertAtLocation(lsSite, phylo);
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void PhyloGandishAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var phylo = scn.GetLSCard("phylo");
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, xwing);
        assertEquals(3, scn.GetPower(xwing));
        scn.BoardAsPilot(xwing, phylo);
        assertEquals(5, scn.GetPower(xwing));
    }

    @Test
    public void PhyloGandishAddsTwoToForceDrainAtOpponentsDockingBay() {
        var scn = GetScenario();
        var phylo = scn.GetLSCard("phylo");
        var dsBay = scn.GetDSCard("dsBay");

        scn.StartGame();
        scn.MoveLocationToTable(dsBay);
        scn.MoveCardsToLocation(dsBay, phylo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsBay);
        scn.PassForceDrainStartResponses();
        assertEquals(3, scn.GetForceDrainTotal());
    }

    @Test
    public void PhyloGandishDoesNotAddToForceDrainAtOwnDockingBay() {
        var scn = GetScenario();
        var phylo = scn.GetLSCard("phylo");
        var luke = scn.GetLSCard("luke");
        var lsBay = scn.GetLSCard("lsBay");

        scn.StartGame();
        scn.MoveLocationToTable(lsBay);
        scn.MoveCardsToLocation(lsBay, phylo, luke);
        assertEquals(4, scn.GetDefense(luke));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(lsBay);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void PhyloGandishGivesOtherCharactersDefenseAndImmunityAtOpponentsDockingBay() {
        var scn = GetScenario();
        var phylo = scn.GetLSCard("phylo");
        var luke = scn.GetLSCard("luke");
        var dsBay = scn.GetDSCard("dsBay");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        //test1: other characters; test2: not Phylo herself; test3: not the opponent's characters
        scn.MoveLocationToTable(dsBay);
        scn.MoveCardsToLocation(dsBay, phylo, luke, vader);
        assertEquals(5, scn.GetDefense(luke)); //test1
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon); //test1
        assertEquals(4, scn.GetDefense(phylo)); //test2
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), phylo), scn.epsilon); //test2
        assertEquals(6, scn.GetDefense(vader)); //test3
    }
}
