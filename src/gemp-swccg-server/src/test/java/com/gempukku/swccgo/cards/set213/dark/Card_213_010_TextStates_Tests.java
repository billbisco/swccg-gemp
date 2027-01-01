package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 213_10 against the current card. */
public class Card_213_010_TextStates_Tests {
    @Test
    public void MaulPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "213_10o"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "213_10", "Printed", LocalDate.of(2020, 11, 9),
                "Never deploys to a battleground. Opponent may not cancel your destiny draws. Once per turn, may add 1 to a just drawn battle or weapon destiny. Once per turn, may subtract 1 from a just drawn battle or weapon destiny. Immune to attrition < 5.");
        assertEquals(0.5, card.getDestiny(), 0.01);
        assertEquals(4, card.getDeployCost(), 0.01);
        assertEquals(4, card.getPower(), 0.01);
        assertEquals(6, card.getAbility(), 0.01);
        assertEquals(8, card.getForfeit(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.SITH, Icon.WARRIOR, Icon.VIRTUAL_SET_13));
    }

    /** Dark Side battles with Maul and draws one battle destiny, to the point where it was just drawn. */
    private static VirtualTableScenario destinyJustDrawn(String maul) {
        var scn = started(cards("moments", "204_23", "trooper", "1_28"), cards("maul", maul));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"), scn.GetLSCard("trooper"));
        scn.MoveCardsToHand(scn.GetLSCard("moments"));
        battle(scn, DS, scn.GetDSStartingLocation());
        for (int i = 0; i < 30 && !scn.DSDecisionAvailable("battle destiny?"); i++)
            step(scn);
        scn.PrepareDSDestiny(3);
        scn.DSChooseYes();
        return scn;
    }

    @Test
    public void MaulPrintedMayAddOneAndAlsoSubtractOneInTheSameTurn() {
        for (String id : new String[]{"213_10o", "213_10"}) {
            var scn = destinyJustDrawn(id);
            passUntil(scn, DS, scn.GetDSCard("maul"), "Add 1");
            assertTrue(offered(scn, DS, scn.GetDSCard("maul"), "Subtract 1"));
            scn.DSUseCardAction(scn.GetDSCard("maul"), "Add 1");
            assertEquals(id.equals("213_10o"), offeredUntil(scn, DS, scn.GetDSCard("maul"), "Subtract 1", () -> battleDecided(scn)));
        }
    }

    @Test
    public void MaulPrintedKeepsOpponentFromCancelingYourDestinyDraws() {
        for (String id : new String[]{"213_10o", "213_10"}) {
            var scn = destinyJustDrawn(id);
            assertEquals(id.equals("213_10"), offeredUntil(scn, LS, scn.GetLSCard("moments"), "re-draw", () -> battleDecided(scn)));
        }
    }

    @Test
    public void MaulPrintedModifiesAnyWeaponDestiny() {
        for (String id : new String[]{"213_10o", "213_10"}) {
            // Vader's Lightsaber is not a blaster
            var scn = started(cards("trooper", "1_28"), cards("maul", id, "vader", "1_168", "saber", "1_324"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
            battle(scn, DS, scn.GetDSStartingLocation());
            passUntil(scn, DS, scn.GetDSCard("saber"), "Fire");
            scn.PrepareDSDestiny(3);
            scn.PrepareDSDestiny(3);
            scn.DSUseCardAction(scn.GetDSCard("saber"), "Fire");
            scn.DSChooseCard(scn.GetLSCard("trooper"));
            assertEquals(id.equals("213_10o"), offeredUntil(scn, DS, scn.GetDSCard("maul"), "Add 1",
                    () -> scn.AwaitingLSWeaponsSegmentActions() || scn.AwaitingDSWeaponsSegmentActions()));
        }
    }
}
