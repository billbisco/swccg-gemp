package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_9_019o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("keir", "9_19o");
                    put("leader", "103_2");
                    put("red", "9_81");
                    put("xwing", "1_146");
                    put("kessel", "1_126");
                    put("bay", "1_129");
                    put("ywing", "9_69");
                }},
                new HashMap<>() {{
                }},
                60, 60,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void KeirSantagePrintedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("keir").getBlueprint();

        assertEquals("Keir Santage", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROGUE_SQUADRON);
            add(Keyword.RED_SQUADRON);
        }});
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    @Test
    public void KeirSantagePrintedAddsTwoToThePowerOfAnythingHePilots() {
        var scn = GetScenario();
        var keir = scn.GetLSCard("keir");
        var red = scn.GetLSCard("red");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, red);
        scn.BoardAsPilot(red, keir);
        assertEquals(5, scn.GetPower(red)); //printed power 3
    }

    @Test
    public void KeirSantagePrintedMakesOneUniqueXWingDeployTwoCheaperWhereHeIsEachDeployPhase() {
        var scn = GetScenario();
        var keir = scn.GetLSCard("keir");
        var leader = scn.GetLSCard("leader");
        var red = scn.GetLSCard("red");
        var xwing = scn.GetLSCard("xwing");
        var bay = scn.GetLSCard("bay");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, xwing);
        scn.BoardAsPilot(xwing, keir);
        scn.MoveCardsToLSHand(leader, red);
        scn.LSActivateForceCheat(15);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(leader, bay);
        assertEquals(force - 4, scn.GetLSForcePileCount()); //deploy cost 6
        scn.DSPass();
        force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(red, bay);
        assertEquals(force - 3, scn.GetLSForcePileCount()); //deploy cost 3, already used this phase
    }

    @Test
    public void KeirSantagePrintedDoesNotHelpAYWingOrANonUniqueXWing() {
        var scn = GetScenario();
        var keir = scn.GetLSCard("keir");
        var red = scn.GetLSCard("red");
        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var bay = scn.GetLSCard("bay");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, red);
        scn.BoardAsPilot(red, keir);
        scn.MoveCardsToLSHand(xwing, ywing);
        scn.LSActivateForceCheat(15);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(ywing, bay);
        assertEquals(force - 2, scn.GetLSForcePileCount());
        scn.DSPass();
        force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(xwing, bay);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void KeirSantagePrintedHelpsAtASystem() {
        var scn = GetScenario();
        var keir = scn.GetLSCard("keir");
        var leader = scn.GetLSCard("leader");
        var red = scn.GetLSCard("red");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, red);
        scn.BoardAsPilot(red, keir);
        scn.MoveCardsToLSHand(leader);
        scn.LSActivateForceCheat(15);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(leader, kessel);
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void KeirSantagePrintedDoesNotHelpAnXWingDeployingElsewhere() {
        var scn = GetScenario();
        var keir = scn.GetLSCard("keir");
        var leader = scn.GetLSCard("leader");
        var bay = scn.GetLSCard("bay");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(bay, keir);
        scn.MoveCardsToLSHand(leader);
        scn.LSActivateForceCheat(15);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(leader, kessel);
        assertEquals(force - 6, scn.GetLSForcePileCount());
    }
}
