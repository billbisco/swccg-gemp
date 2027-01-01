package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_13_100_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("arena", "11_44");
                    put("race", "11_24");
                    put("anakin", "11_47");
                    put("didit", "11_25");
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("leia", "1_17");
                    put("dune", "1_130");
                }},
                new HashMap<>() {{
                    put("never", "13_100");
                    put("sebulba", "11_97");
                    put("vader", "1_168");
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
    public void YouveNeverWonARaceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("never").getBlueprint();

        assertEquals("You've Never Won A Race?", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side wins a Podrace (race total 25) in its move phase; returns the Force Dark Side loses. */
    private int ForceLostFromPodrace(VirtualTableScenario scn, boolean sebulbasPodracerOnTable) {
        var arena = scn.GetLSCard("arena");
        var race = scn.GetLSCard("race");
        var anakin = scn.GetLSCard("anakin");
        var never = scn.GetDSCard("never");
        var sebulba = scn.GetDSCard("sebulba");
        scn.MoveCardsToDSSideOfTable(never);
        scn.MoveLocationToTable(arena);
        scn.AttachCardsTo(arena, race, anakin);
        if (sebulbasPodracerOnTable) {
            scn.AttachCardsTo(arena, sebulba);
        }
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(race, "Initiate a Podrace");
        scn.PassAllResponses();
        for (int destiny = 3; destiny <= 7; destiny++) {
            var card = scn.GetLSDestiny(destiny);
            scn.StackCardsOn(anakin, card);
            card.setRaceDestinyForPlayer(scn.LS);
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.PassBattleActions();
        scn.PassAllResponses();
        int reserve = scn.GetDSReserveDeckCount();
        scn.DSPayRemainingForceLossFromReserveDeck();
        return reserve - scn.GetDSReserveDeckCount();
    }

    @Test
    public void YouveNeverWonARaceForceLossFromPodraceIsReducedByEachBattlegroundYouOccupy() {
        var scn = GetScenario();
        //you occupy two battlegrounds
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.MoveCardsToLocation(lsLocation, scn.GetDSFiller(1));
        assertEquals(6 - 2, ForceLostFromPodrace(scn, true));
    }

    @Test
    public void YouveNeverWonARaceForceLossFromPodraceIsNotReducedWithoutSebulbasPodracer() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, vader);
        scn.MoveCardsToLocation(lsLocation, scn.GetDSFiller(1));
        assertEquals(6, ForceLostFromPodrace(scn, false));
    }

    @Test
    public void YouveNeverWonARaceSuspendsIDidItUnlessOpponentOccupiesThreeBattlegrounds() {
        var scn = GetScenario();
        //test1: two battlegrounds: suspended
        //test2: three: not
        var didit = scn.GetLSCard("didit");
        var luke = scn.GetLSCard("luke");
        var obi = scn.GetLSCard("obi");
        var leia = scn.GetLSCard("leia");
        var dune = scn.GetLSCard("dune");
        var never = scn.GetDSCard("never");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(dune);
        scn.MoveCardsToLSSideOfTable(didit);
        scn.MoveCardsToDSSideOfTable(never);
        scn.MoveCardsToLocation(dsLocation, luke);
        scn.MoveCardsToLocation(dune, obi);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(didit.isSuspended()); //test1
        scn.MoveCardsToLocation(lsLocation, leia);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(didit.isSuspended()); //test2
    }
}
