package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

public class Card_601_229_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "601_229");
                    put("otherLuke", "1_19");
                    put("red5", "2_71");
                    put("spin", "7_85");
                    put("lost", "1_28");
                    put("deathStar", "7_117");
                    put("trench", "2_62");
                    put("run", "2_42");
                    put("torpedoes", "1_158");
                    put("speeder", "3_67");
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
    public void LukeSkywalkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luke").getBlueprint();

        assertEquals("Luke Skywalker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertTrue(card.isLegacy());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetPilotingInControlPhase() {
        var scn = GetScenario();
        var speeder = scn.GetLSCard("speeder");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), speeder);
        scn.BoardAsPilot(speeder, scn.GetLSCard("luke"));
        assertEquals(6, scn.GetPower(speeder));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost"));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("spin"));
        return scn;
    }

    @Test
    public void LukeSkywalkerMayTakeDarklighterSpinIntoHandWhilePilotingAtABattleground() {
        var scn = GetPilotingInControlPhase();
        var luke = scn.GetLSCard("luke");
        scn.LSUseCardAction(luke, "Take Darklighter Spin");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("spin"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("spin"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(luke));
    }

    @Test
    public void LukeSkywalkerMayRetrieveOneForceInstead() {
        var scn = GetPilotingInControlPhase();
        var luke = scn.GetLSCard("luke");
        scn.LSUseCardAction(luke, "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(luke));
    }

    @Test
    public void LukeSkywalkerNeedsToBePiloting() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(luke));
    }

    /** Two destiny totaling 9 and pilot's ability of 4; the Attack Run needs more than 15. */
    private boolean BlowsAwayDeathStar(String pilot) {
        var scn = GetScenario();
        var deathStar = scn.GetLSCard("deathStar");
        var red5 = scn.GetLSCard("red5");
        scn.StartGame();
        scn.MoveLocationToTable(deathStar);
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.AttachCardsTo(scn.GetLSCard("trench"), scn.GetLSCard("run"));
        scn.MoveCardsToLocation(deathStar, red5);
        scn.BoardAsPilot(red5, scn.GetLSCard(pilot));
        scn.AttachCardsTo(red5, scn.GetLSCard("torpedoes"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard("run"));
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose provide cover action");
        scn.PassResponses("Choose provide cover action");
        scn.PassAllResponses();
        return scn.AwaitingDSForceLossPayment();
    }

    @Test
    public void LukeSkywalkerAddsThreeToAttackRunTotalWhilePilotingLeadStarfighter() {
        assertTrue(BlowsAwayDeathStar("luke"));
        assertFalse(BlowsAwayDeathStar("otherLuke"));
    }
}
