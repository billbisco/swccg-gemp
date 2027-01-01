package com.gempukku.swccgo.cards.set1113.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1113_009_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(Map.ofEntries(
                        Map.entry("outpost", "1113_9"),
                        Map.entry("forest", "7_121"),
                        Map.entry("city", "7_125"),
                        Map.entry("kiffex", "6_83"),
                        Map.entry("bothawui", "7_110"),
                        Map.entry("dantooine", "1_122"),
                        Map.entry("bespin", "5_76"),
                        Map.entry("coruscant", "7_116"),
                        Map.entry("hoth", "3_55"),
                        Map.entry("kessel", "1_126"),
                        Map.entry("tatooine", "1_127"),
                        Map.entry("matching", "7_26"),
                        Map.entry("other", "7_6"),
                        Map.entry("scout", "8_4"),
                        Map.entry("luke", "1_19"),
                        Map.entry("jedi", "9_24"))),
                new HashMap<>(Map.ofEntries(
                        Map.entry("noEscape", "112_16"),
                        Map.entry("darkScout", "8_102"),
                        Map.entry("darkOperative", "7_185"))),
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario OnKiffex() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kiffex"));
        scn.MoveLocationToTable(scn.GetLSCard("bothawui"));
        place(scn, "outpost", Title.Kiffex);
        place(scn, "forest", Title.Kiffex);
        place(scn, "city", Title.Bothawui);
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("outpost"), scn.GetLSCard("forest")));
        return scn;
    }

    private void place(VirtualTableScenario scn, String key, String system) {
        var site = scn.GetLSCard(key);
        scn.MoveLocationToTable(site, scn.gameState().getLocationPlacement(scn.game(), site, system, null).getFirst());
    }

    @Test
    public void OutpostStatsIconsAndGameTextAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("outpost").getBlueprint();
        assertEquals("Outpost", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_13, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals("May not deploy to Bespin, Coruscant, Hoth, Kessel or Tatooine. Non-Jedi scouts are landspeed +1 when moving from here.", card.getLocationLightSideGameText());
        assertEquals("Unless opponent's matching operative at same or adjacent site, those sites are immune to No Escape.", card.getLocationDarkSideGameText());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("outpost")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("outpost")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.LOCATION)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.LIGHT_FORCE, Icon.DARK_FORCE, Icon.PLANET, Icon.EXTERIOR_SITE, Icon.ENDOR)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void OutpostMayDeployToAnyPlanetExceptItsFiveForbiddenSystems() {
        var scn = GetScenario();
        scn.StartGame();
        for (String key : List.of("kiffex", "dantooine", "bespin", "coruscant", "hoth", "kessel", "tatooine")) scn.MoveLocationToTable(scn.GetLSCard(key));
        var outpost = scn.GetLSCard("outpost");
        for (String system : List.of(Title.Kiffex, Title.Dantooine)) assertFalse(scn.gameState().getLocationPlacement(scn.game(), outpost, system, null).isEmpty());
        for (String system : List.of(Title.Bespin, Title.Coruscant, Title.Hoth, Title.Kessel, Title.Tatooine))
            assertTrue(scn.gameState().getLocationPlacement(scn.game(), outpost, system, null).isEmpty());
    }

    @Test
    public void OutpostNonJediScoutsAreLandspeedPlusOneOnlyWhileHere() {
        var scn = OnKiffex();
        var outpost = scn.GetLSCard("outpost");
        var scout = scn.GetLSCard("scout");
        var darkScout = scn.GetDSCard("darkScout");
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scout, darkScout);
        assertEquals(1, scn.GetLandspeed(scout));
        assertEquals(1, scn.GetLandspeed(darkScout));
        scn.MoveCardsToLocation(outpost, scout, darkScout, scn.GetLSCard("luke"));
        assertEquals(2, scn.GetLandspeed(scout));
        assertEquals(2, scn.GetLandspeed(darkScout));
        assertEquals(1, scn.GetLandspeed(scn.GetLSCard("luke")));
    }

    @Test
    public void OutpostJediScoutIsNotFaster() {
        var scn = OnKiffex();
        var jedi = scn.GetLSCard("jedi");
        assertTrue(scn.HasKeyword(jedi, Keyword.SCOUT));
        scn.MoveCardsToLocation(scn.GetLSCard("outpost"), jedi);
        assertEquals(1, scn.GetLandspeed(jedi));
    }

    private float DarkGeneration(VirtualTableScenario scn, String key) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSCard(key), scn.DS);
    }

    /** No Escape adds one Dark Side Force at each site; returns the amount it adds at the Outpost, the adjacent Forest and unrelated Bothawui: City. */
    private float[] NoEscapeBonus(VirtualTableScenario scn, String noEscape) {
        float[] before = {DarkGeneration(scn, "outpost"), DarkGeneration(scn, "forest"), DarkGeneration(scn, "city")};
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard(noEscape));
        return new float[]{DarkGeneration(scn, "outpost") - before[0], DarkGeneration(scn, "forest") - before[1], DarkGeneration(scn, "city") - before[2]};
    }

    @Test
    public void OutpostAndAdjacentSiteAreImmuneToNoEscapeWithoutAMatchingOperative() {
        assertArrayEquals(new float[]{0, 0, 1}, NoEscapeBonus(OnKiffex(), "noEscape"), 0);
    }

    @Test
    public void OutpostMatchingOperativeHereOrAtAdjacentSiteRemovesTheImmunity() {
        for (String site : List.of("outpost", "forest")) {
            var scn = OnKiffex();
            scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard("matching"));
            assertArrayEquals(new float[]{1, 1, 1}, NoEscapeBonus(scn, "noEscape"), 0);
        }
    }

    @Test
    public void OutpostOperativeOfAnotherPlanetOrMatchingOperativeElsewhereDoesNotRemoveTheImmunity() {
        var scn = OnKiffex();
        scn.MoveCardsToLocation(scn.GetLSCard("outpost"), scn.GetLSCard("other"));
        scn.MoveCardsToLocation(scn.GetLSCard("city"), scn.GetLSCard("matching"));
        assertArrayEquals(new float[]{0, 0, 1}, NoEscapeBonus(scn, "noEscape"), 0);
    }

    @Test
    public void OutpostYourOwnMatchingOperativeDoesNotRemoveTheImmunity() {
        var scn = OnKiffex();
        scn.MoveCardsToLocation(scn.GetLSCard("outpost"), scn.GetDSCard("darkOperative"));
        assertArrayEquals(new float[]{0, 0, 1}, NoEscapeBonus(scn, "noEscape"), 0);
    }
}
