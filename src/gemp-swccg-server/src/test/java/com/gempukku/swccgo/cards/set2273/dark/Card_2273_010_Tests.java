package com.gempukku.swccgo.cards.set2273.dark;

import com.gempukku.swccgo.cards.legacy.MissionTestSupport;
import com.gempukku.swccgo.cards.set1273.dark.LegacyVb73DarkTestSupport;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseForceEffect;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.set2271.VersionAsserts.assertVersion;
import static com.gempukku.swccgo.cards.set2271.VersionAsserts.resolveUntil;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Kessel Surveillance System (Jun 2011 slip: "Spice Mine Administrator"), a version of 1273_10. */
public class Card_2273_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("surveillance", "2273_10");
                    put("office", "1273_18");
                    put("doole", "1273_9");
                    put("operations", "1273_19");
                    put("spice", "1_194");
                }},
                10, 10,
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
    public void KesselSurveillanceSystemStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("surveillance").getBlueprint();
        assertEquals("Kessel Surveillance System", card.getTitle());

        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.LEGACY_BLOCK_7);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_7_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private VirtualTableScenario onOffice() {
        var scn = GetScenario();
        scn.StartGame();
        MissionTestSupport.ensurePlanetLayout(scn, "Kessel", 8);
        var office = scn.GetDSCard("office");
        scn.MoveLocationToTable(office);
        scn.AttachCardsTo(office, scn.GetDSCard("surveillance"));
        return scn;
    }

    @Test
    public void KesselSurveillanceSystemOpponentsForceDrainsMinusOneHere() {
        var scn = onOffice();
        var office = scn.GetDSCard("office");
        scn.MoveCardsToLocation(office, scn.GetLSCard("luke"));
        // Light drains on the two Dark icons, minus one
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), office, scn.LS), scn.epsilon);
    }

    @Test
    public void KesselSurveillanceSystemDeploysSpiceMineAdministratorHereOncePerGame() {
        var scn = onOffice();
        var doole = scn.GetDSCard("doole");
        var surveillance = scn.GetDSCard("surveillance");
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(doole);
        assertEquals("Moruth Doole, Kessel Administrator", doole.getBlueprint().getTitle());
        scn.DSUseCardAction(surveillance, "Deploy Spice Mine Administrator here");
        LegacyVb73DarkTestSupport.resolveUntil(scn, () -> doole.getZone() == Zone.AT_LOCATION);
        assertEquals(scn.GetDSCard("office"), doole.getAtLocation());
        // Once per game: not offered again, even on a later turn.
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(surveillance, "Deploy Spice Mine Administrator here"));
    }

    @Test
    public void KesselSurveillanceSystemSpiceMakesReserveDeckForceSatisfyAnAdditionalForceLoss() {
        var scn = onOffice();
        var operations = scn.GetDSCard("operations");
        var spice = scn.GetDSCard("spice");
        var office = scn.GetDSCard("office");
        scn.MoveCardsToDSSideOfTable(operations);
        scn.StackCardsOn(operations, spice);
        scn.SkipToDSTurn(Phase.CONTROL);
        int reserveBefore = scn.GetDSReserveDeckCount();
        int forcePileBefore = scn.GetDSForcePileCount();
        int usedBefore = scn.GetDSUsedPileCount();
        scn.DSExecuteAdHocEffect(office, new LoseForceEffect(new TopLevelGameTextAction(office, scn.DS, office.getCardId()), scn.DS, 2));
        LegacyVb73DarkTestSupport.passUntilAction(scn, scn.DS, "Place a 'spice' card in Lost Pile");
        scn.DSChooseAction("Place a 'spice' card in Lost Pile");
        LegacyVb73DarkTestSupport.resolveUntil(scn, () -> scn.AwaitingDSControlPhaseActions());
        assertTrue(scn.GetDSLostPile().contains(spice));
        // the 2 Force loss was satisfied by one card from Reserve Deck
        assertEquals(reserveBefore - 1, scn.GetDSReserveDeckCount());
        assertEquals(forcePileBefore, scn.GetDSForcePileCount());
        assertEquals(usedBefore, scn.GetDSUsedPileCount());
    }

    private static final String DEPLOY = "Deploy Spice Mine Administrator here";

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("luke", "1_19");
        }}, new HashMap<>() {{
            put("surveillance", "2273_10");
            put("current", "1273_10");
            put("office", "1273_18");
            put("doole", "1273_9");
        }}, 10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts, StartingSetup.NoLSShields,
                StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KesselSurveillanceSystemPcE1KesselSurveillanceSystemIsTheCurrentCardWithTheJuly2011ErrataText() {
        // Legacy batch B41: the forum errata of 2011-07-14 (p636351) is PC-E1; the re-made 7.3 sheet (2011-07-25) is PC-E2 (2273_3010, batch B41b).
        var s = scenario();
        assertVersion(s.GetDSCard("surveillance").getBlueprint(), s.GetDSCard("current").getBlueprint(), "1273_10", "PC-E1",
                LocalDate.of(2011, 7, 14), LocalDate.of(2011, 7, 25),
                "Deploy on a Kessel site. Opponent's Force drains are -1 here. Once per turn, if you are about to lose Force from Reserve Deck, may place a 'spice' card in owner's Lost Pile to make that Force satisfy 1 additional Force loss. Once per game, may deploy Spice Mine Administrator here from Reserve Deck; reshuffle.");
    }

    @Test
    public void KesselSurveillanceSystemOriginalKesselSurveillanceSystemIsTheSameUniqueCardAsTheCurrentVersion() {
        for (boolean currentOnTable : List.of(true, false)) {
            for (boolean otherOut : List.of(false, true)) {
                var s = scenario();
                var onTable = s.GetDSCard(currentOnTable ? "current" : "surveillance");
                var inHand = s.GetDSCard(currentOnTable ? "surveillance" : "current");
                s.StartGame();
                MissionTestSupport.ensurePlanetLayout(s, "Kessel", 8);
                var office = s.GetDSCard("office");
                s.MoveLocationToTable(office);
                if (otherOut)
                    s.AttachCardsTo(office, onTable);
                s.MoveCardsToDSHand(inHand);
                s.SkipToDSTurn(Phase.DEPLOY);
                s.EnsureDSForcePile(5);
                assertEquals(!otherOut, s.DSDeployAvailable(inHand));
            }
        }
    }

    @Test
    public void KesselSurveillanceSystemOriginalKesselSurveillanceSystemDeploysSpiceMineAdministratorHereOncePerGame() {
        var s = scenario();
        s.StartGame();
        MissionTestSupport.ensurePlanetLayout(s, "Kessel", 8);
        var office = s.GetDSCard("office");
        var surveillance = s.GetDSCard("surveillance");
        var doole = s.GetDSCard("doole");
        s.MoveLocationToTable(office);
        s.AttachCardsTo(office, surveillance);
        s.MoveCardsToLocation(office, s.GetLSCard("luke"));
        assertEquals(1, s.game().getModifiersQuerying().getForceDrainAmount(s.gameState(), office, s.LS), s.epsilon);
        s.SkipToDSTurn(Phase.DEPLOY);
        s.MoveCardsToTopOfDSReserveDeck(doole);
        // Spice Mine Administrator is Moruth Doole, Kessel Administrator's printed title
        assertTrue(s.DSCardActionAvailable(surveillance, DEPLOY));
        s.DSUseCardAction(surveillance, DEPLOY);
        resolveUntil(s, () -> doole.getZone() == Zone.AT_LOCATION);
        assertEquals(office, doole.getAtLocation());
        s.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(s.DSCardActionAvailable(surveillance, DEPLOY));
    }



}
