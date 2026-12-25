package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.cards.AbstractSite;
import com.gempukku.swccgo.cards.legacy.MissionTestSupport;
import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.CancelOpponentsForceDrainBonusesModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Card_1220_072_Tests {
    private static final String UPLOAD = "Take a Hoth card into hand";
    private static final StartingSetup START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>(Map.of("objective", "1220_72"));
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int step = 0; step < 12; step++) {
                if (scn.DSDecisionAvailable("On which side")) {
                    scn.DSChoose("Left");
                    continue;
                }
                if (scn.DSDecisionAvailable("Choose Block 6 Ice Plains")) {
                    var ice = scn.GetDSReserveDeck().stream().filter(c -> Filters.Ice_Plains.accepts(scn.game(), c)
                            && c.getBlueprint().getIconCount(Icon.LEGACY_BLOCK_6) > 0).findFirst().orElseThrow();
                    scn.DSChooseCard((PhysicalCardImpl) ice);
                    continue;
                }
                var next = List.of("objective", "hoth", "generators", "decree").stream()
                        .map(scn::GetDSCard).filter(scn::DSHasCardChoiceAvailable).findFirst();
                if (next.isPresent())
                    scn.DSChooseCard(next.get());
                else
                    break;
            }
        }
    };

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("revolution", "1_62", "rebel", "1_19", "lightShip", "9_74")),
                new HashMap<>(Map.ofEntries(Map.entry("hoth", "3_143"), Map.entry("generators", "1282_8"),
                        Map.entry("decipherIce", "3_148"), Map.entry("decree", "1220_38"), Map.entry("blockade", "1220_31"),
                        Map.entry("cannon", "3_158"), Map.entry("landing", "11_77"), Map.entry("landing8", "1282_3"),
                        Map.entry("garrison", "104_7"), Map.entry("marker", "3_149"), Map.entry("vader", "1_168"),
                        Map.entry("veers", "3_87"), Map.entry("walker", "3_157"), Map.entry("marker2", "3_144"),
                        Map.entry("darkShip", "1_301"), Map.entry("otherVehicle", "1_308"))),
                30, 30, StartingSetup.DefaultLSGroundLocation, START,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private PhysicalCardImpl setup(VirtualTableScenario scn) {
        // B19 owns the real 1261_52; this test fixture can be removed once that dependency lands.
        var ice = MissionTestSupport.putInHand(scn, 9072, scn.DS,
                new AbstractSite(Side.DARK, Title.Ice_Plains, Title.Hoth, Uniqueness.UNIQUE,
                        ExpansionSet.VIRTUAL_BLOCK_6_1, Rarity.V) {
                    {
                        addIcon(Icon.DARK_FORCE, 2);
                        addIcons(Icon.EXTERIOR_SITE, Icon.PLANET, Icon.HOTH);
                        addKeywords(Keyword.MARKER_5);
                    }
                });
        scn.MoveCardsToTopOfDSReserveDeck(ice);
        scn.StartGame();
        assertTrue("The real Objective starting sequence must finish", scn.GetDSCard("objective").getZone().isInPlay());
        return ice;
    }

    @Test
    public void printedObjectiveIdentity() {
        var scn = scenario();
        var bp = scn.GetDSCard("objective").getBlueprint();
        assertEquals("Imperial Occupation", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(0, bp.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>(List.of(CardType.OBJECTIVE)));
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
        scn.BlueprintIconCheck(bp, new ArrayList<>(List.of(Icon.OBJECTIVE, Icon.SPECIAL_EDITION, Icon.LEGACY_BLOCK_2)));
        var back = new Card1220_072_BACK();
        assertEquals("Imperial Control", back.getTitle());
        assertEquals(7, back.getDestiny(), scn.epsilon);
    }

    @Test(timeout = 10000)
    public void realPregameSelectsTheExactBlockSixAndEightPrintings() {
        var scn = scenario();
        var ice = setup(scn);
        assertEquals(Zone.LOCATIONS, scn.GetDSCard("hoth").getZone());
        assertEquals(Zone.LOCATIONS, ice.getZone());
        assertEquals("Pregame decision: " + scn.GetCurrentDecision().getText(),
                Zone.LOCATIONS, scn.GetDSCard("generators").getZone());
        assertFalse(scn.GetDSCard("decipherIce").getZone().isInPlay());
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("garrison"), Title.Sense));
    }

    @Test(timeout = 10000)
    public void frontUploadsARealCardOnceDuringOwnTurnOutsideControl() {
        var scn = scenario();
        setup(scn);
        var objective = scn.GetDSCard("objective");
        var cannon = scn.GetDSCard("cannon");
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(cannon);
        assertTrue(scn.DSCardActionAvailable(objective, UPLOAD));
        scn.DSUseCardAction(objective, UPLOAD);
        if (scn.DSHasCardChoiceAvailable(cannon))
            scn.DSChooseCard(cannon);
        scn.PassAllResponses();
        assertTrue(scn.GetDSHand().contains(cannon));
        if (scn.AwaitingLSDeployPhaseActions())
            scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(objective, UPLOAD));
    }

    @Test(timeout = 10000)
    public void bothConditionsFlipObjectiveAndRemovingBlockadeFlipsItBack() {
        var scn = scenario();
        setup(scn);
        var obj = scn.GetDSCard("objective");
        var generators = scn.GetDSCard("generators");
        var hoth = scn.GetDSCard("hoth");
        var blockade = scn.GetDSCard("blockade");
        recordBlownAway(scn, generators);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(obj.isFlipped());
        scn.AttachCardsTo(hoth, blockade);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(obj.isFlipped());
        assertEquals("Imperial Control", obj.getTitle());
        scn.MoveCardsToTopOfDSLostPile(blockade);
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(obj.isFlipped());
    }

    @Test(timeout = 10000)
    public void walkerGarrisonRetainsItsPrintedLostSubtypeButCannotBePlayedAgainAndWalkersCostLessOnlyAtMarkers() {
        var scn = scenario();
        var ice = setup(scn);
        var walker = scn.GetDSCard("walker");
        var garrison = scn.GetDSCard("garrison");
        scn.MoveCardsToLocation(ice, scn.GetDSCard("veers"));
        scn.MoveCardsToDSHand(garrison, walker);
        assertEquals(walker.getBlueprint().getDeployCost() - 1, costAt(scn, walker, ice), scn.epsilon);
        assertEquals(walker.getBlueprint().getDeployCost(), costAt(scn, walker, scn.GetLSStartingLocation()), scn.epsilon);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.MoveCardsToTopOfDSReserveDeck(walker);
        assertTrue(scn.DSCardPlayAvailable(garrison, "Take an AT-AT"));
        scn.DSPlayCard(garrison, "Take an AT-AT");
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("Choose Force to lose"))
            scn.DSChooseCard(scn.GetTopOfDSForcePile());
        scn.PassAllResponses();
        if (scn.DSHasCardChoiceAvailable(walker))
            scn.DSChooseCard(walker);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(garrison));
        assertTrue(scn.GetDSHand().contains(walker));
        scn.MoveCardsToDSHand(garrison);
        scn.MoveCardsToTopOfDSReserveDeck(walker);
        if (scn.AwaitingLSControlPhaseActions())
            scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(garrison, "Take an AT-AT"));
    }

    @Test(timeout = 10000)
    public void nonBlockEightLandingIsCanceledWithoutRemovingThePrintedBlockEightVersion() {
        var scn = scenario();
        setup(scn);
        var oldLanding = scn.GetDSCard("landing");
        var finalLanding = scn.GetDSCard("landing8");
        scn.MoveCardsToDSSideOfTable(oldLanding, finalLanding);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(oldLanding));
        assertTrue(finalLanding.getZone().isInPlay());
    }

    @Test(timeout = 10000)
    public void ImperialControlDeploysOnlyOneMarkerSiteInADeployPhase() {
        var scn = scenario();
        setup(scn);
        var obj = scn.GetDSCard("objective");
        var blockade = scn.GetDSCard("blockade");
        recordBlownAway(scn, scn.GetDSCard("generators"));
        scn.AttachCardsTo(scn.GetDSCard("hoth"), blockade);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(obj.isFlipped());
        var marker = scn.GetDSCard("marker");
        scn.MoveCardsToTopOfDSReserveDeck(marker);
        assertTrue(scn.DSCardActionAvailable(obj, "Deploy a marker site"));
        scn.DSUseCardAction(obj, "Deploy a marker site");
        if (scn.DSHasCardChoiceAvailable(marker))
            scn.DSChooseCard(marker);
        if (scn.DSDecisionAvailable("On which side"))
            scn.DSChoose("Left");
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, marker.getZone());
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("marker2"));
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(obj, "Deploy a marker site"));
    }


    @Test(timeout = 10000)
    public void imperialControlAddsForOnlyImperialsAtHothSystemAndRaisesRebelDeployOnlyAtHothSites() {
        var scn = scenario();
        var ice = setup(scn);
        var hoth = scn.GetDSCard("hoth");
        var ship = scn.GetDSCard("darkShip");
        var veers = scn.GetDSCard("veers");
        var rebel = scn.GetLSCard("rebel");
        flipToControl(scn);
        scn.MoveCardsToLSHand(rebel);
        assertEquals(rebel.getBlueprint().getDeployCost() + 1, costAt(scn, rebel, ice), scn.epsilon);
        assertEquals(rebel.getBlueprint().getDeployCost(), costAt(scn, rebel, scn.GetLSStartingLocation()), scn.epsilon);
        scn.MoveCardsToLocation(hoth, ship, scn.GetLSCard("lightShip"));
        scn.BoardAsPilot(ship, scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(ice, veers);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(8);
        scn.DSInitiateBattle(hoth);
        scn.PassAllResponses();
        var mods = scn.game().getModifiersQuerying();
        assertEquals(6, mods.getTotalBattleDestiny(scn.gameState(), scn.DS, 5), scn.epsilon);
        assertEquals(5, mods.getTotalBattleDestiny(scn.gameState(), scn.LS, 5), scn.epsilon);
    }

    @Test(timeout = 10000)
    public void backProtectsDrainBonusesOnlyUntilLightControlsAHothLocation() {
        var scn = scenario();
        var ice = setup(scn);
        var rebel = scn.GetLSCard("rebel");
        var veers = scn.GetDSCard("veers");
        flipToControl(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rebel);
        scn.MoveCardsToLocation(ice, veers);
        scn.ApplyAdHocModifier(new CancelOpponentsForceDrainBonusesModifier(rebel, Filters.any));
        var mods = scn.game().getModifiersQuerying();
        assertFalse(mods.isForceDrainModifierCanceled(scn.gameState(), ice, veers, scn.DS, scn.DS, 1));
        scn.MoveCardsToLocation(ice, rebel);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), veers);
        scn.SkipToPhase(Phase.BATTLE);
        assertTrue(mods.isForceDrainModifierCanceled(scn.gameState(), ice, veers, scn.DS, scn.DS, 1));
    }

    @Test(timeout = 10000)
    public void backRetrievesARealNonVehicleNonInterruptIntoHandAfterAnAtAtDeploys() {
        var scn = scenario();
        var ice = setup(scn);
        var obj = scn.GetDSCard("objective");
        var walker = scn.GetDSCard("walker");
        var vader = scn.GetDSCard("vader");
        flipToControl(scn);
        scn.MoveCardsToDSHand(walker);
        scn.MoveCardsToTopOfDSLostPile(vader, scn.GetDSCard("landing"), scn.GetDSCard("otherVehicle"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(10);
        scn.DSDeployCard(walker);
        if (scn.DSHasCardChoiceAvailable(ice))
            scn.DSChooseCard(ice);
        for (int i = 0; i < 10; i++) {
            var ds = scn.DSGetDecision();
            var ls = scn.LSGetDecision();
            if (ds != null && ds.getText().toLowerCase().contains("optional response")
                    && scn.DSCardActionAvailable(obj, "Retrieve a card into hand"))
                break;
            if (ls != null && ls.getText().toLowerCase().contains("optional response"))
                scn.LSPass();
            else if (ds != null && ds.getText().toLowerCase().contains("optional response"))
                scn.DSPass();
            else
                fail("Expected actual AT-AT deployment to offer retrieval");
        }
        scn.DSUseCardAction(obj, "Retrieve a card into hand");
        scn.PassAllResponses();
        if (scn.DSHasCardChoiceAvailable(vader))
            scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(scn.GetDSHand().contains(vader));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("landing")));
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("otherVehicle")));
    }


    @Test(timeout = 10000)
    public void revolutionIsCanceledOnEachFace() {
        for (boolean back : List.of(false, true)) {
            var scn = scenario();
            setup(scn);
            if (back)
                flipToControl(scn);
            var revolution = scn.GetLSCard("revolution");
            scn.MoveCardsToLSHand(revolution);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.EnsureLSForcePile(8);
            scn.LSDeployCard(revolution);
            if (scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()))
                scn.LSChooseCard(scn.GetLSStartingLocation());
            scn.PassAllResponses();
            assertTrue(scn.GetLSLostPile().contains(revolution));
            assertEquals(back, scn.GetDSCard("objective").isFlipped());
        }
    }

    private void flipToControl(VirtualTableScenario scn) {
        recordBlownAway(scn, scn.GetDSCard("generators"));
        scn.AttachCardsTo(scn.GetDSCard("hoth"), scn.GetDSCard("blockade"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.GetDSCard("objective").isFlipped());
    }

    private float costAt(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card, card, site,
                false, null, false, 0, null, false);
    }


    private void recordBlownAway(VirtualTableScenario scn, PhysicalCardImpl generators) {
        scn.game().getModifiersQuerying().blownAway(generators);
        scn.gameState().flipBlownAwayLocations(scn.game(), List.of(generators));
    }

}
