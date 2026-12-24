package com.gempukku.swccgo.cards.set2210.dark;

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
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1210_30 (Anything Goes only). */
public class Card_2210_030_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("signal", "6_77");
                    put("podracer", "11_47");
                }},
                new HashMap<>() {{
                    put("disturbance", "2210_30");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.DeclineLSStartingInterrupt,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ADisturbanceInTheForceStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("disturbance").getBlueprint();

        assertEquals("A Disturbance In The Force", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ADisturbanceInTheForceDeploysOnTable() {
        var scn = new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("disturbance", "2210_30");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.DeclineLSStartingInterrupt,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        var disturbance = scn.GetDSCard("disturbance");

        scn.StartGame();
        scn.MoveCardsToDSHand(disturbance);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);

        assertTrue(scn.DSCardPlayAvailable(disturbance));
        scn.DSPlayCard(disturbance);
        scn.PassAllResponses();

        assertInZone(Zone.SIDE_OF_TABLE, disturbance);
    }

    private static final String PLACE = "Place podracer card out of play";
    private static final String RETRIEVE = "Retrieve 1 Force";

    /** Light Side fails to find an Effect with The Signal, so Dark Side verifies Light Side's Reserve Deck. */
    private VirtualTableScenario verifyOpponentsReserveDeck() {
        var scn = GetScenario();
        var signal = scn.GetLSCard("signal");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("disturbance"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToLSHand(signal);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("podracer"));
        scn.EnsureLSForcePile(3);
        scn.LSPlayCard(signal);
        scn.PassForceUseResponses();
        scn.PassCardPlayResponses();
        scn.LSExpectDecision("Verify Reserve Deck");
        scn.LSPass();
        scn.DSExpectDecision("Verify Reserve Deck");
        scn.DSPass();
        scn.LSPass();
        scn.DSExpectDecision("Just verified");
        return scn;
    }

    @Test
    public void ADisturbanceInTheForceRetrievesOneForceOnceWhenYouVerifyOpponentsReserveDeck() {
        var scn = verifyOpponentsReserveDeck();
        var disturbance = scn.GetDSCard("disturbance");
        int lost = scn.GetDSLostPileCount();

        assertTrue(scn.DSCardActionAvailable(disturbance, PLACE));
        scn.DSUseCardAction(disturbance, RETRIEVE);
        scn.PassAllResponses();

        assertEquals(lost - 1, scn.GetDSLostPileCount());
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("podracer"));
        assertTrue(scn.AwaitingDSControlPhaseActions());
    }

    @Test
    public void ADisturbanceInTheForcePlacesAPodracerCardOutOfPlayInsteadOfRetrieving() {
        var scn = verifyOpponentsReserveDeck();
        var disturbance = scn.GetDSCard("disturbance");
        var podracer = scn.GetLSCard("podracer");
        int lost = scn.GetDSLostPileCount();

        scn.DSUseCardAction(disturbance, PLACE);
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(podracer);
        scn.PassResponses("ABOUT_TO_BE_PLACED_OUT_OF_PLAY");
        scn.PassResponses("PLACED_OUT_OF_PLAY");
        scn.PassResponses("REMOVE_FROM_CARD_PILE");
        scn.PassResponses("LOOKED_AT_CARDS");
        scn.LSPass();
        scn.DSExpectDecision("VERIFY_CARD_PILE");
        assertEquals(Zone.OUT_OF_PLAY, podracer.getZone());
        assertFalse(scn.DSCardActionAvailable(disturbance, RETRIEVE));
        scn.PassAllResponses();
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    @Test
    public void ADisturbanceInTheForceMayBeDeclined() {
        var scn = verifyOpponentsReserveDeck();
        int lost = scn.GetDSLostPileCount();

        scn.DSDecline();
        scn.PassAllResponses();

        assertEquals(lost, scn.GetDSLostPileCount());
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("podracer"));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2210_30");
                    put("current", "1210_30");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.DeclineLSStartingInterrupt,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ADisturbanceInTheForceVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetDSCard("version").getBlueprint();
        var current = scn.GetDSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Deploy on table. Whenever you verify opponent's Reserve Deck, may place a card there with 'podracer' in game text out of play or retrieve 1 Force.",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1210_30", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }

    @Test
    public void ADisturbanceInTheForceVersionIsTheSameUniqueCardAsTheCurrentPrinting() {
        for (boolean currentOnTable : java.util.List.of(true, false)) {
            for (boolean otherOut : java.util.List.of(false, true)) {
                var scn = GetVersionScenario();
                var onTable = scn.GetDSCard(currentOnTable ? "current" : "version");
                var inHand = scn.GetDSCard(currentOnTable ? "version" : "current");
                scn.StartGame();

                if (otherOut)
                    scn.MoveCardsToDSSideOfTable(onTable);
                scn.MoveCardsToDSHand(inHand);
                scn.SkipToDSTurn(Phase.DEPLOY);
                scn.EnsureDSForcePile(8);
                assertEquals(!otherOut, scn.DSCardPlayAvailable(inHand));
            }
        }
    }
}
