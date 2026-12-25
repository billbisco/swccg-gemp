package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_070_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("debt", "6_70");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("falcon", "1_143");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("evazan", "1_172");
                }}
        );
    }

    @Test
    public void LifeDebtStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("debt").getBlueprint();

        assertEquals("Life Debt", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void LifeDebtAddsTwoBattleDestinyWhenHanAndChewieBattleTogether() {
        var scn = GetScenario();
        var debt = scn.GetLSCard("debt");
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, vader, han, chewie);
        scn.MoveCardsToLSHand(debt);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1, scn.GetLSBattleDestinyCount());
        scn.LSPlayCard(debt, "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSBattleDestinyCount());
        assertEquals(1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, debt);
    }

    @Test
    public void LifeDebtAddsNoBattleDestinyWhenHanBattlesWithoutChewie() {
        var scn = GetScenario();
        var debt = scn.GetLSCard("debt");
        var han = scn.GetLSCard("han");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, vader, han, trooper);
        scn.MoveCardsToLSHand(debt);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(debt, "Add two battle destiny"));
    }

    @Test
    public void LifeDebtTakesFalconIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var debt = scn.GetLSCard("debt");
        var falcon = scn.GetLSCard("falcon");

        scn.StartGame();
        scn.MoveCardsToLSHand(debt);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(falcon);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(debt, "Take Falcon");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(falcon);
        scn.PassAllResponses();
        assertInHand(falcon);
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void LifeDebtDeploysChewieFreeWhenHanDefendsAlone() {
        var scn = GetScenario();
        var debt = scn.GetLSCard("debt");
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        var evazan = scn.GetDSCard("evazan");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, evazan, han);
        scn.MoveCardsToLSHand(debt);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfOwnReserveDeck(chewie);
        scn.DSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        scn.DrainLSForcePileTo(0);
        scn.PassForceUseResponses();
        scn.LSPlayCard(debt, "Deploy Chewie");
        scn.PassAllResponses();
        scn.LSChooseCard(chewie);
        scn.PassAllResponses();
        assertAtLocation(dsSite, chewie);
        assertTrue(scn.IsParticipatingInBattle(chewie));
        assertInZone(Zone.TOP_OF_LOST_PILE, debt);
    }

    @Test
    public void LifeDebtDoesNotDeployChewieWhenHanIsNotAlone() {
        var scn = GetScenario();
        var debt = scn.GetLSCard("debt");
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        var trooper = scn.GetLSCard("trooper");
        var evazan = scn.GetDSCard("evazan");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, evazan, han, trooper);
        scn.MoveCardsToLSHand(debt);
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfOwnReserveDeck(chewie);
        scn.DSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertNotAtLocation(dsSite, chewie);
    }

    @Test
    public void LifeDebtDoesNotDeployChewieWhenHanInitiatedTheBattle() {
        var scn = GetScenario();
        var debt = scn.GetLSCard("debt");
        var han = scn.GetLSCard("han");
        var chewie = scn.GetLSCard("chewie");
        var evazan = scn.GetDSCard("evazan");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, evazan, han);
        scn.MoveCardsToLSHand(debt);
        scn.MoveCardsToTopOfOwnReserveDeck(chewie);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(dsSite);
        scn.PassForceUseResponses();
        assertTrue(scn.LSCardPlayAvailable(debt, "Take Falcon"));
        assertFalse(scn.LSCardPlayAvailable(debt, "Deploy Chewie"));
    }
}
