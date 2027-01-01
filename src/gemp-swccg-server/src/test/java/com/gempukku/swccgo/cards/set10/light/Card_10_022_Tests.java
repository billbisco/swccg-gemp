package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_10_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("info", "10_22");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("crew", "1_266");
                    put("monnok", "2_135");
                    put("tarkin", "1_179");
                    put("t1", "5_95");
                    put("t2", "5_95");
                    put("tie1", "1_304");
                    put("cylinder", "1_250");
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
    public void ShockingInformationAndGrimtaashStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("info").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ShockingInformationAndGrimtaashDisablesScompLinksAtOneLocationForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: only a location with a Scomp link; the Marketplace has none
        //test2: Dark Side cannot use Imperial Code Cylinder at the Chasm Walkway this turn
        //test3: next turn they can
        var info = scn.GetLSCard("info");
        var tarkin = scn.GetDSCard("tarkin");
        var cylinder = scn.GetDSCard("cylinder");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, tarkin);
        scn.MoveCardsToLSHand(info);
        scn.MoveCardsToDSHand(cylinder);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(cylinder));
        scn.DSPass();
        scn.LSPlayCard(info, "Disable");
        assertTrue(scn.LSHasCardChoiceAvailable(chasm));
        assertFalse(scn.LSHasCardChoiceAvailable(site)); //test1
        scn.LSChooseCard(chasm);
        scn.PassAllResponses();
        assertFalse(scn.DSCardPlayAvailable(cylinder)); //test2
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(cylinder)); //test3
    }

    /** Dark Side plays this card to look through Light Side's hand. */
    private void DSScans(VirtualTableScenario scn, PhysicalCardImpl card) {
        var info = scn.GetLSCard("info");
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLSHand(info, luke);
        scn.MoveCardsToDSHand(card);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.CONTROL);
    }

    private void PassUntilLightSideMayPlay(VirtualTableScenario scn) {
        var info = scn.GetLSCard("info");
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(info)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void ShockingInformationAndGrimtaashMakesOpponentLoseFourForcePlusCardAllowingScan() {
        var scn = GetScenario();
        //test1: they still see the hand
        //test2: 4 Force and Scanning Crew itself
        var info = scn.GetLSCard("info");
        var crew = scn.GetDSCard("crew");

        scn.StartGame();
        DSScans(scn, crew);
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCard(crew);
        scn.PassForceUseResponses();
        PassUntilLightSideMayPlay(scn);
        scn.LSPlayCard(info);
        scn.PassAllResponsesUntil("Opponent's hand"); //test1
        scn.DSDismissRevealedCards();
        scn.DSChooseNo();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, info);
        assertInZone(Zone.LOST_PILE, crew);
        assertEquals(lost + 4 + 1, scn.GetDSLostPileCount()); //test2
    }

    @Test
    public void ShockingInformationAndGrimtaashCannotAnswerMonnok() {
        var scn = GetScenario();
        var info = scn.GetLSCard("info");
        var monnok = scn.GetDSCard("monnok");

        scn.StartGame();
        DSScans(scn, monnok);
        scn.DSPlayLostInterrupt(monnok);
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("ptional responses"); i++) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(info));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.DSExpectDecision("Opponent's hand");
    }

    private void DSHandOf(VirtualTableScenario scn, int cards) {
        var info = scn.GetLSCard("info");
        scn.MoveCardsToLSHand(info);
        scn.MoveCardsToDSHand(scn.GetDSFillerRange(cards).toArray(new PhysicalCardImpl[0]));
        scn.SkipToLSTurn(Phase.CONTROL);
    }

    @Test
    public void ShockingInformationAndGrimtaashPlacesAllButEightRandomCardsOfOpponentsHandOfThirteenInUsedPile() {
        var scn = GetScenario();
        var info = scn.GetLSCard("info");

        scn.StartGame();
        DSHandOf(scn, 13);
        int used = scn.GetDSUsedPileCount();
        scn.LSPlayCard(info, "random");
        scn.PassAllResponsesUntil("");
        assertEquals(8, scn.GetDSHandCount());
        assertEquals(used + 5, scn.GetDSUsedPileCount());
        assertInZone(Zone.USED_PILE, info);
    }

    @Test
    public void ShockingInformationAndGrimtaashCannotReduceOpponentsHandOfTwelve() {
        var scn = GetScenario();
        var info = scn.GetLSCard("info");

        scn.StartGame();
        DSHandOf(scn, 12);
        scn.LSExpectDecision("Choose Control action");
        assertFalse(scn.LSCardPlayAvailable(info, "random"));
    }

    @Test
    public void ShockingInformationAndGrimtaashRevealsOpponentsHandForFourForceAndCardsTheyHaveTwoOrMoreOfAreLost() {
        var scn = GetScenario();
        //test1: both Cloud City Troopers, not Tarkin or the TIE
        var info = scn.GetLSCard("info");
        var tarkin = scn.GetDSCard("tarkin");
        var t1 = scn.GetDSCard("t1");
        var t2 = scn.GetDSCard("t2");
        var tie1 = scn.GetDSCard("tie1");

        scn.StartGame();
        scn.MoveCardsToLSHand(info);
        scn.MoveCardsToDSHand(t1, t2, tarkin, tie1);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayLostInterrupt(info);
        scn.PassAllResponsesUntil("Opponent's hand");
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.DSDecided("temp0");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, t1, t2, info);
        assertInHand(tarkin, tie1); //test1
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void ShockingInformationAndGrimtaashCannotRevealOpponentsHandWithOnlyThreeForce() {
        var scn = GetScenario();
        var info = scn.GetLSCard("info");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        scn.MoveCardsToLSHand(info);
        scn.MoveCardsToDSHand(tarkin);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.EnsureLSForcePile(3);
        scn.LSPass();
        scn.LSChooseYes();
        scn.DSPass();
        scn.LSExpectDecision("Choose Control action");
        assertFalse(scn.LSPlayLostInterruptAvailable(info));
    }
}
