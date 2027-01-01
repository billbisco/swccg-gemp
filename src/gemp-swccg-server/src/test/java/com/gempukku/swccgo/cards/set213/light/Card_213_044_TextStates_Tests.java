package com.gempukku.swccgo.cards.set213.light;

import com.gempukku.swccgo.common.*;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 213_44 against the current card. */
public class Card_213_044_TextStates_Tests {
    @Test
    public void YodaMasterOfTheForcePrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "213_44o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "213_44", "Printed", LocalDate.of(2020, 11, 9),
                "Power +3 while defending a battle (or while exactly two Jedi on table). Once per game, during your move phase, may relocate to a battleground site as a regular move. Immune to attrition.");
        assertEquals(4, card.getDestiny(), 0.01);
        assertEquals(4, card.getDeployCost(), 0.01);
        assertEquals(3, card.getPower(), 0.01);
        assertEquals(7, card.getAbility(), 0.01);
        assertEquals(7, card.getForfeit(), 0.01);
        assertTrue(card.hasVirtualSuffix());
    }

    @Test
    public void YodaMasterOfTheForcePrintedRelocatesToAnyBattlegroundSite() {
        for (String id : new String[]{"213_44o", "213_44"}) {
            // Cantina is a battleground without [Episode I]; the hut is no battleground
            var scn = started(cards("yoda", id, "badlands", "221_63", "cantina", "1_128", "hut", "4_89"), cards());
            for (String site : new String[]{"badlands", "cantina", "hut"})
                scn.MoveLocationToTable(scn.GetLSCard(site));
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("yoda"));
            stepTo(scn, LS, Phase.MOVE);
            int force = scn.GetLSForcePileCount();
            scn.LSUseCardAction(scn.GetLSCard("yoda"), "Relocate");
            assertTrue(mayChoose(scn, LS, scn.GetLSCard("badlands")));
            assertFalse(mayChoose(scn, LS, scn.GetLSCard("hut")));
            assertEquals(id.equals("213_44o"), mayChoose(scn, LS, scn.GetLSCard("cantina")));
            var destination = scn.GetLSCard(id.equals("213_44o") ? "cantina" : "badlands");
            scn.LSChooseCard(destination);
            settle(scn);
            assertAtLocation(destination, scn.GetLSCard("yoda"));
            assertEquals(force, scn.GetLSForcePileCount());
            // It was his regular move, and it works once per game
            stepTo(scn, LS, Phase.MOVE);
            assertFalse(scn.LSMoveAvailable(scn.GetLSCard("yoda")));
            stepTo(scn, DS, Phase.CONTROL);
            stepTo(scn, LS, Phase.MOVE);
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("yoda"), "Relocate"));
        }
    }
}
