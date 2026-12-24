package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("welder", "6_49");
                    put("artoo", "1_24");
                    put("threepio", "1_5");
                    put("han", "1_11");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("tarkin", "1_179");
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
    public void ArcWelderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("welder").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEVICE_THAT_DEPLOYS_ON_DROIDS);
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    /** Passes responses until the condition holds. */
    private void PassResponsesUntil(VirtualTableScenario scn, BooleanSupplier condition) {
        for (int i = 0; i < 40 && !condition.getAsBoolean(); i++) {
            assertTrue(scn.GetCurrentDecision().getText().contains("esponses"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(condition.getAsBoolean());
    }

    @Test
    public void ArcWelderDeploysOnRUnitDroidOnly() {
        var scn = GetScenario();
        var welder = scn.GetLSCard("welder");
        var artoo = scn.GetLSCard("artoo");
        var threepio = scn.GetLSCard("threepio");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), artoo, threepio, han);
        scn.MoveCardsToLSHand(welder);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(welder);
        assertTrue(scn.LSHasCardChoiceAvailable(artoo));
        assertTrue(scn.LSHasCardChoicesNotAvailable(threepio, han));
        scn.LSChooseCard(artoo);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(artoo, welder));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    /** The droid with Arc Welder stands at the Marketplace. */
    private void VaderEscortsHan(VirtualTableScenario scn, PhysicalCardImpl vadersSite) {
        var welder = scn.GetLSCard("welder");
        var artoo = scn.GetLSCard("artoo");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), artoo);
        scn.AttachCardsTo(artoo, welder);
        scn.MoveCardsToLocation(vadersSite, vader);
        scn.CaptureCardWith(vader, han);
    }

    @Test
    public void ArcWelderReleasesEscortedCaptivePresentForTwoForceInYourControlPhase() {
        var scn = GetScenario();
        //test1: costs 2 Force
        //test2: Han is no longer a captive
        var welder = scn.GetLSCard("welder");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        VaderEscortsHan(scn, scn.GetDSStartingLocation());
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(welder, "Release");
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        scn.LSChooseRally();
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test1
        assertFalse(han.isCaptive()); //test2
        assertAtLocation(scn.GetDSStartingLocation(), han);
    }

    @Test
    public void ArcWelderCannotReleaseCaptiveAtAnotherSiteOrOutsideYourControlPhase() {
        var scn = GetScenario();
        //test1: captive at another site
        //test2: captive present, but in the deploy phase
        var welder = scn.GetLSCard("welder");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        VaderEscortsHan(scn, scn.GetLSStartingLocation());
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(welder)); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(welder)); //test2
    }

    /** The droid with Arc Welder and Luke stand with two stormtroopers and Tarkin; stops at Light Side's response to the battle. */
    private void BattleInitiatedBy(VirtualTableScenario scn, String player) {
        var welder = scn.GetLSCard("welder");
        var artoo = scn.GetLSCard("artoo");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var tarkin = scn.GetDSCard("tarkin");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, artoo, luke, trooper, trooper2, tarkin);
        scn.AttachCardsTo(artoo, welder);
        scn.SkipToNextTurn(player);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PlayerDecided(player, scn.GetCardActionId(player, site, "Initiate battle"));
        scn.PassForceUseResponses();
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable());
    }

    @Test
    public void ArcWelderExcludesOneOpponentsCharacterOfAbilityOneFromBattleYouInitiate() {
        var scn = GetScenario();
        //test1: only the characters with ability 1 may be chosen
        //test2: the chosen one is out of the battle, the other is still in it
        var welder = scn.GetLSCard("welder");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        BattleInitiatedBy(scn, scn.LS);
        scn.LSUseCardAction(welder, "Exclude");
        assertTrue(scn.LSHasCardChoicesAvailable(trooper, trooper2)); //test1
        assertTrue(scn.LSHasCardChoicesNotAvailable(tarkin, luke));
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(trooper)); //test2
        assertTrue(scn.IsParticipatingInBattle(trooper2));
    }

    @Test
    public void ArcWelderMayExcludeFromBattleInitiatedByOpponentOrDecline() {
        var scn = GetScenario();
        //test1: also offered when the opponent starts the battle
        //test2: declined, everyone takes part
        var welder = scn.GetLSCard("welder");
        var trooper = scn.GetDSCard("trooper");
        var trooper2 = scn.GetDSCard("trooper2");

        scn.StartGame();
        BattleInitiatedBy(scn, scn.DS);
        assertTrue(scn.LSCardActionAvailable(welder, "Exclude")); //test1
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(trooper, trooper2)); //test2
    }

    @Test
    public void ArcWelderCannotExcludeFromBattleAtAnotherSite() {
        var scn = GetScenario();
        var welder = scn.GetLSCard("welder");
        var artoo = scn.GetLSCard("artoo");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), artoo);
        scn.AttachCardsTo(artoo, welder);
        scn.MoveCardsToLocation(site, luke, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        PassResponsesUntil(scn, () -> scn.LSAnyDecisionsAvailable());
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.LSCardActionAvailable(welder));
    }
}
