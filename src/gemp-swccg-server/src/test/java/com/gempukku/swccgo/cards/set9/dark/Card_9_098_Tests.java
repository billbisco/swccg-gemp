package com.gempukku.swccgo.cards.set9.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_098_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("piett", "9_98");
                    put("executor", "4_167");
                    put("victory", "2_155");
                    put("black", "1_299");
                    put("kessel", "1_288");
                    put("bespin", "5_164");
                    put("order", "9_93");
                    put("praji", "1_167");
                    put("trooper", "1_194");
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
    public void AdmiralPiettStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("piett").getBlueprint();

        assertEquals("Admiral Piett", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.XR, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void AdmiralPiettDeploysForTwoLessToExecutorAndAddsThreeToPowerOfStarDestroyer() {
        var scn = GetScenario();
        var piett = scn.GetDSCard("piett");
        var executor = scn.GetDSCard("executor");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, executor);
        scn.MoveCardsToDSHand(piett);
        int power = scn.GetPower(executor);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(piett);
        scn.DSChooseCard(executor);
        scn.DSChoose("Pilot");
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertEquals(power + 3, scn.GetPower(executor));
    }

    @Test
    public void AdmiralPiettAddsTwoToPowerOfAnythingElse() {
        var scn = GetScenario();
        var piett = scn.GetDSCard("piett");
        var black = scn.GetDSCard("black");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, black);
        scn.BoardAsPilot(black, piett);
        assertEquals(1 + 2, scn.GetPower(black));
    }

    @Test
    public void AdmiralPiettMakesYourCapitalStarshipsDeployOneLessToSameSystem() {
        var scn = GetScenario();
        var piett = scn.GetDSCard("piett");
        var black = scn.GetDSCard("black");
        var victory = scn.GetDSCard("victory");
        var bespin = scn.GetDSCard("bespin");

        scn.StartGame();
        scn.MoveLocationToTable(bespin);
        scn.MoveCardsToLocation(bespin, black);
        scn.BoardAsPilot(black, piett);
        scn.MoveCardsToDSHand(victory);
        scn.DSActivateForceCheat(4);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(victory);
        scn.DSChooseCard(bespin);
        scn.PassAllResponses();
        assertEquals(force - 5, scn.GetDSForcePileCount());
    }

    @Test
    public void AdmiralPiettTakesAdmiralsOrderOrCommanderIntoHandOncePerGame() {
        var scn = GetScenario();
        var piett = scn.GetDSCard("piett");
        var order = scn.GetDSCard("order");
        var praji = scn.GetDSCard("praji");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), piett);
        scn.MoveCardsToBottomOfDSReserveDeck(order, praji, trooper);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(piett, "Take card into hand");
        assertTrue(scn.DSHasCardChoicesAvailable(order, praji));
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(praji);
        scn.PassAllResponses();
        assertInHand(praji);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(piett, "Take card into hand"));
    }
}
