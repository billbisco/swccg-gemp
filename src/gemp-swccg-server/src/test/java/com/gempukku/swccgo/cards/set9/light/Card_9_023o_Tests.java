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

public class Card_9_023o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("telsij", "9_23o");
                    put("gold", "103_1");
                    put("gray", "9_69");
                    put("ywing", "1_147");
                    put("kessel", "1_126");
                    put("bay", "1_129");
                    put("xwing", "9_81");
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
    public void LieutenantTelsijPrintedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("telsij").getBlueprint();

        assertEquals("Lieutenant Telsij", card.getTitle());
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
            add(Keyword.GRAY_SQUADRON);
        }});
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
    }

    @Test
    public void LieutenantTelsijPrintedAddsTwoToThePowerOfAnythingHePilots() {
        var scn = GetScenario();
        var telsij = scn.GetLSCard("telsij");
        var gray = scn.GetLSCard("gray");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, gray);
        scn.BoardAsPilot(gray, telsij);
        assertEquals(4, scn.GetPower(gray)); //printed power 2
    }

    @Test
    public void LieutenantTelsijPrintedMakesOneUniqueYWingDeployTwoCheaperWhereHeIsEachDeployPhase() {
        var scn = GetScenario();
        var telsij = scn.GetLSCard("telsij");
        var gold = scn.GetLSCard("gold");
        var gray = scn.GetLSCard("gray");
        var ywing = scn.GetLSCard("ywing");
        var bay = scn.GetLSCard("bay");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, ywing);
        scn.BoardAsPilot(ywing, telsij);
        scn.MoveCardsToLSHand(gold, gray);
        scn.LSActivateForceCheat(15);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(gold, bay);
        assertEquals(force - 3, scn.GetLSForcePileCount()); //deploy cost 5
        scn.DSPass();
        force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(gray, bay);
        assertEquals(force - 2, scn.GetLSForcePileCount()); //deploy cost 2, already used this phase
    }

    @Test
    public void LieutenantTelsijPrintedDoesNotHelpAnXWingOrANonUniqueYWing() {
        var scn = GetScenario();
        var telsij = scn.GetLSCard("telsij");
        var gray = scn.GetLSCard("gray");
        var ywing = scn.GetLSCard("ywing");
        var xwing = scn.GetLSCard("xwing");
        var bay = scn.GetLSCard("bay");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, gray);
        scn.BoardAsPilot(gray, telsij);
        scn.MoveCardsToLSHand(ywing, xwing);
        scn.LSActivateForceCheat(15);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(xwing, bay);
        assertEquals(force - 3, scn.GetLSForcePileCount());
        scn.DSPass();
        force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(ywing, bay);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void LieutenantTelsijPrintedHelpsAtASystem() {
        var scn = GetScenario();
        var telsij = scn.GetLSCard("telsij");
        var gold = scn.GetLSCard("gold");
        var gray = scn.GetLSCard("gray");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, gray);
        scn.BoardAsPilot(gray, telsij);
        scn.MoveCardsToLSHand(gold);
        scn.LSActivateForceCheat(15);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(gold, kessel);
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void LieutenantTelsijPrintedDoesNotHelpAYWingDeployingElsewhere() {
        var scn = GetScenario();
        var telsij = scn.GetLSCard("telsij");
        var gold = scn.GetLSCard("gold");
        var bay = scn.GetLSCard("bay");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(bay, telsij);
        scn.MoveCardsToLSHand(gold);
        scn.LSActivateForceCheat(15);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(gold, kessel);
        assertEquals(force - 5, scn.GetLSForcePileCount());
    }
}
