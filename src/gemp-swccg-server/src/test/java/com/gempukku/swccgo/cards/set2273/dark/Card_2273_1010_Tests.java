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

import static com.gempukku.swccgo.cards.set2271.VersionAsserts.assertSameUniqueCard;
import static com.gempukku.swccgo.cards.set2271.VersionAsserts.assertVersion;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Kessel Surveillance System PC-E3 (PC card list 2012-07-21 to 2013-01-11), a version of 1273_10 (legacy batch B41). */
public class Card_2273_1010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("surveillance", "2273_1010");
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

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("luke", "1_19");
        }}, new HashMap<>() {{
            put("office", "1273_18");
            put("doole", "1273_9");
            put("operations", "1273_19");
            put("spice", "1_194");
            put("version", "2273_1010");
            put("current", "1273_10");
        }}, 30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts, StartingSetup.NoLSShields,
                StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KesselSurveillanceSystemCardListKesselSurveillanceSystemIsTheCurrentCardWithItsOwnText() {
        assertVersion(VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint("2273_1010"),
                VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint("1273_10"), "1273_10", "PC-E3",
                LocalDate.of(2012, 7, 21), LocalDate.of(2013, 2, 25),
                "Deploy on a Kessel site. Opponents Force drains are -1 here. Oncer per turn, if you just lost a card from Reserve Deck, may place a 'spice' card in owners Lost Pile to satisfy 1 additional Force loss. Once per game, may deploy Spice Mine Administrator here.");
    }

    @Test
    public void KesselSurveillanceSystemCardListKesselSurveillanceSystemIsTheSameUniqueCardAsTheCurrentCard() {
        assertSameUniqueCard(this::scenario, true, "version", "current", (s, c) -> {
            MissionTestSupport.ensurePlanetLayout(s, "Kessel", 8); s.MoveLocationToTable(s.GetDSCard("office")); if (c != null) s.AttachCardsTo(s.GetDSCard("office"), c);
        });
    }

    @Test
    public void KesselSurveillanceSystemCardListKesselSurveillanceSystemSpiceMakesOneReserveDeckCardSatisfyTwoForceLoss() {
        var s = scenario();
        s.StartGame();
        MissionTestSupport.ensurePlanetLayout(s, "Kessel", 8);
        var office = s.GetDSCard("office");
        s.MoveLocationToTable(office);
        s.AttachCardsTo(office, s.GetDSCard("version"));
        var operations = s.GetDSCard("operations");
        var spice = s.GetDSCard("spice");
        s.MoveCardsToDSSideOfTable(operations);
        s.StackCardsOn(operations, spice);
        s.SkipToDSTurn(Phase.CONTROL);
        int reserveBefore = s.GetDSReserveDeckCount();
        int forcePileBefore = s.GetDSForcePileCount();
        s.DSExecuteAdHocEffect(office, new LoseForceEffect(new TopLevelGameTextAction(office, s.DS, office.getCardId()), s.DS, 2));
        com.gempukku.swccgo.cards.set2271.VersionAsserts.resolveUntil(s, () -> {
            var d = s.GetAwaitingDecision(s.DS);
            String[] texts = d == null ? null : d.getDecisionParameters().get("actionText");
            return texts != null && java.util.Arrays.stream(texts).anyMatch(t -> t != null && t.contains("Place a 'spice' card in Lost Pile"));
        });
        s.DSChooseAction("Place a 'spice' card in Lost Pile");
        com.gempukku.swccgo.cards.set2271.VersionAsserts.resolveUntil(s, () -> s.AwaitingDSControlPhaseActions());
        assertTrue(s.GetDSLostPile().contains(spice));
        assertEquals(reserveBefore - 1, s.GetDSReserveDeckCount());
        assertEquals(forcePileBefore, s.GetDSForcePileCount());
    }



}
