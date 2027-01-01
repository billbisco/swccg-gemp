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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_9_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ackbar", "9_6");
                    put("homeone", "9_74");
                    put("corvette", "1_140");
                    put("kessel", "1_126");
                    put("dantooine", "1_122");
                    put("thaneespi", "11_5");
                    put("order", "9_1");
                    put("falcon", "1_143");
                    put("verrack", "9_7");
                }},
                new HashMap<>() {{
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
    public void AdmiralAckbarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ackbar").getBlueprint();

        assertEquals("Admiral Ackbar", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Rarity.XR, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.REBEL);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void AdmiralAckbarDeploysForTwoLessToHomeOneAndAddsThreeToItsPower() {
        var scn = GetScenario();
        var ackbar = scn.GetLSCard("ackbar");
        var homeone = scn.GetLSCard("homeone");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, homeone);
        scn.MoveCardsToLSHand(ackbar);
        int power = scn.GetPower(homeone);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(ackbar);
        scn.LSChooseCard(homeone);
        scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(homeone, ackbar));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertEquals(power + 3, scn.GetPower(homeone));
    }

    @Test
    public void AdmiralAckbarAddsNoPowerToStarfighterHePilots() {
        var scn = GetScenario();
        var ackbar = scn.GetLSCard("ackbar");
        var falcon = scn.GetLSCard("falcon");
        var kessel = scn.GetLSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, falcon);
        scn.BoardAsPilot(falcon, ackbar);
        assertEquals(3, scn.GetPower(falcon));
    }

    @Test
    public void AdmiralAckbarMakesYourCapitalStarshipsDeployOneLessToSameSystem() {
        var scn = GetScenario();
        var ackbar = scn.GetLSCard("ackbar");
        var falcon = scn.GetLSCard("falcon");
        var corvette = scn.GetLSCard("corvette");
        var kessel = scn.GetLSCard("kessel");
        var dantooine = scn.GetLSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(kessel, falcon);
        scn.BoardAsPilot(falcon, ackbar);
        scn.MoveCardsToLSHand(corvette);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(corvette);
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void AdmiralAckbarTakesMonCalamariCharacterOrAdmiralsOrderIntoHandOncePerGame() {
        var scn = GetScenario();
        var ackbar = scn.GetLSCard("ackbar");
        var verrack = scn.GetLSCard("verrack");
        var order = scn.GetLSCard("order");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ackbar);
        scn.MoveCardsToBottomOfLSReserveDeck(verrack, order);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(ackbar, "Take card into hand");
        assertTrue(scn.LSHasCardChoicesAvailable(verrack, order));
        scn.LSChooseCard(order);
        scn.PassAllResponses();
        assertInHand(order);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(ackbar, "Take card into hand"));
    }
}
