package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_137_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("command", "9_137");
                    put("motti", "1_164");
                    put("tagge", "1_178");
                    put("vader", "1_168");
                    put("destroyer", "2_155");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ImperialCommandStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("command").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ImperialCommandTakesOneAdmiralOrGeneralIntoHandFromReserveDeck() {
        var scn = GetScenario();
        //test1: only the admiral and the general in the deck may be chosen
        var command = scn.GetDSCard("command");
        var motti = scn.GetDSCard("motti");
        var tagge = scn.GetDSCard("tagge");

        scn.StartGame();
        scn.MoveCardsToDSHand(command);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(motti, tagge);
        scn.DSPlayCard(command, "Take card into hand");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoicesAvailable(motti, tagge)); //test1
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(motti);
        scn.PassAllResponses();
        assertInHand(motti);
        assertInZone(Zone.USED_PILE, command);
    }

    /** Dark Side battles Luke at a site with Vader and the officer. */
    private void DSBattlesAtSite(VirtualTableScenario scn, PhysicalCardImpl officer) {
        var luke = scn.GetLSCard("luke");
        var command = scn.GetDSCard("command");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(command);
        scn.MoveCardsToLocation(site, luke, vader, officer);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
    }

    @Test
    public void ImperialCommandAddsOneBattleDestinyWithYourGeneralInBattleAtASite() {
        var scn = GetScenario();
        var command = scn.GetDSCard("command");
        var tagge = scn.GetDSCard("tagge");

        scn.StartGame();
        DSBattlesAtSite(scn, tagge);
        int draws = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(command, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetDSBattleDestinyCount());
        assertTrue(scn.GetLSBattleDestinyLimit() > 1);
    }

    @Test
    public void ImperialCommandLimitsOpponentToOneBattleDestinyWithYourGeneralInBattleAtASite() {
        var scn = GetScenario();
        var command = scn.GetDSCard("command");
        var tagge = scn.GetDSCard("tagge");

        scn.StartGame();
        DSBattlesAtSite(scn, tagge);
        int draws = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(command, "Limit opponent");
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSBattleDestinyLimit());
        assertEquals(draws, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void ImperialCommandDoesNothingWithOnlyAnAdmiralInBattleAtASite() {
        var scn = GetScenario();
        var command = scn.GetDSCard("command");
        var motti = scn.GetDSCard("motti");

        scn.StartGame();
        DSBattlesAtSite(scn, motti);
        assertFalse(scn.DSCardPlayAvailable(command, "battle destiny"));
        assertFalse(scn.DSCardPlayAvailable(command, "Limit opponent"));
    }

    /** Dark Side battles an X-wing with the officer aboard a Star Destroyer. */
    private void DSBattlesAtSystem(VirtualTableScenario scn, PhysicalCardImpl officer) {
        var xwing = scn.GetLSCard("xwing");
        var yavin = scn.GetLSCard("yavin");
        var command = scn.GetDSCard("command");
        var destroyer = scn.GetDSCard("destroyer");
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToDSHand(command);
        scn.MoveCardsToLocation(yavin, xwing, destroyer);
        scn.BoardAsPassenger(destroyer, officer);
        scn.DSStartBattleAndSkipToWeaponsSegment(yavin);
    }

    @Test
    public void ImperialCommandAddsBattleDestinyOrLimitsOpponentWithYourAdmiralInBattleAtASystem() {
        var scn = GetScenario();
        var command = scn.GetDSCard("command");
        var motti = scn.GetDSCard("motti");

        scn.StartGame();
        DSBattlesAtSystem(scn, motti);
        assertTrue(scn.DSCardPlayAvailable(command, "Limit opponent"));
        int draws = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(command, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void ImperialCommandDoesNothingWithOnlyAGeneralInBattleAtASystem() {
        var scn = GetScenario();
        var command = scn.GetDSCard("command");
        var tagge = scn.GetDSCard("tagge");

        scn.StartGame();
        DSBattlesAtSystem(scn, tagge);
        assertFalse(scn.DSCardPlayAvailable(command, "battle destiny"));
        assertFalse(scn.DSCardPlayAvailable(command, "Limit opponent"));
    }
}
