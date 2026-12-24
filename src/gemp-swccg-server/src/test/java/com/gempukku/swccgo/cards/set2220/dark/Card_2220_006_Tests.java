package com.gempukku.swccgo.cards.set2220.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1220_6 (Anything Goes only). */
public class Card_2220_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("piett", "2220_6");
                    put("devastator", "1_301");
                    put("tatooine", "1_289");
                    put("filler1", "1_194");
                    put("filler2", "1_186");
                    put("filler3", "1_173");
                    put("draw1", "1_187");
                    put("draw2", "1_179");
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
    public void CaptainPiettStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("piett").getBlueprint();

        assertEquals("Captain Piett", card.getTitle());
        assertEquals("Adds 3 to power of anything he pilots. Twice per game during opponent's turn, may place three cards from hand on your Force Pile to draw top two cards from Reserve Deck.", card.getGameText());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAPTAIN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.PIETT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.HOTH);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CaptainPiettAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var piett = scn.GetDSCard("piett");
        var devastator = scn.GetDSCard("devastator");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator);
        int unpiloted = devastator.getBlueprint().getPower().intValue();
        scn.BoardAsPilot(devastator, piett);
        assertEquals(9, unpiloted);
        assertEquals(unpiloted + 3, scn.GetPower(devastator)); // Master List (2013): [Pilot] 3 (card list PC-E1: 2)
    }

    @Test
    public void CaptainPiettPlacesThreeCardsOnForcePileToDrawTwoDuringOpponentsTurn() {
        var scn = GetScenario();
        var piett = scn.GetDSCard("piett");
        var filler1 = scn.GetDSCard("filler1");
        var filler2 = scn.GetDSCard("filler2");
        var filler3 = scn.GetDSCard("filler3");
        var draw1 = scn.GetDSCard("draw1");
        var draw2 = scn.GetDSCard("draw2");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, piett);
        scn.MoveCardsToDSHand(filler1, filler2, filler3);
        for (var card : new java.util.ArrayList<>(scn.GetDSHand())) {
            if (card != filler1 && card != filler2 && card != filler3) {
                scn.MoveCardsToTopOfDSReserveDeck((com.gempukku.swccgo.game.PhysicalCardImpl) card);
            }
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.MoveCardsToTopOfDSReserveDeck(draw2);
        scn.MoveCardsToTopOfDSReserveDeck(draw1);
        assertEquals(Zone.HAND, filler1.getZone());
        assertEquals(Zone.HAND, filler2.getZone());
        assertEquals(Zone.HAND, filler3.getZone());
        assertTrue(scn.DSCardActionAvailable(piett, "Place 3 cards on Force Pile to draw 2"));
        scn.DSUseCardAction(piett, "Place 3 cards on Force Pile to draw 2");
        int safety = 0;
        while (safety++ < 12 && scn.DSGetADParam("cardId") == null) {
            if (scn.LSGetDecision() != null) {
                scn.LSPass();
            } else if (scn.DSGetDecision() != null) {
                scn.DSPass();
            } else {
                break;
            }
        }
        choosePiettHandCard(scn, filler1);
        choosePiettHandCard(scn, filler2);
        choosePiettHandCard(scn, filler3);
        scn.PassAllResponses();
        assertTrue(filler1.getZone() == Zone.FORCE_PILE || filler1.getZone() == Zone.TOP_OF_FORCE_PILE);
        assertTrue(filler2.getZone() == Zone.FORCE_PILE || filler2.getZone() == Zone.TOP_OF_FORCE_PILE);
        assertTrue(filler3.getZone() == Zone.FORCE_PILE || filler3.getZone() == Zone.TOP_OF_FORCE_PILE);
        assertEquals(Zone.HAND, draw1.getZone());
        assertEquals(Zone.HAND, draw2.getZone());
    }

    @Test
    public void CaptainPiettDrawIsNotOfferedDuringYourTurn() {
        var scn = GetScenario();
        var piett = scn.GetDSCard("piett");
        var filler1 = scn.GetDSCard("filler1");
        var filler2 = scn.GetDSCard("filler2");
        var filler3 = scn.GetDSCard("filler3");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, piett);
        scn.MoveCardsToDSHand(filler1, filler2, filler3);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(piett, "Place 3 cards on Force Pile to draw 2"));
    }

    @Test
    public void CaptainPiettDrawsOnlyTwicePerGame() {
        var scn = GetScenario();
        var piett = scn.GetDSCard("piett");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), piett);
        for (int use = 1; use <= 3; use++) {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.MoveCardsToDSHand(scn.GetDSCard("filler1"), scn.GetDSCard("filler2"), scn.GetDSCard("filler3"), scn.GetDSCard("draw1"));
            scn.LSPass();
            assertEquals(use <= 2, scn.DSCardActionAvailable(piett, "Place 3 cards on Force Pile to draw 2"));
            if (use <= 2) {
                scn.DSUseCardAction(piett, "Place 3 cards on Force Pile to draw 2");
                scn.PassAllResponses();
                for (String filler : new String[]{"filler1", "filler2", "filler3"}) {
                    scn.DSChooseCard(scn.GetDSCard(filler));
                    scn.PassAllResponses();
                }
                scn.PassAllResponses();
                scn.SkipToDSTurn();
            }
        }
    }

    private void choosePiettHandCard(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl card) {
        int safety = 0;
        while (safety++ < 12 && scn.DSGetADParam("cardId") == null) {
            if (scn.LSGetDecision() != null) {
                scn.LSPass();
            } else if (scn.DSGetDecision() != null) {
                scn.DSPass();
            } else {
                break;
            }
        }
        assertTrue(scn.DSGetADParam("cardId") != null);
        scn.DSChooseCardIDFromSelection(card);
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2220_6");
                    put("current", "1220_6");
                    put("devastator", "1_301");
                    put("tatooine", "1_289");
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
    public void CaptainPiettVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetDSCard("version").getBlueprint();
        var current = scn.GetDSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(icon.name(), current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Adds 3 to power of anything he pilots. Twice per game during opponent's turn, may place three cards from hand on your Force Pile to draw top two cards from Reserve Deck.",
                card.getGameText());
        // The current card (Master List, 2013) repeats these words (Bill 2026-11-11).
        assertEquals(current.getGameText(), card.getGameText());
        var version = card.getLegacyVersion();
        assertEquals("1220_6", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }

    @Test
    public void CaptainPiettVersionIsTheSameUniqueCardAsTheCurrentPrinting() {
        for (boolean currentOnTable : java.util.List.of(true, false)) {
            for (boolean otherOut : java.util.List.of(false, true)) {
                var scn = GetVersionScenario();
                var onTable = scn.GetDSCard(currentOnTable ? "current" : "version");
                var inHand = scn.GetDSCard(currentOnTable ? "version" : "current");
                scn.StartGame();

                if (otherOut)
                    scn.MoveCardsToLocation(scn.GetDSStartingLocation(), onTable);
                scn.MoveCardsToDSHand(inHand);
                scn.SkipToDSTurn(Phase.DEPLOY);
                scn.EnsureDSForcePile(8);
                assertEquals(!otherOut, scn.DSCardPlayAvailable(inHand));
            }
        }
    }

    @Test
    public void CaptainPiettOriginalAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetVersionScenario();
        var piett = scn.GetDSCard("version");
        var devastator = scn.GetDSCard("devastator");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, devastator);
        int unpiloted = devastator.getBlueprint().getPower().intValue();
        scn.BoardAsPilot(devastator, piett);
        assertEquals(unpiloted + 3, scn.GetPower(devastator));
    }
}
