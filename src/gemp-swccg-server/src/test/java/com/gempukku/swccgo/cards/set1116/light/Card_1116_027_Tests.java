package com.gempukku.swccgo.cards.set1116.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1116_027_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("corellia", "1116_27"),
                        Map.entry("alderaan", "1_121"),
                        Map.entry("dantooine", "1_122"),
                        Map.entry("falcon", "1_143"),
                        Map.entry("ywing", "1_147"),
                        Map.entry("han", "1_11"),
                        Map.entry("luke", "1_19"),
                        Map.entry("pilot", "1_27"))),
                new HashMap<>(Map.ofEntries(
                        Map.entry("kashyyyk", "2_146"),
                        Map.entry("conquest", "1114_23"),
                        Map.entry("corellian", "1_174"))),
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario Started() {
        var scn = GetScenario();
        scn.StartGame();
        for (String system : List.of("corellia", "alderaan", "dantooine")) scn.MoveLocationToTable(scn.GetLSCard(system));
        scn.MoveLocationToTable(scn.GetDSCard("kashyyyk"));
        return scn;
    }

    @Test
    public void CorelliaStatsIconsAndGameTextAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("corellia").getBlueprint();
        assertEquals(Title.Corellia, card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getParsec());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals("Once per turn, if you occupy with a Corellian, may activate 1 Force.", card.getLocationLightSideGameText());
        assertEquals("Your starships are hyperspeed +1 when moving from here.", card.getLocationDarkSideGameText());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("corellia")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("corellia")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.LOCATION)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.LIGHT_FORCE, Icon.DARK_FORCE, Icon.PLANET, Icon.A_NEW_HOPE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void CorelliaLightSideActivatesOneForceOncePerTurnWhileOccupyingWithACorellian() {
        var scn = Started();
        var corellia = scn.GetLSCard("corellia");
        scn.MoveCardsToLocation(corellia, scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSUseCardAction(corellia, "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetLSForcePileCount());
        assertEquals(reserve - 1, scn.GetLSReserveDeckCount());
        assertTrue(scn.AwaitingDSControlPhaseActions());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(corellia, "Activate 1 Force"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(corellia, "Activate 1 Force"));
    }

    @Test
    public void CorelliaLightSideMayActivateWhileContested() {
        var scn = Started();
        var corellia = scn.GetLSCard("corellia");
        scn.MoveCardsToLocation(corellia, scn.GetLSCard("falcon"), scn.GetDSCard("conquest"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(corellia, "Activate 1 Force"));
    }

    @Test
    public void CorelliaLightSideCannotActivateWhileOccupyingWithoutACorellian() {
        var scn = Started();
        var corellia = scn.GetLSCard("corellia");
        scn.MoveCardsToLocation(corellia, scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(corellia, "Activate 1 Force"));
    }

    @Test
    public void CorelliaLightSideDoesNotCountOpponentsCorellian() {
        var scn = Started();
        var corellia = scn.GetLSCard("corellia");
        scn.MoveCardsToLocation(corellia, scn.GetLSCard("falcon"), scn.GetDSCard("conquest"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.BoardAsPassenger(scn.GetDSCard("conquest"), scn.GetDSCard("corellian"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(corellia, "Activate 1 Force"));
    }

    @Test
    public void CorelliaDarkSideStarshipGainsOneHyperspeedWhenMovingFromHere() {
        var scn = Started();
        var conquest = scn.GetDSCard("conquest");
        var dantooine = scn.GetLSCard("dantooine");
        scn.MoveCardsToLocation(scn.GetLSCard("corellia"), conquest);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSUseCardAction(conquest, "hyperspeed");
        // hyperspeed 3: Dantooine is 4 parsecs away, Kashyyyk 5
        assertTrue(scn.DSHasCardChoiceAvailable(dantooine));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("kashyyyk")));
        scn.DSChooseCard(dantooine);
        scn.PassAllResponses();
        assertAtLocation(dantooine, conquest);
    }

    @Test
    public void CorelliaDarkSideStarshipGainsNothingWhenMovingFromAnotherSystem() {
        var scn = Started();
        var conquest = scn.GetDSCard("conquest");
        scn.MoveCardsToLocation(scn.GetLSCard("alderaan"), conquest);
        scn.SkipToDSTurn(Phase.MOVE);
        scn.DSUseCardAction(conquest, "hyperspeed");
        // hyperspeed 3: Dantooine is 3 parsecs away, Kashyyyk 4
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSCard("dantooine")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("kashyyyk")));
    }

    @Test
    public void CorelliaDarkSideTextDoesNotHelpLightSideStarships() {
        var scn = Started();
        var ywing = scn.GetLSCard("ywing");
        scn.MoveCardsToLocation(scn.GetLSCard("corellia"), ywing);
        scn.BoardAsPilot(ywing, scn.GetLSCard("pilot"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(ywing, "hyperspeed");
        // hyperspeed 4: Dantooine is 4 parsecs away, Kashyyyk 5
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("dantooine")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("kashyyyk")));
    }
}
