package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_108_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("dash", "5_2");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("array", "5_108");
                    put("torture", "6_158");
                    put("aiiii", "5_130");
                    put("prison", "1_284");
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
    public void InterrogationArrayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("array").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void InterrogationArrayDeploysOnPrisonOnly() {
        var scn = GetScenario();
        //test1: not on the other sites
        var array = scn.GetDSCard("array");
        var prison = scn.GetDSCard("prison");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(prison);
        scn.MoveCardsToDSHand(array);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(array);
        assertTrue(scn.DSHasCardChoiceAvailable(prison));
        assertTrue(scn.DSHasCardChoicesNotAvailable(site, chasm)); //test1
        scn.DSChooseCard(prison);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(prison, array));
    }

    /** The Interrogation Array on the Detention Block Corridor with these captives imprisoned there, in Dark Side's control phase. */
    private void SetUpPrison(VirtualTableScenario scn, PhysicalCardImpl... captives) {
        var array = scn.GetDSCard("array");
        var prison = scn.GetDSCard("prison");
        scn.MoveLocationToTable(prison);
        scn.AttachCardsTo(prison, array);
        for (var captive : captives) {
            scn.MoveCardsToLocation(prison, captive);
            scn.gameState().imprisonCharacter(scn.game(), captive, prison);
        }
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.CONTROL);
    }

    @Test
    public void InterrogationArrayOpponentLosesOneForceForEachCaptiveOfAbilityMoreThanTwoHere() {
        var scn = GetScenario();
        //test1: Luke (4) and Han (3), not the captive with ability 2
        //test2: only once in the phase
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var dash = scn.GetLSCard("dash");
        var array = scn.GetDSCard("array");

        scn.StartGame();
        SetUpPrison(scn, luke, han, dash);
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(array, "lose");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //test1
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(array, "lose")); //test2
    }

    @Test
    public void InterrogationArrayOpponentLosesForceAtEndOfPhaseIfNotAskedBefore() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        SetUpPrison(scn, luke);
        int lost = scn.GetLSLostPileCount();
        scn.PassControlActions();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void InterrogationArrayDoesNotCountCaptivesElsewhere() {
        var scn = GetScenario();
        //test1: Leia is a captive of a stormtrooper at another site
        var dash = scn.GetLSCard("dash");
        var leia = scn.GetLSCard("leia");
        var array = scn.GetDSCard("array");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, trooper);
        scn.CaptureCardWith(trooper, leia);
        SetUpPrison(scn, dash);
        assertTrue(scn.DSCardActionAvailable(array));
        assertFalse(scn.DSCardActionAvailable(array, "lose")); //test1
    }

    /** Dark Side uses 1 Force to take the card into hand; only Torture and Aiiii! may be chosen. */
    private void DSTakes(VirtualTableScenario scn, PhysicalCardImpl card) {
        var luke = scn.GetLSCard("luke");
        var array = scn.GetDSCard("array");
        var torture = scn.GetDSCard("torture");
        var aiiii = scn.GetDSCard("aiiii");
        scn.MoveCardsToTopOfDSReserveDeck(torture, aiiii);
        SetUpPrison(scn, luke);
        scn.MoveCardsToTopOfDSReserveDeck(torture, aiiii);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(array, "into hand");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertInHand(card);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(array, "into hand"));
        assertTrue(scn.DSCardActionAvailable(array, "lose"));
    }

    @Test
    public void InterrogationArrayTakesTortureIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var torture = scn.GetDSCard("torture");

        scn.StartGame();
        DSTakes(scn, torture);
    }

    @Test
    public void InterrogationArrayTakesAiiiiIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var aiiii = scn.GetDSCard("aiiii");

        scn.StartGame();
        DSTakes(scn, aiiii);
    }

    @Test
    public void InterrogationArrayCannotTakeCardIntoHandWithoutForce() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var array = scn.GetDSCard("array");
        var prison = scn.GetDSCard("prison");

        scn.StartGame();
        scn.MoveLocationToTable(prison);
        scn.AttachCardsTo(prison, array);
        scn.MoveCardsToLocation(prison, luke);
        scn.gameState().imprisonCharacter(scn.game(), luke, prison);
        scn.DrainDSForcePileTo(0);
        scn.DSPass();
        scn.DSChooseYes();
        scn.LSPass();
        scn.DSExpectDecision("Choose Control action");
        assertFalse(scn.DSCardActionAvailable(array, "into hand"));
        assertTrue(scn.DSCardActionAvailable(array, "lose"));
    }
}
