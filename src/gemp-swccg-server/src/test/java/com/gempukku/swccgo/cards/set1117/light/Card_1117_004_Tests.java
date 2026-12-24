package com.gempukku.swccgo.cards.set1117.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.*;

public class Card_1117_004_Tests {
    private static final String TAKE = "Take Speak With The Jedi Council into hand";

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("archives", "1117_4"); put("council", "12_76"); put("dock", "12_74");
            put("nightclub", "1116_30"); put("meditation", "216_25"); put("speak", "12_69"); put("other", "1_19");
        }}, new HashMap<>() {{
            put("trooper", "1_194");
        }}, 25, 25, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void CoruscantJediArchivesStatsAndIconsAreCorrect() {
        var scn = scenario(); var bp = scn.GetLSCard("archives").getBlueprint();
        assertEquals("Coruscant: Jedi Archives", bp.getTitle()); assertTrue(bp.hasVirtualSuffix());
        assertEquals(Title.Coruscant, bp.getSystemName()); assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_17, bp.getExpansionSet()); assertEquals(CardSubtype.SITE, bp.getCardSubtype());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>(List.of(CardType.LOCATION)));
        scn.BlueprintIconCheck(bp, new ArrayList<>(List.of(Icon.LIGHT_FORCE, Icon.INTERIOR_SITE,
                Icon.PLANET, Icon.EPISODE_I, Icon.SPECIAL_EDITION)));
        scn.BlueprintKeywordCheck(bp, new ArrayList<>());
        assertEquals(1, bp.getIconCount(Icon.LIGHT_FORCE)); assertEquals(0, bp.getIconCount(Icon.DARK_FORCE));
    }

    private VirtualTableScenario searchSetup(boolean council, boolean darkTurn) {
        var scn = scenario(); scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("archives")); scn.MoveLocationToTable(scn.GetLSCard("dock"));
        if (council) scn.MoveLocationToTable(scn.GetLSCard("council"));
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("speak"), scn.GetLSCard("other"));
        if (darkTurn) scn.SkipToDSTurn(Phase.CONTROL); else scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("speak"), scn.GetLSCard("other"));
        return scn;
    }

    private boolean searchAvailable(VirtualTableScenario scn, String player) {
        return player.equals(scn.LS) ? scn.LSCardActionAvailable(scn.GetLSCard("archives"), TAKE)
                : scn.DSCardActionAvailable(scn.GetLSCard("archives"), TAKE);
    }

    private void takeSpeak(VirtualTableScenario scn) {
        var speak = scn.GetLSCard("speak"); var other = scn.GetLSCard("other");
        int reserve = scn.GetLSReserveDeckCount();
        assertTrue(searchAvailable(scn, scn.LS));
        scn.LSUseCardAction(scn.GetLSCard("archives"), TAKE); scn.PassAllResponses();
        var options = scn.LSGetADParamAsList("blueprintId");
        int correct = options.indexOf(speak.getBlueprintId(true));
        int incorrect = options.indexOf(other.getBlueprintId(true));
        assertTrue(correct >= 0 && incorrect >= 0);
        assertEquals("true", scn.LSGetADParam("selectable")[correct]);
        assertEquals("false", scn.LSGetADParam("selectable")[incorrect]);
        scn.LSChooseCard(speak); scn.PassAllResponses();
        assertTrue(scn.GetLSHand().contains(speak));
        assertTrue(scn.GetLSReserveDeck().contains(other));
        assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
    }

    @Test
    public void CoruscantJediArchivesTakesSpeakWithTheJediCouncilIntoHandAndReshuffles() {
        var scn = searchSetup(true, false); var reveal = scn.GetLSCard("other");
        scn.gameState().markCardsRevealedFromPile(List.of(reveal));
        assertTrue(scn.gameState().isCardRevealedFromPile(reveal));
        takeSpeak(scn);
        assertFalse(scn.gameState().isCardRevealedFromPile(reveal));
    }

    @Test
    public void CoruscantJediArchivesCannotSearchWithOnlyAnotherCoruscantSiteOnTable() {
        var scn = searchSetup(false, false); assertFalse(searchAvailable(scn, scn.LS));
        assertTrue(scn.GetLSReserveDeck().contains(scn.GetLSCard("speak")));
    }

    @Test
    public void CoruscantJediArchivesLightAbilityRemainsLightDuringDarkControl() {
        var scn = searchSetup(true, true); assertFalse(searchAvailable(scn, scn.DS));
        scn.DSPass(); takeSpeak(scn);
    }

    @Test
    public void CoruscantJediArchivesSearchDoesNotResetOnLaterTurn() {
        var scn = searchSetup(true, false); takeSpeak(scn);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("speak"));
        assertFalse(searchAvailable(scn, scn.LS));
    }

    private LocationPlacement rightOf(PhysicalCardImpl card) {
        return new LocationPlacement(Title.Coruscant, null, null, card, LocationPlacementDirection.RIGHT_OF);
    }

    private boolean adjacent(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().isAdjacentSites(scn.gameState(), scn.GetLSCard("archives"), scn.GetLSCard("council"));
    }

    private List<LocationPlacement> placements(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.gameState().getLocationPlacement(scn.game(), card, null, null);
    }

    private void deployNextTo(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl nextTo) {
        scn.MoveCardsToHand(card); scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(card);
        scn.LSExpectDecision("Choose a location to deploy");
        scn.LSChooseCard(nextTo);
    }

    private void checkSecondSite(boolean archiveSecond) {
        var scn = scenario(); scn.StartGame(); var archives = scn.GetLSCard("archives"); var council = scn.GetLSCard("council");
        var first = archiveSecond ? council : archives;
        var second = archiveSecond ? archives : council;
        var middle = scn.GetLSCard("meditation"); var far = scn.GetLSCard("nightclub");
        scn.MoveLocationToTable(first); scn.MoveLocationToTable(middle, rightOf(first));
        scn.MoveLocationToTable(far, rightOf(middle));
        var modifiers = scn.game().getModifiersQuerying();
        assertTrue(modifiers.isAdjacentSites(scn.gameState(), first, middle));
        assertTrue(modifiers.isAdjacentSites(scn.gameState(), middle, far));
        assertFalse(modifiers.isAdjacentSites(scn.gameState(), first, far));
        scn.MoveCardsToHand(second);
        assertTrue(placements(scn, second).stream().noneMatch(p -> p.getOtherCard() == far));
        deployNextTo(scn, second, first);
        scn.LSChooseOption("Left"); scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, second.getZone()); assertTrue(adjacent(scn));
    }

    @Test
    public void CoruscantJediArchivesMustDeployAdjacentToCouncilChamber() { checkSecondSite(true); }

    @Test
    public void CoruscantJediArchivesForcesCouncilChamberToDeployAdjacentToIt() { checkSecondSite(false); }

    @Test
    public void CoruscantJediArchivesCannotBeSeparatedByThirdSiteButOutsideDeploymentIsLegal() {
        var scn = scenario(); scn.StartGame(); var archives = scn.GetLSCard("archives"); var council = scn.GetLSCard("council");
        var dock = scn.GetLSCard("dock"); scn.MoveLocationToTable(archives); scn.MoveLocationToTable(council, rightOf(archives));
        assertTrue(adjacent(scn));
        var choices = placements(scn, dock);
        assertFalse(choices.stream().anyMatch(p -> p.getOtherCard() == archives && p.getDirection().isRightOf()));
        assertFalse(choices.stream().anyMatch(p -> p.getOtherCard() == council && p.getDirection().isLeftOf()));
        assertTrue(choices.stream().anyMatch(p -> p.getOtherCard() == archives && p.getDirection().isLeftOf()));
        deployNextTo(scn, dock, archives); scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, dock.getZone()); assertTrue(adjacent(scn));
    }

    @Test
    public void CoruscantJediArchivesCanDeployWithoutCouncilChamber() {
        var scn = scenario(); scn.StartGame(); var dock = scn.GetLSCard("dock"); scn.MoveLocationToTable(dock);
        var archives = scn.GetLSCard("archives");
        scn.MoveCardsToHand(archives); scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(archives);
        scn.LSExpectDecision("On which side");
        scn.LSChooseOption("Left"); scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, archives.getZone());
        assertNotEquals(Zone.LOCATIONS, scn.GetLSCard("council").getZone());
    }

    private void checkDarkDrain(boolean atArchives, int expected) {
        var scn = scenario(); scn.StartGame(); var archives = scn.GetLSCard("archives"); var dock = scn.GetLSCard("dock");
        scn.MoveLocationToTable(archives); scn.MoveLocationToTable(dock);
        var location = atArchives ? archives : dock;
        scn.MoveCardsToLocation(location, scn.GetDSCard("trooper"));
        scn.SkipToDSTurn(Phase.CONTROL);
        int life = scn.GetLSLifeForceRemaining();
        assertTrue(scn.DSForceDrainAvailable(location)); scn.DSForceDrainAt(location); scn.PassForceDrainStartResponses();
        assertEquals(expected, scn.GetForceDrainTotal());
        for (int i = 0; i < expected; i++) {
            assertTrue(scn.LSAnyDecisionsAvailable()); scn.LSChooseCard(scn.GetTopOfLSReserveDeck()); scn.PassAllResponses();
        }
        assertEquals(life - expected, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void CoruscantJediArchivesAddsOneToDarkForceDrainHereWithoutCouncilChamber() { checkDarkDrain(true, 2); }

    @Test
    public void CoruscantJediArchivesDoesNotAddToDarkForceDrainAtOtherCoruscantSite() { checkDarkDrain(false, 1); }

    @Test
    public void CoruscantJediArchivesDoesNotIncreaseLightDrainAmount() {
        var scn = scenario(); scn.StartGame(); var archives = scn.GetLSCard("archives");
        scn.MoveLocationToTable(archives); scn.MoveCardsToLocation(archives, scn.GetLSCard("other"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(0, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), archives, scn.LS), scn.epsilon);
    }
}
