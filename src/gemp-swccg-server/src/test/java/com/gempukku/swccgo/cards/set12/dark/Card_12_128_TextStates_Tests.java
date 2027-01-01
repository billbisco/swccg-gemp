package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.textstates.TableStepper.assertTextState;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Allegations Of Corruption (Coruscant): 12_128o1, the PC image marked E of 8 July 2018, is not immune to Alter. */
public class Card_12_128_TextStates_Tests {
    private VirtualTableScenario GetScenario(String id) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71"); // Alter
                    put("luke", "1_19"); // Luke Skywalker (Alter needs a character's ability)
                }},
                new HashMap<>() {{
                    put("allegations", id);
                    put("control", "3_134"); // another Effect on table, so that Alter always has a target
                    put("disturbance", "1_213"); // I Find Your Lack Of Faith Disturbing
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    @Test
    public void AllegationsOfCorruptionEMarkedTextStateIsCorrect() {
        var card = GetScenario("12_128o1").GetDSCard("allegations").getBlueprint();
        assertEquals("Allegations Of Corruption", card.getTitle());
        assertEquals("Plays on table. Once per game, may use 1 Force to stack one Interrupt just played here. To play any new Interrupt of the same name, player must first stack it here and use +1 Force for each Interrupt in stack, even if Interrupt is normally free.", card.getGameText());
        assertTextState(card, "12_128", "PC-E1", LocalDate.of(2018, 7, 8), null);
        assertEquals(5, card.getDestiny(), VirtualTableScenario.epsilon);
        assertTrue(card.hasIcon(Icon.GRABBER));
    }

    private boolean MayBeAltered(String id) {
        var scn = GetScenario(id);
        var allegations = scn.GetDSCard("allegations");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(allegations, scn.GetDSCard("disturbance"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("alter"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("disturbance")));
        return scn.LSHasCardChoiceAvailable(allegations);
    }

    @Test
    public void AllegationsOfCorruptionEMarkedTextMayBeAltered() {
        assertTrue(MayBeAltered("12_128o1"));
        assertFalse(MayBeAltered("12_128o"));
        assertFalse(MayBeAltered("12_128"));
    }
}
