package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_9_150_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("haven", "5_24");
                    put("revolution", "1_62");
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("sullust", "9_150");
                    put("vsd", "2_155");
                    put("tie", "1_304");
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
    public void SullustStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sullust").getBlueprint();

        assertEquals("Sullust", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(7, card.getParsec());
    }

    @Test
    public void SullustForceIconsAreCorrect() {
        var scn = GetScenario();
        var sullust = scn.GetDSCard("sullust");

        scn.StartGame();
        scn.MoveLocationToTable(sullust);
        assertEquals(2, scn.GetLSIconsOnLocation(sullust));
        assertEquals(2, scn.GetDSIconsOnLocation(sullust));
    }

    /** Dark Side takes control of the system Haven is on, so Haven is canceled. Returns the Force lost by Light Side. */
    private int LostWhenHavenIsCanceled(VirtualTableScenario scn, boolean havenAtSullust, boolean controlSullust) {
        var haven = scn.GetLSCard("haven");
        var yavin = scn.GetLSCard("yavin");
        var sullust = scn.GetDSCard("sullust");
        var vsd = scn.GetDSCard("vsd");
        var tie = scn.GetDSCard("tie");
        scn.StartGame();
        scn.MoveLocationToTable(sullust);
        scn.MoveLocationToTable(yavin);
        scn.SkipToPhase(Phase.CONTROL);
        scn.AttachCardsTo(havenAtSullust ? sullust : yavin, haven);
        if (controlSullust) scn.MoveCardsToLocation(sullust, vsd);
        if (!havenAtSullust) scn.MoveCardsToLocation(yavin, tie);
        scn.PassControlActions();
        scn.PassAllResponses();
        if (scn.AwaitingLSForceLossPayment()) scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(haven.getZone().isInPlay());
        return scn.GetLSLostPileCount();
    }

    @Test
    public void SullustDarkSideControlWhenHavenIsCanceledMakesOpponentLoseEightForce() {
        var scn = GetScenario();
        //test1: 8 Force and Haven, which was on Sullust
        //test2: Haven was elsewhere
        //test3: Sullust not controlled
        assertEquals(8 + 1, LostWhenHavenIsCanceled(scn, true, true)); //test1
        assertEquals(8 + 1, LostWhenHavenIsCanceled(GetScenario(), false, true)); //test2
        assertEquals(1, LostWhenHavenIsCanceled(GetScenario(), false, false)); //test3
    }

    @Test
    public void SullustIsImmuneToRevolution() {
        var scn = GetScenario();
        var revolution = scn.GetLSCard("revolution");
        var yavin = scn.GetLSCard("yavin");
        var sullust = scn.GetDSCard("sullust");

        scn.StartGame();
        scn.MoveLocationToTable(sullust);
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLSHand(revolution);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(revolution);
        assertTrue(scn.LSHasCardChoiceAvailable(yavin));
        assertFalse(scn.LSHasCardChoiceAvailable(sullust));
    }
}
