package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 216_16 against the current card. */
public class Card_216_016_TextStates_Tests {
    @Test
    public void ScarifCommandCenterPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "216_16o"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "216_16", "Printed", LocalDate.of(2021, 9, 3),
                null);
        assertEquals("If Shield Gate on table, opponent's Force drains here are +1.", card.getLocationLightSideGameText());
        assertEquals("If an Imperial leader here, add one destiny to your [Set 9] Epic Event total targeting a Scarif site.", card.getLocationDarkSideGameText());
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertTrue(card.hasIcon(Icon.SCOMP_LINK));
    }

    private static VirtualTableScenario game(String id) {
        var scn = started(cards(), cards("center", id, "gate", "216_18", "scarif", "216_13", "krennic", "209_36", "trooper", "1_194", "ignition", "209_45"));
        scn.MoveLocationToTable(scn.GetDSCard("scarif"));
        scn.MoveLocationToTable(scn.GetDSCard("center"));
        return scn;
    }

    @Test
    public void ScarifCommandCenterPrintedDoesNotDownloadKrennic() {
        for (String id : new String[]{"216_16o", "216_16"}) {
            var scn = game(id);
            stepTo(scn, DS, Phase.DEPLOY);
            assertEquals(id.equals("216_16"), scn.DSCardActionAvailable(scn.GetDSCard("center"), "Deploy Krennic"));
        }
    }

    @Test
    public void ScarifCommandCenterPrintedAddsOneToDarkForceDrainsWithShieldGate() {
        for (boolean gate : new boolean[]{false, true}) {
            var scn = game("216_16o");
            if (gate)
                scn.AttachCardsTo(scn.GetDSCard("scarif"), scn.GetDSCard("gate"));
            scn.MoveCardsToLocation(scn.GetDSCard("center"), scn.GetDSCard("trooper"));
            stepTo(scn, DS, Phase.CONTROL);
            assertEquals(gate ? 2 : 1, drain(scn, DS, scn.GetDSCard("center")));
        }
    }

    @Test
    public void ScarifCommandCenterPrintedAddsADestinyToCommencePrimaryIgnitionWithAnImperialLeader() {
        for (String character : new String[]{"trooper", "krennic"}) {
            var scn = game("216_16o");
            scn.MoveCardsToSideOfTable(scn.GetDSCard("ignition"));
            scn.MoveCardsToLocation(scn.GetDSCard("center"), scn.GetDSCard(character));
            assertEquals(character.equals("krennic"), scn.game().getModifiersQuerying().hasGameTextModification(scn.gameState(), scn.GetDSCard("ignition"),
                    com.gempukku.swccgo.logic.modifiers.ModifyGameTextType.COMMENCE_PRIMARY_IGNITION__ADDS_A_DESTINY_TO_TOTAL));
        }
    }
}
