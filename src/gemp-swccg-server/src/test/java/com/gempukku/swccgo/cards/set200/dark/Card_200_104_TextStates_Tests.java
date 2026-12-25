package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.cards.textstates.ModernTextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Blaster Rack (V) (200_104): older texts.  */
public class Card_200_104_TextStates_Tests extends ModernTextStateTestBase {
    private VirtualTableScenario start() {
        var scn = game(cards("luke", "1_19"), cards("rack", "200_104o", "fett", "5_91", "fettRifle", "5_179", "ig88", "4_101", "dengar", "4_97", "saber", "1_324", "vader", "1_168", "st", "1_194", "rifle", "1_312"));
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("rack"));
        return scn;
    }

    @Test
    public void BlasterRackPrintedText() {
        var rack = start().GetDSCard("rack");
        assertTextState(rack, "200_104", "Printed", LocalDate.of(2018, 7, 8));
        assertGameText("Deploy on table. During your deploy phase, if you just deployed a unique (•) character, may [download] a matching weapon on that character. (Immune to Alter.)", rack);
    }

    @Test
    public void BlasterRackPrintedDeploysMatchingWeaponOnOneUniqueCharacterJustDeployedEachDeployPhase() {
        // once in a deploy phase, and not for a character that was already on table
        var scn = start();
        var rack = scn.GetDSCard("rack");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("vader"), scn.GetDSCard("fett"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(15);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(rack));
        for (String[] pair : new String[][]{{"vader", "saber"}, {"fett", "fettRifle"}}) {
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard(pair[1]));
            scn.DSDeployCard(scn.GetDSCard(pair[0]));
            scn.DSChooseCard(site);
            if (pair[0].equals("fett")) {
                assertFalse(offeredBefore(scn, DS, rack, "Deploy a matching weapon", scn::AwaitingLSDeployPhaseActions));
                break;
            }
            useWhenOffered(scn, DS, rack, "Deploy a matching weapon");
            for (int i = 0; i < 30 && !scn.AwaitingLSDeployPhaseActions(); i++) {
                if (mayChoose(scn, DS, scn.GetDSCard(pair[1]))) scn.DSChooseCard(scn.GetDSCard(pair[1]));
                else if (mayChoose(scn, DS, scn.GetDSCard(pair[0]))) scn.DSChooseCard(scn.GetDSCard(pair[0]));
                else step(scn);
            }
            assertTrue(scn.IsAttachedTo(scn.GetDSCard(pair[0]), scn.GetDSCard(pair[1])));
            scn.LSPass();
            assertFalse(scn.DSCardActionAvailable(rack));
        }
        assertFalse(scn.IsAttachedTo(scn.GetDSCard("fett"), scn.GetDSCard("fettRifle")));
    }

    @Test
    public void BlasterRackPrintedIsNotOfferedForANonUniqueCharacter() {
        var scn = start();
        scn.MoveCardsToDSHand(scn.GetDSCard("st"));
        ready(scn, DS, Phase.DEPLOY, 5);
        scn.DSDeployCard(scn.GetDSCard("st"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        assertFalse(offeredBefore(scn, DS, scn.GetDSCard("rack"), "matching weapon", scn::AwaitingLSDeployPhaseActions));
    }
}
