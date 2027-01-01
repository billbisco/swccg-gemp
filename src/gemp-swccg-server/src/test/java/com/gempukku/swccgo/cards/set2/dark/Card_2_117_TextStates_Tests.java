package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.cards.textstates.TextStateTestBase;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Text states of Besieged (2_117o; docs/legacy-versions.md "Text states").
 * As printed your characters anywhere on your Star Destroyer that holds the captured starship (or in Docking Bay 327) may
 * battle, not only those present with it; and if your characters in that battle are eliminated, the starship escapes.
 */
public class Card_2_117_TextStates_Tests extends TextStateTestBase {
    @Test
    public void BesiegedPrintedTextAndStatsAreCorrect() {
        var scn = ground(Map.of(), Map.of("card", "2_117o"));
        var card = scn.GetDSCard("card");
        assertTextState(card, "2_117", "Printed",
                "Deploy on a captured starship. Your characters on your Star Destroyer (or in Docking Bay 327) may battle opponent's characters on captured starship, as if at a site. If your characters are eliminated, starship escapes.",
                LocalDate.of(1996, 7, 1), LocalDate.of(1998, 11, 1));
        var blueprint = card.getBlueprint();
        assertEquals(Uniqueness.UNRESTRICTED, blueprint.getUniqueness());
        assertEquals(5, blueprint.getDestiny(), VirtualTableScenario.epsilon);
    }

    /** The Millennium Falcon with Luke aboard is held in the Launch Bay; two Imperial Pilots are aboard the Star Destroyer itself. */
    private static VirtualTableScenario capturedFalcon(String id) {
        var scn = space(Map.of("falcon", "1_143", "luke", "1_19", "chewie", "2_3"),
                Map.of("besieged", id, "vcsd", "2_155", "launchbay", "4_165", "tractor", "2_115", "pilot", "1_180"));
        var falcon = scn.GetLSCard("falcon");
        var vcsd = scn.GetDSCard("vcsd");
        var bay = scn.GetDSCard("launchbay");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vcsd, falcon);
        scn.BoardAsPassenger(falcon, scn.GetLSCard("luke"), scn.GetLSCard("chewie"));
        scn.AttachCardsTo(vcsd, scn.GetDSCard("tractor"));
        scn.BoardAsPilot(vcsd, scn.GetDSCard("pilot"));
        scn.MoveCardsToDSHand(bay);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(6);
        scn.DSDeployCard(bay);
        scn.PassAllResponses();
        scn.gameState().captureStarship(scn.game(), falcon, bay);
        for (String name : List.of("luke", "chewie")) {
            if (scn.GetLSCard(name).getAttachedTo() != falcon) {
                scn.BoardAsPassenger(falcon, scn.GetLSCard(name));
            }
        }
        scn.PassAllResponses();
        scn.AttachCardsTo(falcon, scn.GetDSCard("besieged"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(2);
        return scn;
    }

    @Test
    public void BesiegedPrintedLetsCharactersAnywhereOnTheStarDestroyerBattleAndStarshipEscapesIfTheyAreEliminated() {
        var scn = capturedFalcon("2_117o");
        var besieged = scn.GetDSCard("besieged");
        var pilot = scn.GetDSCard("pilot");
        assertTrue(darkMay(scn, besieged, "Initiate Besieged battle"));
        scn.DSUseCardAction(besieged, "Initiate Besieged battle");
        scn.DSChooseCards(pilot);
        scn.PassForceUseResponses();
        scn.PassBattleStartResponses();
        assertTrue(scn.IsParticipatingInBattle(pilot, scn.GetLSCard("luke"), scn.GetLSCard("chewie")));
        scn.SkipToDamageSegment(false);
        scn.DSPayBattleDamageFromCardInPlay(pilot);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        for (int i = 0; i < 20 && !scn.AwaitingLSBattlePhaseActions() && !scn.AwaitingDSBattlePhaseActions(); ++i) {
            if (scn.DecisionAvailable(scn.GetDecidingPlayer(), "Used Pile")) {
                settle(scn);
            }
            else if (scn.GetCurrentDecision().getText().toLowerCase().contains("required")) {
                scn.PlayerDecided(scn.GetDecidingPlayer(), "0");
            }
            else {
                pass(scn);
            }
        }
        assertTrue(lost(pilot));
        assertEquals(Zone.TOP_OF_USED_PILE == scn.GetLSCard("falcon").getZone() ? Zone.TOP_OF_USED_PILE : Zone.USED_PILE, scn.GetLSCard("falcon").getZone());
        assertTrue(lost(besieged));
    }

    @Test
    public void BesiegedNeedsCharactersPresentWithTheCapturedStarship() {
        var scn = capturedFalcon("2_117");
        assertTrue(scn.AwaitingDSBattlePhaseActions());
        assertFalse(darkMay(scn, scn.GetDSCard("besieged"), "Initiate Besieged battle"));
    }
}
