package com.gempukku.swccgo.cards.set227.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
            new HashMap<>() {{
                    put("obi", "1_21");
                    put("luke", "1_19");
                    put("rex", "200_3");
                    put("cruiser", "12_93");
                    put("xwing", "1_146");
            }},
            new HashMap<>() {{
                    put("arena", "227_10");
                    put("vader", "1_168");
                    put("tie", "1_304");
                    put("trooper", "1_194");
                    put("other", "1_290");
            }},
            10,
            10,
            StartingSetup.DefaultLSGroundLocation,
            new StartingSetup.StartingLocation("227_009"),
            StartingSetup.NoLSStartingInterrupts,
            StartingSetup.NoDSStartingInterrupts,
            StartingSetup.NoLSShields,
            StartingSetup.NoDSShields,
            VirtualTableScenario.Open
        );
    }

    @Test
    public void GeonosisSeparatistControlledStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("starting-location").getBlueprint();
        
        assertEquals("Geonosis", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("starting-location"), Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("starting-location"), Icon.LIGHT_FORCE));
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_27);
            add(Icon.EPISODE_I);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.SEPARATIST);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void GeonosisSeparatistControlledMayBeStartingLocationFrontSideUp() {
        //test1: Geonosis (Separatist Controlled) deploys as the starting location
        //test2: it starts front side up (not flipped)
        var scn = GetScenario();

        var system = scn.GetDSStartingLocation();

        scn.StartGame();

        assertEquals(Zone.LOCATIONS, system.getZone()); //test1
        assertEquals(Title.Geonosis, system.getTitle()); //test1
        assertTrue(system.getBlueprint().isFrontOfDoubleSidedCard()); //test2
        assertFalse(system.isFlipped()); //test2
    }

    @Test
    public void GeonosisSeparatistControlledIsConqueredByALightSideForceDrainAtAGeonosisSite() {
        var scn = GetScenario();
        //test1: a Dark Side Force drain there does not flip it
        //test2: a Light Side Force drain at a site of another planet does not flip it
        //test3: a Light Side Force drain at a Geonosis site does

        var geonosis = scn.GetDSStartingLocation();
        var arena = scn.GetDSCard("arena");
        var other = scn.GetDSCard("other");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(arena);
        scn.MoveLocationToTable(other);
        scn.MoveCardsToLocation(arena, trooper);
        scn.MoveCardsToLocation(other, luke);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(arena);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(geonosis.isFlipped()); //test1

        scn.MoveCardsToDSHand(trooper);
        scn.MoveCardsToLocation(arena, scn.GetLSCard("rex"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(other);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(geonosis.isFlipped()); //test2
        scn.DSPass();
        scn.LSForceDrainAt(arena);
        scn.PassAllResponses();
        assertTrue(geonosis.isFlipped()); //test3
    }

    @Test
    public void GeonosisSeparatistControlledIsConqueredWhenLightSideWinsABattleAtAGeonosisSite() {
        var scn = GetScenario();

        var geonosis = scn.GetDSStartingLocation();
        var arena = scn.GetDSCard("arena");

        scn.StartGame();
        scn.MoveLocationToTable(arena);
        scn.MoveCardsToLocation(arena, scn.GetLSCard("obi"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(arena);
        scn.PassAllResponses();
        assertFalse(geonosis.isFlipped());
        scn.SkipToDamageSegment(false);
        assertTrue(scn.LSWonBattle());
        assertTrue(geonosis.isFlipped());
    }

    @Test
    public void GeonosisSeparatistControlledGivesDarkSideABattleDestinyHereIfUnableToOtherwise() {
        var scn = GetScenario();
        //test1: a TIE fighter (ability 1) draws one battle destiny at Geonosis
        //test2: Light Side gets none

        var geonosis = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(geonosis, scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(geonosis);
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyCount()); //test1
        assertEquals(0, scn.GetLSBattleDestinyCount()); //test2
    }

    /** Light Side conquers Geonosis with a Force drain by Rex in its first control phase. */
    private void Conquer(VirtualTableScenario scn) {
        var arena = scn.GetDSCard("arena");
        scn.StartGame();
        scn.MoveLocationToTable(arena);
        scn.MoveCardsToLocation(arena, scn.GetLSCard("rex"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(arena);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.GetDSStartingLocation().isFlipped());
    }

    @Test
    public void GeonosisRepublicControlledStatsAndIconsAreCorrect() {
        var scn = GetScenario();
        var geonosis = scn.GetDSStartingLocation();
        Conquer(scn);
        scn.BlueprintIconCheck(geonosis.getBlueprint(), new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.CLONE_ARMY);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_27);
        }});
        assertEquals(2, scn.GetIconCount(geonosis, Icon.DARK_FORCE));
        assertEquals(2, scn.GetIconCount(geonosis, Icon.LIGHT_FORCE));
    }

    @Test
    public void GeonosisRepublicControlledAddsPowerToYourJediAndClonesWhileOccupiedWithARepublicStarship() {
        var scn = GetScenario();
        //test1: an X-wing at Geonosis is not enough
        //test2: with a Republic Cruiser, Rex and Obi-Wan are power +1 at the arena, Luke is not
        //test3: not at a site of another planet

        var geonosis = scn.GetDSStartingLocation();
        var arena = scn.GetDSCard("arena");
        var other = scn.GetDSCard("other");
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");
        var rex = scn.GetLSCard("rex");

        Conquer(scn);
        scn.MoveLocationToTable(other);
        scn.MoveCardsToLocation(arena, obi, luke);
        scn.MoveCardsToLocation(geonosis, scn.GetLSCard("xwing"));
        assertEquals(3, scn.GetPower(rex)); //test1
        assertEquals(5, scn.GetPower(obi)); //test1

        scn.MoveCardsToLocation(geonosis, scn.GetLSCard("cruiser"));
        assertEquals(4, scn.GetPower(rex)); //test2
        assertEquals(6, scn.GetPower(obi)); //test2
        assertEquals(3, scn.GetPower(luke)); //test2
        scn.MoveCardsToLocation(other, obi);
        assertEquals(5, scn.GetPower(obi)); //test3
    }

    @Test
    public void GeonosisRepublicControlledIsConqueredBackByADarkSideForceDrain() {
        var scn = GetScenario();
        var arena = scn.GetDSCard("arena");

        Conquer(scn);
        scn.MoveCardsToLSHand(scn.GetLSCard("rex"));
        scn.MoveCardsToLocation(arena, scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(arena);
        scn.PassAllResponses();
        assertFalse(scn.GetDSStartingLocation().isFlipped());
    }
}
