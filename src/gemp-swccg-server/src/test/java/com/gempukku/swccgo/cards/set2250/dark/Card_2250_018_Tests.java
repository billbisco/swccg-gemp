package com.gempukku.swccgo.cards.set2250.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.CardActionSelectionDecision;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/** Pre-errata An Enemy Of The Republic (Dec 2009 sheet), a version of 1250_18. */
public class Card_2250_018_Tests {
    private static final String CANCEL = "Cancel battle destiny";

    private VirtualTableScenario scenario() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("obi", "1_21", "luke", "1_19", "droid", "1_5", "cancel", "5_50")),
                new HashMap<>(Map.of("enemy", "2250_18", "sidious", "1116_46", "senate", "12_167",
                        "vader", "1_168", "saber", "1_324", "sniper", "2_139", "upload", "1_194")),
                28, 28, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToDSHand(scn.GetDSCard("enemy"));
        return scn;
    }

    @Test public void AnEnemyOfTheRepublicPrintedMetadataMatches() {
        var scn = scenario();
        var b = scn.GetDSCard("enemy").getBlueprint();
        assertEquals("An Enemy Of The Republic", b.getTitle());
        assertEquals(Side.DARK, b.getSide());
        assertEquals(Uniqueness.UNIQUE, b.getUniqueness());
        assertEquals(6, b.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, b.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_5, b.getExpansionSet());
        assertEquals(Rarity.V, b.getRarity());
        assertFalse(b.hasVirtualSuffix());
        assertTrue(b.isLegacy());
        scn.BlueprintCardTypeCheck(b, new ArrayList<>(List.of(CardType.EFFECT)));
        scn.BlueprintIconCheck(b, new ArrayList<>(List.of(Icon.EFFECT, Icon.EPISODE_I,
                Icon.SIDIOUS, Icon.LEGACY_BLOCK_5)));
        scn.BlueprintKeywordCheck(b, new ArrayList<>());
    }

    @Test public void AnEnemyOfTheRepublicActuallyDeploysOnlyOnSidious() {
        var scn = scenario();
        var enemy = scn.GetDSCard("enemy");
        var sidious = scn.GetDSCard("sidious");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), sidious);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(enemy));
        scn.DSDeployCard(enemy);
        assertFalse(scn.DSHasCardChoiceAvailable(vader));
        scn.DSChooseCard(sidious);
        scn.PassAllResponses();
        assertSame(sidious, enemy.getAttachedTo());
    }

    @Test public void AnEnemyOfTheRepublicDoesNotRelocateWhenSidiousIsAwayFromSenate() {
        var scn = battle(false, true);
        assertSame(scn.GetDSCard("sidious"), scn.GetDSCard("enemy").getAttachedTo());
    }

    private VirtualTableScenario battle(boolean atSenate, boolean withDroid) {
        var scn = scenario();
        var sidious = scn.GetDSCard("sidious");
        var site = scn.GetDSStartingLocation();
        var obi = scn.GetLSCard("obi");
        var droid = scn.GetLSCard("droid");
        var offSite = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(atSenate ? scn.GetDSCard("senate") : scn.GetLSStartingLocation(), sidious);
        scn.AttachCardsTo(sidious, scn.GetDSCard("enemy"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), obi);
        if (withDroid) scn.MoveCardsToLocation(site, droid);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), offSite);
        scn.MoveCardsToLSHand(scn.GetLSCard("cancel"));
        scn.EnsureDSForcePile(1);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        for (int i = 0; i < 35 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (Asked(scn, scn.LS, "Choose your participating character")) {
                assertTrue(scn.LSHasCardChoiceAvailable(obi));
                // Master List (2013, current): "their participating character", droids included (the card list, 2250_1018, says "non-droid")
                assertEquals(withDroid, scn.LSHasCardChoiceAvailable(droid));
                assertFalse(scn.LSHasCardChoiceAvailable(offSite));
                scn.LSChooseCard(obi);
            } else if (scn.LSGetDecision() instanceof CardActionSelectionDecision) scn.LSPass();
            else if (scn.DSGetDecision() instanceof CardActionSelectionDecision) scn.DSPass();
            else fail();
        }
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return scn;
    }

    @Test public void AnEnemyOfTheRepublicPreventsActualCancellationOfDarkDestinyOnlyInBattleHere() {
        for (boolean protectedHere : List.of(false, true)) {
            var scn = battle(protectedHere, false);
            var cancel = scn.GetLSCard("cancel");
            scn.PrepareDSDestiny(3);
            scn.SkipToPowerSegment();
            assertTrue(scn.DSDecisionAvailable("battle destiny?"));
            scn.DSChooseYes();
            boolean offered = false;
            for (int i = 0; i < 35 && !scn.LSDecisionAvailable("battle destiny?"); i++) {
                if (scn.LSGetDecision() instanceof CardActionSelectionDecision) {
                    if (Playable(scn, scn.LS, cancel, CANCEL)) {
                        assertFalse(protectedHere);
                        offered = true;
                        scn.LSPlayCard(cancel, CANCEL);
                    } else scn.LSPass();
                } else if (scn.DSGetDecision() instanceof CardActionSelectionDecision) scn.DSPass();
                else fail();
            }
            assertEquals(!protectedHere, offered);
            assertEquals(protectedHere ? 4 : 0, scn.GetDSTotalDestiny());
            assertInZone(protectedHere ? Zone.HAND : Zone.LOST_PILE, cancel);
        }
    }

    @Test public void AnEnemyOfTheRepublicReturnsBeforeActualLossAndMaySearchOrDecline() {
        snipe(true, true);
        snipe(true, false);
    }

    @Test public void AnEnemyOfTheRepublicCannotReturnOrSearchWithoutSidious() {
        snipe(false, false);
    }

    private void snipe(boolean withSidious, boolean take) {
        var scn = scenario();
        var sidious = scn.GetDSCard("sidious");
        var site = scn.GetDSStartingLocation();
        var vader = scn.GetDSCard("vader");
        var victim = scn.GetLSCard("luke");
        var enemy = scn.GetDSCard("enemy");
        var saber = scn.GetDSCard("saber");
        var sniper = scn.GetDSCard("sniper");
        var upload = scn.GetDSCard("upload");
        if (withSidious) scn.MoveCardsToLocation(scn.GetDSCard("senate"), sidious);
        scn.MoveCardsToLocation(site, vader, victim);
        scn.AttachCardsTo(victim, enemy);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(sniper);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(upload);
        scn.PrepareDSDestiny(5);
        scn.PrepareDSDestiny(6);
        assertTrue(scn.DSCardPlayAvailable(sniper));
        scn.DSPlayCard(sniper);
        boolean offered = false;
        List<PhysicalCard> remaining = null;
        for (int i = 0; i < 100 && !scn.AwaitingDSControlPhaseActions(); i++) {
            if (Asked(scn, scn.DS, "Take a card into hand from Reserve Deck?")) {
                assertSame(sidious, enemy.getAttachedTo());
                offered = true;
                remaining = new ArrayList<>(scn.GetDSReserveDeck());
                if (take) {
                    assertTrue(remaining.remove(upload));
                    scn.gameState().getRandom().setSeed(4096);
                    scn.DSChooseYes();
                } else scn.DSChooseNo();
            } else if (Choosable(scn, scn.DS, saber)) scn.DSChooseCard(saber);
            else if (Choosable(scn, scn.DS, victim)) scn.DSChooseCard(victim);
            else if (Choosable(scn, scn.DS, upload)) scn.DSChooseCard(upload);
            else if (scn.LSGetDecision() instanceof CardActionSelectionDecision) scn.LSPass();
            else if (scn.DSGetDecision() instanceof CardActionSelectionDecision) scn.DSPass();
            else fail();
        }
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertEquals(withSidious, offered);
        assertInZone(Zone.LOST_PILE, victim);
        if (withSidious) assertSame(sidious, enemy.getAttachedTo());
        else assertInZone(Zone.LOST_PILE, enemy);
        assertInZone(take ? Zone.HAND : Zone.RESERVE_DECK, upload);
        if (take) {
            assertNotNull(remaining);
            assertEquals(new HashSet<>(remaining), new HashSet<>(scn.GetDSReserveDeck()));
            assertNotEquals(remaining, scn.GetDSReserveDeck());
        } else if (remaining != null) assertEquals(remaining, scn.GetDSReserveDeck());
    }

    private VirtualTableScenario versionScenario() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("obi", "1_21", "luke", "1_19", "droid", "1_5")),
                new HashMap<>(Map.of("enemy", "2250_18", "current", "1250_18", "sidious", "1116_46", "senate", "12_167",
                        "vader", "1_168")),
                28, 28, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        return scn;
    }

    @Test
    public void AnEnemyOfTheRepublicOriginalIdentity() {
        var scn = versionScenario();
        assertLegacyVersion(scn.GetDSCard("enemy").getBlueprint(), scn.GetDSCard("current").getBlueprint(), "1250_18", "",
                LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21),
                "Deploy on Sidious. While at Senate, if battle was just initiated anywhere, opponent must relocate this card to their participating character; during battle here, your destiny draws may not be canceled. If character about to be lost, relocate to Sidious; may ▲ a card.");
    }

    @Test
    public void AnEnemyOfTheRepublicOriginalMayBeRelocatedToAParticipatingDroid() {
        var scn = versionScenario();
        var sidious = scn.GetDSCard("sidious");
        var site = scn.GetDSStartingLocation();
        var obi = scn.GetLSCard("obi");
        var droid = scn.GetLSCard("droid");
        var offSite = scn.GetLSCard("luke");
        var enemy = scn.GetDSCard("enemy");
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), sidious);
        scn.AttachCardsTo(sidious, enemy);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), obi, droid);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), offSite);
        scn.EnsureDSForcePile(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        boolean chose = false;
        for (int i = 0; i < 35 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            if (Asked(scn, scn.LS, "Choose your participating character")) {
                assertTrue(scn.LSHasCardChoiceAvailable(obi));
                assertTrue(scn.LSHasCardChoiceAvailable(droid));
                assertFalse(scn.LSHasCardChoiceAvailable(offSite));
                scn.LSChooseCard(droid);
                chose = true;
            } else if (scn.LSGetDecision() instanceof CardActionSelectionDecision) scn.LSPass();
            else if (scn.DSGetDecision() instanceof CardActionSelectionDecision) scn.DSPass();
            else fail("Unexpected battle-start decision: " + scn.GetCurrentDecision().getText());
        }
        assertTrue(chose);
        assertSame(droid, enemy.getAttachedTo());
    }

    @Test
    public void AnEnemyOfTheRepublicOriginalIsTheSameUniqueCardAsTheCurrentVersion() {
        for (boolean currentOnTable : java.util.List.of(true, false)) {
            for (boolean otherOut : java.util.List.of(false, true)) {
                var scn = versionScenario();
                var onTable = scn.GetDSCard(currentOnTable ? "current" : "enemy");
                var inHand = scn.GetDSCard(currentOnTable ? "enemy" : "current");
                var sidious = scn.GetDSCard("sidious");
                scn.MoveCardsToLocation(scn.GetDSCard("senate"), sidious);
                if (otherOut)
                    scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
                if (otherOut)
                    scn.AttachCardsTo(scn.GetDSCard("vader"), onTable);
                scn.MoveCardsToDSHand(inHand);
                scn.SkipToPhase(Phase.DEPLOY);
                scn.EnsureDSForcePile(10);
                assertEquals(!otherOut, scn.DSCardPlayAvailable(inHand));
            }
        }
    }

    private boolean Asked(VirtualTableScenario scn, String player, String text) {
        return scn.DecisionAvailable(player, text);
    }

    private boolean Choosable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        return scn.HasCardChoiceAvailable(player, card);
    }

    private boolean Playable(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        return scn.ActionAvailable(player, card, text);
    }
}
