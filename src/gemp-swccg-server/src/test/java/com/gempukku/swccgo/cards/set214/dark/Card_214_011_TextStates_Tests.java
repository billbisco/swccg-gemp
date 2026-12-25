package com.gempukku.swccgo.cards.set214.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 214_11 against the current card. */
public class Card_214_011_TextStates_Tests {
    @Test
    public void TheDeadSpeakPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "214_11o"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "214_11", "Printed", LocalDate.of(2021, 3, 18),
                "If I Will Finish What You Started on table, deploy on table. May [download] Sith Throne. While [Episode VII] Emperor on Exegol, attrition against opponent is +2 at same location as Kylo, Pryde, or Rey. Your [Episode I] characters are lost. [Immune to Alter.]");
        assertEquals(4, card.getDestiny(), 0.01);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintIconCheck(card, List.of(Icon.EFFECT, Icon.EPISODE_VII, Icon.VIRTUAL_SET_14));
    }

    private static VirtualTableScenario onTable(String effect) {
        var scn = started(cards("rebel", "1_28", "finn", "204_6", "luke", "1_19"), cards("speak", effect, "finish", "208_40", "throne", "214_4", "palpatine", "214_8",
                "pryde", "212_6", "stormtrooper", "204_40", "aurra", "11_51", "kijimi", "214_6"));
        scn.MoveCardsToSideOfTable(scn.GetDSCard("finish"), scn.GetDSCard("speak"));
        return scn;
    }

    @Test
    public void TheDeadSpeakPrintedDeploysOnlyWithIWillFinishWhatYouStarted() {
        for (boolean finish : new boolean[]{false, true}) {
            var scn = started(cards(), cards("speak", "214_11o", "finish", "208_40"));
            if (finish)
                scn.MoveCardsToSideOfTable(scn.GetDSCard("finish"));
            scn.MoveCardsToHand(scn.GetDSCard("speak"));
            stepTo(scn, DS, Phase.DEPLOY);
            assertEquals(finish, scn.DSCardPlayAvailable(scn.GetDSCard("speak")));
        }
    }

    @Test
    public void TheDeadSpeakPrintedDeploysSithThrone() {
        var scn = onTable("214_11o");
        var throne = scn.GetDSCard("throne");
        stepTo(scn, DS, Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(throne, scn.GetDSCard("kijimi"));
        scn.DSUseCardAction(scn.GetDSCard("speak"), "Sith Throne");
        for (int i = 0; i < 20 && !mayChoose(scn, DS, throne); i++)
            step(scn);
        assertFalse(mayChoose(scn, DS, scn.GetDSCard("kijimi")));
        scn.DSChooseCard(throne);
        settle(scn);
        assertInZone(Zone.LOCATIONS, throne);
        // The current text downloads a battleground system instead
        scn = onTable("214_11");
        stepTo(scn, DS, Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("speak"), "Sith Throne"));
    }

    @Test
    public void TheDeadSpeakPrintedMakesYourEpisodeICharactersLost() {
        for (String id : new String[]{"214_11o", "214_11"}) {
            var scn = onTable(id);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aurra"), scn.GetDSCard("stormtrooper"));
            stepTo(scn, LS, Phase.CONTROL);
            if (id.equals("214_11o")) assertInZone(Zone.LOST_PILE, scn.GetDSCard("aurra"));
            else assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aurra"));
            assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"));
        }
    }

    private static int attritionAgainstLightWithPryde(String id) {
        var scn = onTable(id);
        scn.MoveLocationToTable(scn.GetDSCard("throne"));
        scn.MoveCardsToLocation(scn.GetDSCard("throne"), scn.GetDSCard("palpatine"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("pryde"), scn.GetDSCard("stormtrooper"), scn.GetLSCard("luke"), scn.GetLSCard("rebel"));
        battle(scn, DS, scn.GetDSStartingLocation());
        for (int i = 0; i < 40 && !scn.DSDecisionAvailable("battle destiny?"); i++)
            step(scn);
        scn.PrepareDSDestiny(2);
        for (int i = 0; i < 40 && !scn.IsReachedDamageSegment(); i++)
            step(scn);
        return scn.GetUnpaidLSAttrition();
    }

    @Test
    public void TheDeadSpeakPrintedAddsTwoToAttritionWithPryde() {
        assertEquals(attritionAgainstLightWithPryde("214_11") + 2, attritionAgainstLightWithPryde("214_11o"));
    }
}
