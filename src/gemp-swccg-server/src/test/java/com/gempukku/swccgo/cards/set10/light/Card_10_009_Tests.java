package com.gempukku.swccgo.cards.set10.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_10_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leebo", "10_9");
                    put("falcon", "1_143");
                    put("xwing", "2_71");
                    put("kesselrun", "1_52");
                    put("kessel", "1_126");
                    put("hoth", "3_55");
                    put("wingman", "1_146");
                    put("rycarsrun", "4_36");
                    put("bigone", "4_82");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                    put("trooper", "1_194");
                }},
                60, 60,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void LEBO2D9LeeboStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leebo").getBlueprint();

        assertEquals("LE-BO2D9 (Leebo)", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Smuggler. Heavily modified Cybot Galactica LE-series repair droid. Information broker. Provides information gained through underworld channels to the Alliance.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.REFLECTIONS_II);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.INFORMATION_BROKER);
        }});
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    @Test
    public void LeeboAddsTwoToHyperspeedOnlyOfFreighterHeIsAboard() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), falcon);
        assertEquals(6, scn.GetHyperspeed(falcon));
        scn.BoardAsPilot(falcon, scn.GetLSCard("leebo"));
        assertEquals(8, scn.GetHyperspeed(falcon));
    }

    @Test
    public void LeeboDoesNotAddToHyperspeedOfOtherStarships() {
        var scn = GetScenario();
        var redFive = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), redFive);
        scn.BoardAsPilot(redFive, scn.GetLSCard("leebo"));
        assertEquals(5, scn.GetHyperspeed(redFive));
    }

    private VirtualTableScenario battleAboard(String ship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(ship), scn.GetLSCard("wingman"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("leebo"));
        scn.LSActivateForceCheat(2);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.SkipToPowerSegment();
        return scn;
    }

    @Test
    public void LeeboDrawsBattleDestinyWhileAboardFreighter() {
        var scn = battleAboard("falcon");
        assertEquals(1, scn.GetLSBattleDestinyCount());
        assertTrue(scn.LSDecisionAvailable("battle destiny?"));
    }

    @Test
    public void LeeboDoesNotDrawBattleDestinyAboardOtherStarship() {
        var scn = battleAboard("xwing");
        assertFalse(scn.LSDecisionAvailable("battle destiny?"));
    }

    @Test
    public void LeeboMayBeBattled() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leebo"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(scn.DSCanInitiateBattle(site));
    }

    @Test
    public void LeeboMakesOpponentLoseOneForceEachControlPhaseAfterKesselRun() {
        var scn = GetScenario();
        var leebo = scn.GetLSCard("leebo");
        var falcon = scn.GetLSCard("falcon");
        var kessel = scn.GetLSCard("kessel");
        var hoth = scn.GetLSCard("hoth");
        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(hoth, falcon);
        scn.BoardAsPilot(falcon, leebo);
        scn.MoveCardsToLSHand(scn.GetLSCard("kesselrun"));

        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(leebo));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("kesselrun"));
        scn.LSChooseCard(kessel);
        scn.LSChooseCard(leebo);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(1);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(falcon, "hyperspeed");
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSPass();
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(falcon, "hyperspeed");
        scn.LSChooseCard(hoth);
        scn.PassAllResponses();

        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(leebo, "Make opponent lose 1 Force");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(leebo));
    }

    /** Moves the Millennium Falcon in Light Side's next move phase; Leebo makes Dark Side lose Force when the control phase ends. */
    private void moveFalconTo(VirtualTableScenario scn, PhysicalCardImpl system, int forceLostInControlPhase) {
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSPass();
        if (forceLostInControlPhase > 0) {
            scn.PassAllResponsesUntil("Choose Force to lose");
            scn.DSPayRemainingForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(lost + forceLostInControlPhase, scn.GetDSLostPileCount());
        scn.SkipToPhase(Phase.MOVE);
        scn.PrepareDSDestiny(1);
        scn.LSUseCardAction(scn.GetLSCard("falcon"), "hyperspeed");
        scn.LSChooseCard(system);
        scn.PassAllResponses();
        assertAtLocation(system, scn.GetLSCard("falcon"));
    }

    @Test
    public void LeeboMakesOpponentLoseTwoForceAfterRycarsRunAndKesselRun() {
        var scn = GetScenario();
        var leebo = scn.GetLSCard("leebo");
        var falcon = scn.GetLSCard("falcon");
        var kessel = scn.GetLSCard("kessel");
        var hoth = scn.GetLSCard("hoth");
        var bigOne = scn.GetLSCard("bigone");
        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(hoth, falcon);
        scn.BoardAsPilot(falcon, leebo);
        scn.MoveCardsToLSHand(scn.GetLSCard("kesselrun"), scn.GetLSCard("rycarsrun"), bigOne);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(bigOne);
        scn.LSChooseCard(hoth);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("rycarsrun"));
        scn.LSChooseCard(bigOne);
        scn.LSChooseCard(falcon);
        scn.PassAllResponses();
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("kesselrun"));
        scn.LSChooseCard(kessel);
        scn.LSChooseCard(leebo);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(falcon, "sector");
        scn.LSChooseCard(bigOne);
        scn.PassAllResponses();

        scn.SkipToDSTurn();
        scn.PrepareDSDestiny(1);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(falcon, "sector");
        scn.LSChooseCard(hoth);
        scn.PassAllResponses();

        moveFalconTo(scn, kessel, 1);
        moveFalconTo(scn, hoth, 1);

        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSUseCardAction(leebo, "Make opponent lose 2 Force");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetDSLostPileCount());
    }
}
