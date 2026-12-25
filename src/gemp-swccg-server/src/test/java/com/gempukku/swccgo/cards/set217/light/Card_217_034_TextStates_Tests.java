package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 217_34 against the current card. */
public class Card_217_034_TextStates_Tests {
    @Test
    public void EndorAnakinsFuneralPyrePrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "217_34o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "217_34", "Printed", LocalDate.of(2021, 12, 21),
                null);
        assertEquals("Deploys only as a starting location. There Is Another does not cause [Reflections II] Luke to be lost. If you just chose I Have It on your [Skywalker] Epic Event, [download] Like My Father Before Me.", card.getLocationLightSideGameText());
        assertEquals("", card.getLocationDarkSideGameText());
        assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        assertTrue(card.hasIcon(Icon.SKYWALKER));
    }

    @Test
    public void EndorAnakinsFuneralPyrePrintedDeploysOnlyAsAStartingLocation() {
        for (String id : new String[]{"217_34o", "217_34"}) {
            var scn = started(cards("pyre", id), cards());
            scn.MoveCardsToHand(scn.GetLSCard("pyre"));
            stepTo(scn, LS, Phase.DEPLOY);
            assertEquals(id.equals("217_34"), scn.LSCardPlayAvailable(scn.GetLSCard("pyre")));
            scn = table(cards(), cards(), StartingSetup.LSStartingLocation(id), StartingSetup.DefaultDSGroundLocation);
            scn.StartGame();
            assertInZone(Zone.LOCATIONS, scn.GetLSStartingLocation());
        }
    }

    @Test
    public void EndorAnakinsFuneralPyrePrintedKeepsThereIsAnotherFromMakingReflectionsIILukeLost() {
        for (String id : new String[]{"217_34o", "217_34"}) {
            var scn = started(cards("pyre", id, "another", "209_15"), cards());
            scn.MoveLocationToTable(scn.GetLSCard("pyre"));
            scn.MoveCardsToSideOfTable(scn.GetLSCard("another"));
            assertEquals(id.equals("217_34o"), scn.game().getModifiersQuerying().hasGameTextModification(scn.gameState(), scn.GetLSCard("another"),
                    com.gempukku.swccgo.logic.modifiers.ModifyGameTextType.THERE_IS_ANOTHER__DOES_NOT_MAKE_REFII_LUKE_LOST));
        }
    }
}
