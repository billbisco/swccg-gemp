package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertNotAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Fire Extinguisher deploys on an astromech droid character, not on a
 * starship whose permanent astromech is R2-D2 (AR: permanents are not character cards).
 */
public class Card_2_025_Tests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("extinguisher", "2_25");
                    put("artooRed5", "111_2");
                    put("r2", "2_14");
                    put("luke", "1_19");
                    put("walkway", "5_79");
                    put("x2", "1_24");
                    put("red3", "1_145");
                    put("falcon", "1_143");
                    put("threepio", "1_5");
                    put("pilot", "1_29");
                }},
                new HashMap<>() {{
                    put("other", "5_166");
                    put("trap", "2_124");
                    put("lateral", "1_222");
                    put("destroyer", "1_302");
                    put("ion", "1_318");
                    put("vader", "1_168");
                    put("q2", "2_99");
                }},
                10,
                10,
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
    public void FireExtinguisherStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("extinguisher").getBlueprint();
        
        assertEquals("Fire Extinguisher", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
            add(Keyword.DEVICE_THAT_DEPLOYS_ON_DROIDS);
        }});
    }

    @Test
    public void FireExtinguisherDoesNotDeployOnArtooDetooInRed5() {
        var scn = GetScenario();
        var extinguisher = scn.GetLSCard("extinguisher");
        var artooRed5 = scn.GetLSCard("artooRed5");
        var luke = scn.GetLSCard("luke");
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, artooRed5);
        scn.BoardAsPilot(artooRed5, luke);
        scn.MoveCardsToLSHand(extinguisher);
        scn.LSActivateForceCheat(6);

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(extinguisher, "Deploy"));
        assertNull(extinguisher.getAttachedTo());
    }

    @Test
    public void FireExtinguisherStillDeploysOnAstromechCharacter() {
        var scn = GetScenario();
        var extinguisher = scn.GetLSCard("extinguisher");
        var r2 = scn.GetLSCard("r2");
        var walkway = scn.GetLSCard("walkway");

        scn.StartGame();
        scn.MoveLocationToTable(walkway);
        scn.MoveCardsToLocation(walkway, r2);
        scn.MoveCardsToLSHand(extinguisher);
        scn.LSActivateForceCheat(6);

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(extinguisher, "Deploy"));
        scn.LSDeployCard(extinguisher);
        assertTrue(scn.LSHasCardChoiceAvailable(r2));
        scn.LSChooseCard(r2);
        scn.PassAllResponses();
        assertEquals(r2, extinguisher.getAttachedTo());
    }

    @Test
    public void FireExtinguisherDeploysOnlyOnYourAstromechDroid() {
        var scn = GetScenario();

        var extinguisher = scn.GetLSCard("extinguisher");
        var r2 = scn.GetLSCard("r2");
        var x2 = scn.GetLSCard("x2");
        var threepio = scn.GetLSCard("threepio");
        var luke = scn.GetLSCard("luke");
        var q2 = scn.GetDSCard("q2");
        var site = scn.GetLSCard("walkway");

        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLSHand(extinguisher);
        scn.MoveCardsToLocation(site, r2, x2, threepio, luke, q2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(extinguisher);

        assertTrue(scn.LSHasCardChoicesAvailable(r2, x2));
        assertTrue(scn.LSHasCardChoicesNotAvailable(threepio, luke, q2));
    }

    /** Dark Side deploys Program Trap on R2-X2, then Luke's battle destiny of 5 matches the 5 characters there. */
    private void ExplodeProgramTrap(VirtualTableScenario scn) {
        var x2 = scn.GetLSCard("x2");
        var trap = scn.GetDSCard("trap");
        var site = scn.GetLSCard("walkway");

        scn.MoveCardsToDSHand(trap);
        scn.MoveCardsToLocation(site, x2, scn.GetLSCard("r2"), scn.GetLSCard("luke"), scn.GetLSCard("threepio"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(trap);
        scn.DSChooseCard(x2);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(x2, trap));

        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareLSDestiny(5);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.SkipToPowerSegment();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.DSChooseNo();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.LSChooseYes();
        scn.PassAllResponses();
    }

    @Test
    public void FireExtinguisherCancelsAnExplodingProgramTrapHere() {
        var scn = GetScenario();
        //test1: with Fire Extinguisher on another droid at the same site, the exploding trap is canceled
        //test2: without it, every character there is lost

        var x2 = scn.GetLSCard("x2");
        var luke = scn.GetLSCard("luke");
        var threepio = scn.GetLSCard("threepio");
        var r2 = scn.GetLSCard("r2");
        var trap = scn.GetDSCard("trap");
        var site = scn.GetLSCard("walkway");

        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, r2);
        scn.AttachCardsTo(r2, scn.GetLSCard("extinguisher"));
        ExplodeProgramTrap(scn);
        assertInZone(Zone.LOST_PILE, trap); //test1
        scn.PassAllResponses();
        assertAtLocation(site, x2, luke, threepio, r2); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("walkway"));
        ExplodeProgramTrap(scn);
        for (var card : List.of(scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("threepio"), scn.GetLSCard("r2"))) {
            scn.DSChooseCard(card);
            scn.PassAllResponses();
        }
        assertNotAtLocation(scn.GetLSCard("walkway"), scn.GetLSCard("x2"), scn.GetLSCard("luke"), scn.GetLSCard("threepio"), scn.GetLSCard("r2")); //test2
    }

    @Test
    public void FireExtinguisherProtectsStarshipItIsAboardFromLateralDamage() {
        var scn = GetScenario();

        var red3 = scn.GetLSCard("red3");
        var falcon = scn.GetLSCard("falcon");
        var lateral = scn.GetDSCard("lateral");
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(lateral);
        SetUpFleet(scn, system);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(lateral);
        scn.DSChooseCard(system);
        assertTrue(scn.DSHasCardChoiceAvailable(falcon));
        assertTrue(scn.DSHasCardChoiceNotAvailable(red3));
    }

    private void SetUpFleet(VirtualTableScenario scn, PhysicalCardImpl system) {
        var red3 = scn.GetLSCard("red3");
        var x2 = scn.GetLSCard("x2");
        scn.MoveCardsToLocation(system, red3, scn.GetLSCard("falcon"));
        scn.BoardAsPilot(red3, scn.GetLSCard("pilot"));
        scn.MoveCardsToLocation(system, x2);
        scn.BoardAsPassenger(red3, x2);
        scn.AttachCardsTo(x2, scn.GetLSCard("extinguisher"));
    }

    @Test
    public void FireExtinguisherProtectsStarshipItIsAboardFromIonCannons() {
        var scn = GetScenario();

        var red3 = scn.GetLSCard("red3");
        var falcon = scn.GetLSCard("falcon");
        var destroyer = scn.GetDSCard("destroyer");
        var ion = scn.GetDSCard("ion");
        var system = scn.GetDSStartingLocation();

        scn.StartGame();
        SetUpFleet(scn, system);
        scn.BoardAsPilot(falcon, scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(system, destroyer);
        scn.AttachCardsTo(destroyer, ion);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(system);
        scn.PassAllResponses();
        scn.DSUseCardAction(ion);
        assertTrue(scn.DSHasCardChoiceAvailable(falcon));
        assertTrue(scn.DSHasCardChoiceNotAvailable(red3));
    }

    /** Dark Side or Light Side initiates a battle at a site with the droid carrying Fire Extinguisher. */
    private void BattleWithDroid(VirtualTableScenario scn, String droid, boolean darkSideInitiates) {
        var site = scn.GetLSCard("walkway");
        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetLSCard(droid), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard(droid), scn.GetLSCard("extinguisher"));
        if (darkSideInitiates) {
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSInitiateBattle(site);
        }
        else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
        }
    }

    @Test
    public void FireExtinguisherOnArtooMayBeLostToCancelBattleJustInitiatedByOpponent() {
        var scn = GetScenario();
        var extinguisher = scn.GetLSCard("extinguisher");

        BattleWithDroid(scn, "r2", true);
        scn.LSUseCardAction(extinguisher, "Cancel battle");
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, extinguisher);
        assertFalse(scn.IsActiveBattle());
        assertAtLocation(scn.GetLSCard("walkway"), scn.GetLSCard("r2"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
    }

    @Test
    public void FireExtinguisherOnArtooMayBeLostToCancelBattleYouJustInitiated() {
        var scn = GetScenario();
        var extinguisher = scn.GetLSCard("extinguisher");

        BattleWithDroid(scn, "r2", false);
        scn.LSUseCardAction(extinguisher, "Cancel battle");
        scn.PassAllResponses();

        assertInZone(Zone.TOP_OF_LOST_PILE, extinguisher);
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void FireExtinguisherBattleCancelMayBeDeclined() {
        var scn = GetScenario();
        var extinguisher = scn.GetLSCard("extinguisher");

        BattleWithDroid(scn, "r2", true);
        assertTrue(scn.LSCardActionAvailable(extinguisher, "Cancel battle"));
        scn.LSPass();
        scn.PassAllResponses();

        assertTrue(scn.IsActiveBattle());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("r2"), extinguisher));
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void FireExtinguisherOnAnotherAstromechMayNotCancelBattle() {
        var scn = GetScenario();

        BattleWithDroid(scn, "x2", true);

        // Light Side is not asked for a response
        assertTrue(scn.IsActiveBattle());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void FireExtinguisherOnArtooMayNotCancelBattleAtAnotherSite() {
        var scn = GetScenario();
        var site = scn.GetLSCard("walkway");
        var other = scn.GetDSCard("other");

        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveLocationToTable(other);
        scn.MoveCardsToLocation(site, scn.GetLSCard("r2"));
        scn.AttachCardsTo(scn.GetLSCard("r2"), scn.GetLSCard("extinguisher"));
        scn.MoveCardsToLocation(other, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(other);

        assertTrue(scn.IsActiveBattle());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }
}
