package com.gempukku.swccgo.cards.set7.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_217_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("ywing", "1_147");
                    put("claw", "4_11");
                }},
                new HashMap<>() {{
                    put("beacon", "7_217");
                    put("boba", "5_91");
                    put("motti", "1_164");
                    put("trooper", "1_194");
                    put("destroyer", "1_302");
                    put("tie", "1_304");
                    put("site", "12_176");
                }},
                15,
                15,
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
    public void HomingBeaconStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("beacon").getBlueprint();

        assertEquals("Homing Beacon", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    /** X-wing carrying Homing Beacon at the Light Side system; Star Destroyer at the Dark Side system. */
    private void PlaceBeacon(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("destroyer"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetDSCard("beacon"));
    }
    private void AssertDeployRequirement(String character, boolean deployable) {
        var scn = GetScenario();
        var beacon = scn.GetDSCard("beacon");

        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("site"));
        scn.MoveCardsToLocation(scn.GetDSCard("site"), scn.GetDSCard(character));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.MoveCardsToDSHand(beacon);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertEquals(deployable, scn.DSDeployAvailable(beacon));
        if (deployable) {
            scn.DSDeployCard(beacon);
            assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("tie")));
            scn.DSChooseCard(scn.GetLSCard("xwing"));
            scn.PassAllResponses();
            assertTrue(scn.IsAttachedTo(scn.GetLSCard("xwing"), beacon));
        }
    }

    @Test
    public void HomingBeaconDeploysOnOpponentsStarshipWithYourBountyHunterOnTable() {
        AssertDeployRequirement("boba", true);
    }

    @Test
    public void HomingBeaconDeploysOnOpponentsStarshipWithYourImperialLeaderOnTable() {
        AssertDeployRequirement("motti", true);
    }

    @Test
    public void HomingBeaconMayNotDeployWithoutBountyHunterOrImperialLeader() {
        AssertDeployRequirement("trooper", false);
    }

    @Test
    public void HomingBeaconDeploysOnConcealedStarship() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var claw = scn.GetLSCard("claw");
        var beacon = scn.GetDSCard("beacon");
        var boba = scn.GetDSCard("boba");
        var destroyer = scn.GetDSCard("destroyer");
        var site = scn.GetDSCard("site");

        scn.StartGame();
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, boba);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing, destroyer);
        scn.AttachCardsTo(xwing, claw);
        scn.MoveCardsToDSHand(beacon);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(claw, "Attach");
        scn.LSChooseCard(destroyer);
        scn.PassAllResponses();
        assertTrue(xwing.isConcealed());
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(beacon);
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(xwing, beacon));
    }

    @Test
    public void HomingBeaconStarshipsMoveForFreeToThisLocation() {
        var scn = GetScenario();
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        PlaceBeacon(scn);
        scn.SkipToDSTurn(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(destroyer, scn.GetLSStartingLocation());
        scn.PassAllResponses();

        assertAtLocation(scn.GetLSStartingLocation(), destroyer);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void HomingBeaconStarshipsPayToMoveToOtherLocation() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var beacon = scn.GetDSCard("beacon");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), xwing, destroyer);
        scn.AttachCardsTo(xwing, beacon);
        scn.SkipToDSTurn(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(destroyer, scn.GetLSStartingLocation());
        scn.PassAllResponses();

        assertAtLocation(scn.GetLSStartingLocation(), destroyer);
        assertEquals(force - 1, scn.GetDSForcePileCount());
    }

    @Test
    public void HomingBeaconStarshipsMayMoveAsReactToThisLocation() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var beacon = scn.GetDSCard("beacon");
        var destroyer = scn.GetDSCard("destroyer");
        var tie = scn.GetDSCard("tie");

        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        PlaceBeacon(scn);
        scn.MoveCardsToLocation(system, tie);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.LSInitiateBattle(system);
        scn.DSUseCardAction(beacon, "react");
        scn.DSChooseCard(destroyer);
        scn.PassAllResponses();

        assertAtLocation(system, destroyer);
        assertTrue(scn.IsParticipatingInBattle(destroyer));
    }

    @Test
    public void HomingBeaconCancelsLandingClawOnThisStarshipOnlyDuringYourMovePhase() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var ywing = scn.GetLSCard("ywing");
        var claw = scn.GetLSCard("claw");
        var beacon = scn.GetDSCard("beacon");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        PlaceBeacon(scn);
        scn.AttachCardsTo(xwing, claw);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(beacon, "Cancel"));
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(beacon, "Cancel");
        scn.DSChooseCard(claw);
        scn.PassAllResponses();

        assertTrue(scn.GetLSLostPile().contains(claw));
    }

    @Test
    public void HomingBeaconMayNotCancelLandingClawOnAnotherStarship() {
        var scn = GetScenario();
        var ywing = scn.GetLSCard("ywing");
        var claw = scn.GetLSCard("claw");
        var beacon = scn.GetDSCard("beacon");

        scn.StartGame();
        PlaceBeacon(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ywing);
        scn.AttachCardsTo(ywing, claw);
        scn.SkipToDSTurn(Phase.MOVE);

        assertFalse(scn.DSCardActionAvailable(beacon, "Cancel"));
    }
}
