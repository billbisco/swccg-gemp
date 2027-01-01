package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_108_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bravo", "14_58");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("notgood", "14_108");
                    put("flagship", "14_114");
                    put("naboo", "12_169");
                    put("kessel", "1_288");
                    put("bay", "14_111");
                    put("destroyer", "1_302");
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
    public void ThisIsNotGoodStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("notgood").getBlueprint();

        assertEquals("This Is Not Good", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Bravo Fighter is landed aboard Blockade Flagship in Light Side's control phase; it needs more than 6 to 'blow away' the Flagship. */
    private void LandAboardFlagship(VirtualTableScenario scn) {
        var bravo = scn.GetLSCard("bravo");
        var notgood = scn.GetDSCard("notgood");
        var flagship = scn.GetDSCard("flagship");
        var naboo = scn.GetDSCard("naboo");
        var bay = scn.GetDSCard("bay");
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, flagship);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, bravo);
        scn.MoveCardsToDSHand(notgood);
        scn.SkipToLSTurn(Phase.ACTIVATE);
        scn.SkipToPhase(Phase.CONTROL);
    }

    @Test
    public void ThisIsNotGoodUsedSubtractsTwoFromAttemptToBlowAwayBlockadeFlagship() {
        var scn = GetScenario();
        var bravo = scn.GetLSCard("bravo");
        var notgood = scn.GetDSCard("notgood");
        var flagship = scn.GetDSCard("flagship");
        var naboo = scn.GetDSCard("naboo");

        scn.StartGame();
        LandAboardFlagship(scn);
        scn.LSPass();
        scn.DSPlayUsedInterrupt(notgood);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, notgood);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(bravo);
        scn.PassAllResponses();
        assertAtLocation(naboo, flagship);
    }

    @Test
    public void ThisIsNotGoodAttemptToBlowAwayBlockadeFlagshipSucceedsWithoutIt() {
        var scn = GetScenario();
        var bravo = scn.GetLSCard("bravo");
        var flagship = scn.GetDSCard("flagship");

        scn.StartGame();
        LandAboardFlagship(scn);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(bravo);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, flagship);
    }

    @Test
    public void ThisIsNotGoodUsedRequiresBlockadeFlagship() {
        var scn = GetScenario();
        var notgood = scn.GetDSCard("notgood");

        scn.StartGame();
        scn.MoveCardsToDSHand(notgood);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSPlayUsedInterruptAvailable(notgood));
    }

    @Test
    public void ThisIsNotGoodLostResetsHyperspeedOfAnyStarshipAtSameSystemAsYourBattleshipUntilEndOfTurn() {
        var scn = GetScenario();
        //test1: either player's starship there, not one elsewhere
        //test2: 3 Force, hyperspeed 0 until end of turn
        var xwing = scn.GetLSCard("xwing");
        var notgood = scn.GetDSCard("notgood");
        var flagship = scn.GetDSCard("flagship");
        var naboo = scn.GetDSCard("naboo");
        var kessel = scn.GetDSCard("kessel");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(naboo, flagship, xwing);
        scn.MoveCardsToLocation(kessel, destroyer);
        scn.MoveCardsToDSHand(notgood);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        assertFalse(scn.DSPlayLostInterruptAvailable(notgood));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayLostInterrupt(notgood);
        assertTrue(scn.DSHasCardChoicesAvailable(flagship, xwing)); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(destroyer));
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertEquals(0, scn.GetHyperspeed(xwing)); //test2
        assertEquals(3, scn.GetHyperspeed(flagship));
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, notgood);
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(0, scn.GetHyperspeed(xwing));
        scn.SkipToLSTurn();
        assertEquals(5, scn.GetHyperspeed(xwing));
    }

    @Test
    public void ThisIsNotGoodLostMayBePlayedDuringOpponentsDeployPhase() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var notgood = scn.GetDSCard("notgood");
        var flagship = scn.GetDSCard("flagship");
        var naboo = scn.GetDSCard("naboo");

        scn.StartGame();
        scn.MoveLocationToTable(naboo);
        scn.MoveCardsToLocation(naboo, flagship, xwing);
        scn.MoveCardsToDSHand(notgood);
        scn.EnsureDSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        assertTrue(scn.DSPlayLostInterruptAvailable(notgood));
    }

    @Test
    public void ThisIsNotGoodLostRequiresYourBattleship() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var notgood = scn.GetDSCard("notgood");
        var kessel = scn.GetDSCard("kessel");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, destroyer, xwing);
        scn.MoveCardsToDSHand(notgood);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(notgood));
    }
}
