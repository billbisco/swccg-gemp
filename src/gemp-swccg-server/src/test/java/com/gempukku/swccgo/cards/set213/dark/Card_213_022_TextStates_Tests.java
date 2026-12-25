package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 213_22 against the current card. */
public class Card_213_022_TextStates_Tests {
    @Test
    public void WorkingMuchMoreCloselyPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "213_22o"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "213_22", "Printed", LocalDate.of(2020, 11, 9),
                "If you have two Crimson Dawn characters in battle together, draw destiny and subtract that amount from attrition against you. OR [download] up to two Crimson Dawn characters. OR Cancel a hologram.");
        assertEquals(3, card.getDestiny(), 0.01);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals("Hologram.", card.getLore());
        assertTrue(card.hasKeyword(Keyword.HOLOGRAM));
        assertFalse(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintIconCheck(card, List.of(Icon.INTERRUPT, Icon.VIRTUAL_SET_13));
    }

    private static VirtualTableScenario table() {
        return started(cards("ben", "15_9", "wedge", "15_16"),
                cards("closely", "213_22o", "margo", "213_9", "dryden", "213_4", "visage", "200_107", "trooper", "1_194"));
    }

    @Test
    public void WorkingMuchMoreCloselyPrintedDeploysUpToTwoCrimsonDawnCharacters() {
        var scn = table();
        var closely = scn.GetDSCard("closely");
        scn.MoveCardsToHand(closely);
        ready(scn, DS, 8, Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("margo"), scn.GetDSCard("dryden"), scn.GetDSCard("trooper"));
        scn.DSPlayCard(closely, "Deploy characters");
        for (String name : new String[]{"margo", "dryden"}) {
            for (int i = 0; i < 20 && !mayChoose(scn, DS, scn.GetDSCard(name)); i++)
                step(scn);
            assertFalse(mayChoose(scn, DS, scn.GetDSCard("trooper")));
            scn.DSChooseCard(scn.GetDSCard(name));
            for (int i = 0; i < 10 && !mayChoose(scn, DS, scn.GetDSStartingLocation()); i++)
                step(scn);
            scn.DSChooseCard(scn.GetDSStartingLocation());
        }
        settle(scn);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("margo"), scn.GetDSCard("dryden"));
        assertInZone(Zone.LOST_PILE, closely);
    }

    @Test
    public void WorkingMuchMoreCloselyPrintedCancelsAHologram() {
        var scn = table();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("visage"));
        scn.MoveCardsToHand(scn.GetDSCard("closely"));
        stepTo(scn, DS, Phase.CONTROL);
        // Unlike the Effect, it does nothing to holograms by itself
        assertInZone(Zone.ATTACHED, scn.GetDSCard("visage"));
        scn.DSPlayCard(scn.GetDSCard("closely"), "Cancel");
        if (mayChoose(scn, DS, scn.GetDSCard("visage")))
            scn.DSChooseCard(scn.GetDSCard("visage"));
        settle(scn);
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("visage"), scn.GetDSCard("closely"));
    }

    @Test
    public void WorkingMuchMoreCloselyPrintedSubtractsDestinyFromAttritionWithTwoCrimsonDawnCharacters() {
        //test1: not with one; test2: with two, attrition 6 - 4
        for (boolean two : new boolean[]{false, true}) {
            var scn = table();
            var closely = scn.GetDSCard("closely");
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("margo"), scn.GetDSCard(two ? "dryden" : "trooper"), scn.GetLSCard("ben"), scn.GetLSCard("wedge"));
            scn.MoveCardsToHand(closely);
            battle(scn, LS, scn.GetDSStartingLocation());
            for (int i = 0; i < 40 && !scn.LSDecisionAvailable("battle destiny?"); i++)
                step(scn);
            scn.PrepareLSDestiny(6);
            boolean offered = offeredUntil(scn, DS, closely, "attrition", () -> battleDecided(scn));
            assertEquals(two, offered);
            if (two) {
                int before = scn.GetUnpaidDSAttrition();
                scn.PrepareDSDestiny(4);
                scn.DSPlayCard(closely, "attrition");
                for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++)
                    step(scn);
                assertEquals(before - 4, scn.GetUnpaidDSAttrition());
            }
        }
    }
}
