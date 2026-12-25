package com.gempukku.swccgo.cards.set209.dark;

import com.gempukku.swccgo.common.Phase;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.assertState;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.inReserveDeck;
import static com.gempukku.swccgo.cards.textstates.VmTextStateTable.start;
import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Vaneé as first printed (209_40o): destiny 3, and deploys -3 to any site with 'Vader' in its game text.
 */
public class Card_209_040_TextStates_Tests {
    private static int cost(String vanee, String where) {
        var scn = start("", "vanee=" + vanee + " platform=216_9 castle=209_50");
        var site = where == null ? scn.GetDSStartingLocation() : scn.GetDSCard(where);
        if (where != null)
            scn.MoveLocationToTable(site);
        scn.MoveCardsToDSHand(scn.GetDSCard("vanee"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("vanee"), site);
        assertAtLocation(site, scn.GetDSCard("vanee"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void VaneePrintedTextDeploysForThreeLessToASiteWithVaderInItsGameText() {
        //Mustafar: Private Platform names Vader but is no Vader's Castle site
        assertEquals(1, cost("209_40o", "platform"));
        assertEquals(1, cost("209_40o", "castle"));
        assertEquals(4, cost("209_40o", null));
        assertEquals(4, cost("209_40", "platform"));
        assertEquals(2, cost("209_40", "castle"));
    }

    @Test
    public void VaneePrintedTextState() {
        var scn = start("", "vanee=209_40o bare=209_40 saber=1_324");
        var vanee = scn.GetDSCard("vanee").getBlueprint();
        assertState(vanee, "209_40", "Printed", LocalDate.of(2018, 7, 6), "Deploys -3 to a site with 'Vader' in game text. Once during your turn, may activate 1 Force. Once per game, may [upload] a card with 'Vader' in title.");
        assertEquals("Vaneé", vanee.getDisplayTitle());
        assertEquals(3, vanee.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetDSCard("bare").getBlueprint().getDestiny(), scn.epsilon);
        assertEquals(4, vanee.getDeployCost(), scn.epsilon);
        assertEquals(2, vanee.getPower(), scn.epsilon);
        assertEquals(4, vanee.getAbility(), scn.epsilon);
        assertEquals(4, vanee.getForfeit(), scn.epsilon);
        //plays as on the current card: 1 Force during your turn, a card with 'Vader' in title once per game
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vanee"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("vanee"), "Activate 1 Force"));
        inReserveDeck(scn, scn.GetDSCard("saber"));
        scn.DSUseCardAction(scn.GetDSCard("vanee"), "Take a card");
        scn.DSChooseCard(scn.GetDSCard("saber"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("saber"));
    }
}
