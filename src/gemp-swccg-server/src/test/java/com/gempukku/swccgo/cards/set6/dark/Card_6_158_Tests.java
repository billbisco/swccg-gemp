package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_158_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("odds", "4_27");
                    put("threepio", "1_5");
                    put("luke", "1_19");
                    put("trooperls", "1_28");
                }},
                new HashMap<>() {{
                    put("torture", "6_158");
                    put("workshop", "6_163");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("caller", "1_200");
                    put("bolt", "1_205");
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
    public void TortureStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("torture").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TortureCancelsNeverTellMeTheOddsJustInserted() {
        var scn = GetScenario();
        var odds = scn.GetLSCard("odds");
        var torture = scn.GetDSCard("torture");

        scn.StartGame();
        scn.MoveCardsToLSHand(odds);
        scn.MoveCardsToDSHand(torture);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(odds);
        scn.PassForceUseResponses();
        scn.DSPlayUsedInterrupt(torture);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, odds);
        assertInZone(Zone.USED_PILE, torture);
    }

    /** The droid is an escorted captive at the Droid Workshop and Dark Side holds Torture in the control phase. */
    private void SetUpWorkshop(VirtualTableScenario scn, PhysicalCardImpl droid) {
        var torture = scn.GetDSCard("torture");
        var workshop = scn.GetDSCard("workshop");
        var trooper = scn.GetDSCard("trooper");
        scn.MoveLocationToTable(workshop);
        scn.MoveCardsToLocation(workshop, trooper);
        scn.MoveCardsToLocation(workshop, droid);
        scn.CaptureCardWith(trooper, droid);
        scn.MoveCardsToDSHand(torture);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFillerRange(8).toArray(new PhysicalCardImpl[0]));
        scn.SkipToPhase(Phase.CONTROL);
    }

    @Test
    public void TortureMakesCapturedDroidAtDroidWorkshopLostAndRetrievesItsForfeit() {
        var scn = GetScenario();
        //test1: 4 Force retrieved; Torture itself is lost
        var threepio = scn.GetLSCard("threepio");
        var torture = scn.GetDSCard("torture");

        scn.StartGame();
        SetUpWorkshop(scn, threepio);
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayLostInterrupt(torture);
        scn.DSChooseCard(threepio);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, threepio, torture);
        assertEquals(lost - 4 + 1, scn.GetDSLostPileCount()); //test1
    }

    @Test
    public void TortureMakesStolenDroidAtDroidWorkshopLostAndRetrievesTwiceItsForfeit() {
        var scn = GetScenario();
        //test1: Threepio, stolen by Dark Side with a Caller
        //test2: 2 x 4 Force retrieved; Threepio and Torture are lost
        var threepio = scn.GetLSCard("threepio");
        var torture = scn.GetDSCard("torture");
        var workshop = scn.GetDSCard("workshop");
        var tarkin = scn.GetDSCard("tarkin");
        var caller = scn.GetDSCard("caller");
        var bolt = scn.GetDSCard("bolt");

        scn.StartGame();
        scn.MoveLocationToTable(workshop);
        scn.MoveCardsToLocation(workshop, tarkin, threepio);
        scn.AttachCardsTo(tarkin, caller);
        scn.AttachCardsTo(threepio, bolt);
        scn.MoveCardsToDSHand(torture);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFillerRange(10).toArray(new PhysicalCardImpl[0]));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(caller);
        scn.DSChooseCard(threepio);
        scn.PassAllResponsesUntil("Choose Control action");
        assertTrue(threepio.isStolen()); //test1
        scn.LSPass();
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayLostInterrupt(torture);
        scn.DSChooseCard(threepio);
        scn.PassAllResponsesUntil("");
        assertNotAtLocation(workshop, threepio);
        assertInZone(Zone.LOST_PILE, torture);
        assertEquals(lost + 1 - 8 + 1, scn.GetDSLostPileCount()); //test2
    }

    @Test
    public void TortureCannotTargetCapturedDroidElsewhereOrCaptiveThatIsNoDroid() {
        var scn = GetScenario();
        var threepio = scn.GetLSCard("threepio");
        var luke = scn.GetLSCard("luke");
        var torture = scn.GetDSCard("torture");
        var workshop = scn.GetDSCard("workshop");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(workshop);
        scn.MoveCardsToLocation(workshop, trooper);
        scn.CaptureCardWith(trooper, luke);
        scn.MoveCardsToLocation(site, vader);
        scn.CaptureCardWith(vader, threepio);
        scn.MoveCardsToDSHand(torture);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(torture));
    }

    @Test
    public void TortureCancelsNeverTellMeTheOddsJustRevealed() {
        var scn = GetScenario();
        //test1: everything above it leaves the Reserve Deck, and Light Side's next deployment reveals it
        //test2: Dark Side loses no Force
        var odds = scn.GetLSCard("odds");
        var trooperls = scn.GetLSCard("trooperls");
        var torture = scn.GetDSCard("torture");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(odds, trooperls);
        scn.MoveCardsToDSHand(torture);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCard(odds);
        scn.PassAllResponsesUntil("Choose Deploy action");
        for (var card : new ArrayList<>(scn.gameState().getReserveDeck(scn.DS, false))) {
            if (card != odds)
            scn.MoveCardsToTopOfDSUsedPile((PhysicalCardImpl) card);
        }
        scn.DSPass();
        int lost = scn.GetDSLostPileCount();
        scn.LSDeployCard(trooperls);
        scn.LSChooseCard(chasm);
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(torture)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayUsedInterrupt(torture); //test1
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, odds);
        assertInZone(Zone.USED_PILE, torture);
        assertEquals(lost, scn.GetDSLostPileCount()); //test2
    }
}
