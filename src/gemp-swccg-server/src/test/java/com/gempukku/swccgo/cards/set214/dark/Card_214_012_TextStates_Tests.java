package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 214_12 against the current card. */
public class Card_214_012_TextStates_Tests {
    @Test
    public void TheFirstOrderWasJustTheBeginningPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "214_12o"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "214_12", "Printed", LocalDate.of(2021, 3, 18),
                "Deploy on table. Your [Episode VII] troopers are forfeit +1. Once per turn, if [Episode VII] Emperor on table, may [download] Kijimi or place any three cards out of play from your Lost Pile to deploy a non-unique [Episode VII] trooper from Lost Pile. [Immune to Alter.]");
        assertEquals(4, card.getDestiny(), 0.01);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintIconCheck(card, List.of(Icon.EFFECT, Icon.EPISODE_VII, Icon.VIRTUAL_SET_14));
    }

    private static VirtualTableScenario game(String effect) {
        return started(cards(), cards("beginning", effect, "throne", "214_4", "palpatine", "214_8",
                "phasma", "204_38", "stormtrooper", "204_40", "stormtrooper2", "204_40", "kijimi", "214_6", "imperial", "1_194"));
    }

    @Test
    public void TheFirstOrderWasJustTheBeginningPrintedDeploysWithoutIWantThatMap() {
        for (String id : new String[]{"214_12o", "214_12"}) {
            var scn = game(id);
            scn.MoveCardsToHand(scn.GetDSCard("beginning"));
            stepTo(scn, DS, Phase.DEPLOY);
            assertEquals(id.equals("214_12o"), scn.DSCardPlayAvailable(scn.GetDSCard("beginning")));
        }
    }

    @Test
    public void TheFirstOrderWasJustTheBeginningPrintedAddsForfeitToUniqueTroopersToo() {
        for (String id : new String[]{"214_12o", "214_12"}) {
            var scn = game(id);
            scn.MoveCardsToSideOfTable(scn.GetDSCard("beginning"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("phasma"), scn.GetDSCard("stormtrooper"), scn.GetDSCard("imperial"));
            assertEquals(4, scn.GetForfeit(scn.GetDSCard("stormtrooper")));
            assertEquals(id.equals("214_12o") ? 5 : 4, scn.GetForfeit(scn.GetDSCard("phasma")));
            assertEquals(2, scn.GetForfeit(scn.GetDSCard("imperial")));
        }
    }

    private static VirtualTableScenario withEmperor(boolean emperor) {
        var scn = game("214_12o");
        scn.MoveCardsToSideOfTable(scn.GetDSCard("beginning"));
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        if (emperor)
            scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetDSCard("palpatine"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("stormtrooper2"), scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        ready(scn, DS, 5, Phase.DEPLOY);
        return scn;
    }

    @Test
    public void TheFirstOrderWasJustTheBeginningPrintedDeploysATrooperFromLostPileOncePerTurn() {
        var scn = withEmperor(false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("beginning")));
        scn = withEmperor(true);
        var beginning = scn.GetDSCard("beginning");
        assertTrue(scn.DSCardActionAvailable(beginning, "Deploy Kijimi"));
        scn.DSUseCardAction(beginning, "trooper from Lost Pile");
        for (int i = 0; i < 10 && !mayChoose(scn, DS, scn.GetDSFiller(1)); i++)
            step(scn);
        scn.DSChooseCards(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        choose(scn, DS, scn.GetDSCard("stormtrooper2"));
        choose(scn, DS, scn.GetDSStartingLocation());
        settle(scn);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper2"));
        stepTo(scn, DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(beginning));
    }

    @Test
    public void TheFirstOrderWasJustTheBeginningPrintedDeploysKijimi() {
        var scn = withEmperor(true);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("kijimi"));
        scn.DSUseCardAction(scn.GetDSCard("beginning"), "Deploy Kijimi");
        choose(scn, DS, scn.GetDSCard("kijimi"));
        settle(scn);
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("kijimi"));
    }
}
