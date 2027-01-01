package com.gempukku.swccgo.cards.set217.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee texts of 217_23 against the current card. */
public class Card_217_023_TextStates_Tests {
    @Test
    public void TragedyOfPlagueisPrintedTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "217_23o"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "217_23", "Printed", LocalDate.of(2021, 12, 21),
                "Deploy on table. While Sidious alone, Jedi with him are power and defense value -1. If Revenge Of The Sith on table, your Sidious may be targeted by Force Lightning. Once per game, if Sidious with a Dark Jedi, may retrieve a character into hand. [Immune to Alter.]");
        assertEquals(4, card.getDestiny(), 0.01);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintIconCheck(card, List.of(Icon.EFFECT, Icon.EPISODE_I, Icon.VIRTUAL_SET_17));
    }

    @Test
    public void TragedyOfPlagueisFirstErrataTextStateInfoAndStats() {
        var scn = unstarted(cards(), cards("card", "217_23o1"));
        var card = scn.GetDSCard("card").getBlueprint();
        assertTextState(card, "217_23", "PC-E1", LocalDate.of(2022, 4, 21),
                "Deploy on table. If Revenge Of The Sith on table, your Sidious may be targeted by Force Lightning and opponent's Objective gains [Theed Palace]. Once per game, if Sidious with a Dark Jedi, may retrieve a character into hand. [Immune to Alter.]");
        assertEquals(4, card.getDestiny(), 0.01);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    private static VirtualTableScenario game(String id, boolean revenge, StartingSetup light) {
        var scn = table(cards("luke", "1_19", "jedi", "1_21", "rebel", "1_28"), cards("tragedy", id, "revenge", "217_20", "lord", "208_35", "storm", "1_194"),
                light, StartingSetup.DefaultDSGroundLocation);
        scn.MoveOutOfPlay(scn.GetDSCard("revenge"));
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("tragedy"));
        if (revenge)
            scn.MoveCardsToSideOfTable(scn.GetDSCard("revenge"));
        return scn;
    }

    @Test
    public void TragedyOfPlagueisPrintedWeakensJediWithSidiousWhileHeIsAlone() {
        for (String id : new String[]{"217_23o", "217_23o1", "217_23"}) {
            var scn = game(id, false, StartingSetup.DefaultLSGroundLocation);
            var jedi = scn.GetLSCard("jedi");
            int minus = id.equals("217_23o") ? 1 : 0;
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("lord"), jedi, scn.GetLSCard("rebel"));
            assertEquals(5 - minus, scn.GetPower(jedi));
            assertEquals(6 - minus, scn.GetDefense(jedi));
            assertEquals(1, scn.GetPower(scn.GetLSCard("rebel")));
            // Not alone
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"));
            assertEquals(5, scn.GetPower(jedi));
        }
    }

    /** Lord Sidious is not alone: may he use "If alone (or a [Theed Palace] objective on table)"? */
    private static boolean mayExclude(String id, boolean revenge, boolean objective) {
        var scn = game(id, revenge, objective ? StartingSetup.RescueThePrincessVObjective : StartingSetup.DefaultLSGroundLocation);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("lord"), scn.GetDSCard("storm"), scn.GetLSCard("luke"));
        battle(scn, LS, scn.GetDSStartingLocation());
        return offeredUntil(scn, DS, scn.GetDSCard("lord"), "Exclude", () -> scn.AwaitingLSWeaponsSegmentActions() || scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void TragedyOfPlagueisFirstErrataGivesOpponentsObjectiveTheTheedPalaceIcon() {
        assertTrue(mayExclude("217_23o1", true, true));
        assertFalse(mayExclude("217_23o1", true, false));
        assertFalse(mayExclude("217_23o1", false, true));
        assertFalse(mayExclude("217_23o", true, true));
        assertTrue(mayExclude("217_23", true, false));
    }
}
