package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 213_31 against the current card. */
public class Card_213_031_TextStates_Tests {
    @Test
    public void HuntDownAndDestroyTheJediPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "213_31o"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "213_31", "Printed", LocalDate.of(2020, 11, 9),
                "Deploy Vader's Castle and [Set 13] Visage Of The Emperor.\nFor remainder of game, you may not deploy characters except bounty hunters, droids, and Imperials. Where you have an Inquisitor, your total battle destiny is +1 (+2 if with a 'Hatred' card). Inquisitors are destiny +2.\nWhile this side up, once per turn, may [download] a [Cloud City] or Malachor battleground site.\nFlip this card if Vader is at a battleground site unless Luke, a Jedi, or a Padawan at a battleground site.");
        assertEquals(0, card.getDestiny(), 0.01);
        assertTrue(card.hasVirtualSuffix());
        var back = scn.GetDSCard("card").getOtherSideBlueprint();
        assertEquals(Title.Their_Fire_Has_Gone_Out_Of_The_Universe, back.getTitle());
        assertEquals("213_31", back.getTextState().currentId());
        assertEquals(7, back.getDestiny(), 0.01);
        assertFalse(back.getGameText().contains("Vader not on table"));
    }

    private static StartingSetup objective(String id) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return cards("objective", id, "castle", "209_50", "visage", "213_16", "cityOne", "5_173");
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 20 && !scn.AwaitingDSActivatePhaseActions(); i++) {
                    if (scn.DSAnyDecisionsAvailable() && scn.DSGetDecision().getText().contains("starting")) return;
                    if (!scn.DSAnyDecisionsAvailable()) return;
                    step(scn);
                }
            }
        };
    }

    private static VirtualTableScenario huntDown(String id) {
        var scn = table(cards("trooper", "1_28"), cards("vader", "1_168", "inquisitor", "213_6"), StartingSetup.DefaultLSGroundLocation, objective(id));
        scn.StartGame();
        return scn;
    }

    @Test
    public void HuntDownAndDestroyTheJediPrintedDoesNotDeployACloudCitySite() {
        for (String id : new String[]{"213_31o", "213_31"}) {
            var scn = huntDown(id);
            assertInZone(Zone.LOCATIONS, scn.GetDSCard("castle"));
            assertTrue(scn.IsAttachedTo(scn.GetDSCard("castle"), scn.GetDSCard("visage")));
            assertEquals(id.equals("213_31"), scn.GetDSCard("cityOne").getZone() == Zone.LOCATIONS);
        }
    }

    @Test
    public void HuntDownAndDestroyTheJediPrintedMakesInquisitorsDestinyPlusTwo() {
        for (String id : new String[]{"213_31o", "213_31"}) {
            var scn = huntDown(id);
            float printed = scn.GetDSCard("inquisitor").getBlueprint().getDestiny();
            assertEquals(printed + (id.equals("213_31o") ? 2 : 1), scn.game().getModifiersQuerying().getDestiny(scn.gameState(), scn.GetDSCard("inquisitor")), 0.01);
        }
    }

    @Test
    public void TheirFireHasGoneOutOfTheUniversePrintedDoesNotFlipBackWhenVaderLeavesTheTable() {
        for (String id : new String[]{"213_31o", "213_31"}) {
            var scn = huntDown(id);
            var objective = scn.GetDSCard("objective");
            scn.MoveLocationToTable(scn.GetDSCard("cityOne"));
            scn.MoveCardsToLocation(scn.GetDSCard("cityOne"), scn.GetDSCard("vader"));
            stepTo(scn, LS, Phase.CONTROL);
            assertEquals(Title.Their_Fire_Has_Gone_Out_Of_The_Universe, objective.getBlueprint().getTitle());
            // The back keeps Inquisitors at the same destiny bonus
            float printed = scn.GetDSCard("inquisitor").getBlueprint().getDestiny();
            assertEquals(printed + (id.equals("213_31o") ? 2 : 1), scn.game().getModifiersQuerying().getDestiny(scn.gameState(), scn.GetDSCard("inquisitor")), 0.01);
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("vader"));
            stepTo(scn, DS, Phase.CONTROL);
            assertEquals(id.equals("213_31o") ? Title.Their_Fire_Has_Gone_Out_Of_The_Universe : Title.Hunt_Down_And_Destroy_The_Jedi, objective.getBlueprint().getTitle());
        }
    }
}
