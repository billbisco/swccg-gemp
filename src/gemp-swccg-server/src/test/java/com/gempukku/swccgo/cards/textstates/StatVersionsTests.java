package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.scenario;
import static com.gempukku.swccgo.cards.textstates.OlderVmTexts.toPhase;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Published versions with the game text of the current card that differ from it only in a printed number, an icon, the
 * uniqueness, the card type line or the lore. Every difference was read from the image of that version.
 */
public class StatVersionsTests {
    private static final String LS = VirtualTableScenario.LS;
    private static final String DS = VirtualTableScenario.DS;
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    private static SwccgCardBlueprint card(String id) {
        SwccgCardBlueprint card = LIBRARY.getSwccgoCardBlueprint(id);
        assertNotNull(id, card);
        return card;
    }

    /** Icons the version lacks (-) or has (+) compared with the current card. */
    private static final Map<String, String> ICONS = Map.ofEntries(
            Map.entry("2_70o", "-NAV_COMPUTER"), Map.entry("2_71o", "-NAV_COMPUTER"),
            Map.entry("101_4o", "-SCOMP_LINK"), Map.entry("112_3o", "-PERMANENT_WEAPON"),
            Map.entry("13_13o", "+EPISODE_I"), Map.entry("13_3o", "-GRABBER"), Map.entry("13_52o", "-GRABBER"), Map.entry("13_66o", "-GRABBER"),
            Map.entry("3_60o1", "-LIGHT_FORCE +DARK_FORCE"), Map.entry("6_3o1", "+PILOT"), Map.entry("7_123o1", "-SPACE +PLANET"),
            Map.entry("200_1o", "-EPISODE_I -CLONE_ARMY +CORUSCANT"), Map.entry("200_1o1", "-CLONE_ARMY"),
            Map.entry("200_142o1", "-EPISODE_I"), Map.entry("210_1o1", "-EPISODE_VII"), Map.entry("210_2o", "-EPISODE_I"),
            Map.entry("213_26o1", "+LIGHT_FORCE"), Map.entry("216_45o", "-ENDOR"), Map.entry("223_15o", "-ENDOR"),
            Map.entry("200_95o", "-EPISODE_I"), Map.entry("204_32o", "+PREMIUM"), Map.entry("204_32o1", "+PREMIUM"),
            Map.entry("204_32o2", "+PREMIUM"), Map.entry("209_15o", "+REFLECTIONS_III"), Map.entry("209_29o", "+PREMIUM"),
            Map.entry("209_29o1", "+PREMIUM"), Map.entry("209_29o2", "+PREMIUM"), Map.entry("211_10o1", "-EPISODE_I"),
            Map.entry("215_2o", "-A_NEW_HOPE"), Map.entry("301_2o", "-CLOUD_CITY +PREMIUM"),
            Map.entry("301_4o", "-TATOOINE -EPISODE_I +PREMIUM"), Map.entry("702_200027o", "+REFLECTIONS_III"));

    @Test
    public void PrintedIconsDifferFromTheCurrentCardExactlyAsListed() {
        for (var entry : ICONS.entrySet()) {
            String id = entry.getKey();
            SwccgCardBlueprint state = card(id);
            SwccgCardBlueprint current = card(TextState.currentIdOf(id));
            for (Icon icon : Icon.values()) {
                boolean lacks = List.of(entry.getValue().split(" ")).contains("-" + icon.name());
                boolean gains = List.of(entry.getValue().split(" ")).contains("+" + icon.name());
                assertEquals(id + " " + icon, lacks || (!gains && current.hasIcon(icon)), current.hasIcon(icon));
                assertEquals(id + " " + icon, gains || (!lacks && current.hasIcon(icon)), state.hasIcon(icon));
            }
        }
        for (String id : List.of("204_32o", "204_32o1", "204_32o2", "209_29o", "209_29o1", "209_29o2", "301_2o", "301_4o"))
            assertTrue(id, card(id + "_BACK").hasIcon(Icon.PREMIUM));
    }

    @Test
    public void VersionsWithTheCurrentGameTextKeepIt() {
        for (String id : List.of("1_112o", "1_255o", "112_3o", "13_3o", "13_13o", "13_52o", "13_66o", "5_5o1", "6_3o1", "200_1o", "200_1o1",
                "200_74o", "200_80o1", "200_142o1", "203_21o", "209_19o", "210_2o", "212_3o", "213_40o", "216_45o", "223_15o",
                "223_20o", "224_21o", "225_59o"))
            assertEquals(id, card(TextState.currentIdOf(id)).getGameText(), card(id).getGameText());
    }

    @Test
    public void PrintedNumbersUniquenessAndLore() {
        assertEquals(5, card("200_74o").getPower(), 0.001);
        assertEquals(4, card("200_74").getPower(), 0.001);
        assertEquals(5, card("203_21o").getDeployCost(), 0.001);
        assertEquals(3, card("203_21").getDeployCost(), 0.001);
        assertEquals(6, card("213_40o").getDeployCost(), 0.001);
        assertEquals(7, card("213_40").getDeployCost(), 0.001);
        assertEquals(1, card("5_5o1").getPower(), 0.001);
        assertEquals(2, card("5_5").getPower(), 0.001);
        assertEquals(3, card("200_80o1").getAbility(), 0.001);
        assertNull(card("200_80o1").getArmor());
        assertEquals(3, card("200_80").getArmor(), 0.001);
        assertEquals("Bounty hunter. Assassin.", card("212_3o").getLore());
        assertFalse(card("212_3o").hasKeyword(Keyword.FEMALE));
        assertTrue(card("212_3").hasKeyword(Keyword.FEMALE));
        for (String id : List.of("223_20o", "224_21o", "225_59o", "209_19o")) {
            assertEquals(id, Uniqueness.UNIQUE, card(id).getUniqueness());
            assertEquals(id, Uniqueness.UNRESTRICTED, card(TextState.currentIdOf(id)).getUniqueness());
        }
        assertEquals(Uniqueness.UNRESTRICTED, card("1_112o").getUniqueness());
        assertEquals(Uniqueness.RESTRICTED_3, card("1_112").getUniqueness());
        assertEquals(Uniqueness.UNRESTRICTED, card("1_255o").getUniqueness());
        assertEquals(Uniqueness.UNIQUE, card("1_255").getUniqueness());
    }

    /** Current cards whose uniqueness or icons were wrong: as on their images. */
    @Test
    public void CurrentCardsAsPrinted() {
        assertEquals(Uniqueness.UNRESTRICTED, card("1_256").getUniqueness());
        for (String id : List.of("5_129", "11_25", "217_1"))
            assertEquals(id, Uniqueness.UNIQUE, card(id).getUniqueness());
        assertEquals(Uniqueness.RESTRICTED_2, card("211_12").getUniqueness());
        assertTrue(card("7_313").hasIcon(Icon.SCOMP_LINK));
        assertFalse(card("14_119").hasIcon(Icon.NAV_COMPUTER));
        for (String id : List.of("208_15", "219_29"))
            assertTrue(id, card(id).hasIcon(Icon.EPISODE_VII));
        assertTrue(card("200_95").hasIcon(Icon.EPISODE_I));
        assertFalse(card("209_29").hasIcon(Icon.PREMIUM));
        assertFalse(card("702_200027").hasIcon(Icon.REFLECTIONS_III));
        assertTrue(card("1_112").getLore().contains("X-34 speeder"));
    }

    @Test
    public void DeployCostIsThePrintedOne() {
        for (var entry : Map.of("203_21o", 5, "203_21", 3, "213_40o", 6, "213_40", 7).entrySet()) {
            for (int force : new int[]{entry.getValue() - 1, entry.getValue()}) {
                var scn = scenario("L:card=" + entry.getKey(), "L:system=1_127");
                scn.StartGame();
                var card = scn.GetLSCard("card");
                scn.MoveLocationToTable(scn.GetLSCard("system"));
                scn.MoveCardsToLSHand(card);
                toPhase(scn, LS, Phase.DEPLOY, force);
                assertEquals(entry.getKey() + " with " + force + " Force", force == entry.getValue(), scn.LSDeployAvailable(card));
            }
        }
    }

    @Test
    public void PowerOnTableIsThePrintedOne() {
        for (var entry : Map.of("200_74o", 5, "200_74", 4).entrySet()) {
            var scn = scenario("D:card=" + entry.getKey());
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
            scn.SkipToPhase(Phase.CONTROL);
            // Arica is power +1 on Tatooine
            int onTatooine = Filters.Tatooine_site.accepts(scn.game(), scn.GetDSStartingLocation()) ? 1 : 0;
            assertEquals(entry.getKey(), entry.getValue() + onTatooine, scn.GetPower(scn.GetDSCard("card")));
        }
        for (var entry : Map.of("5_5o1", 1, "5_5", 2).entrySet()) {
            var scn = scenario("L:card=" + entry.getKey());
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
            scn.SkipToPhase(Phase.CONTROL);
            // Lando is power +1 for each Cloud City location controlled
            int cloudCity = Filters.Cloud_City_location.accepts(scn.game(), scn.GetLSStartingLocation()) ? 1 : 0;
            assertEquals(entry.getKey(), entry.getValue() + cloudCity, scn.GetPower(scn.GetLSCard("card")));
        }
    }

    @Test
    public void TheUniqueStarSpeederAllowsOnlyOneOnTable() {
        for (String id : List.of("224_21o", "224_21")) {
            var scn = scenario("L:first=" + id, "L:second=" + id, "L:system=1_127");
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("system"));
            scn.MoveCardsToLocation(scn.GetLSCard("system"), scn.GetLSCard("first"));
            scn.MoveCardsToLSHand(scn.GetLSCard("second"));
            toPhase(scn, LS, Phase.DEPLOY, 8);
            assertEquals(id, id.equals("224_21"), scn.LSDeployAvailable(scn.GetLSCard("second")));
        }
    }

    @Test
    public void WithoutANavComputerAnAstromechIsNeededForHyperspace() {
        for (String id : List.of("2_70o", "2_70", "2_71o", "2_71")) {
            for (boolean astromech : new boolean[]{false, true}) {
                var scn = scenario("L:ship=" + id, "L:pilot=1_27", "L:droid=2_15", "L:from=1_127", "L:to=1_126");
                scn.StartGame();
                var ship = scn.GetLSCard("ship");
                scn.MoveLocationToTable(scn.GetLSCard("from"));
                scn.MoveLocationToTable(scn.GetLSCard("to"));
                scn.MoveCardsToLocation(scn.GetLSCard("from"), ship);
                scn.BoardAsPilot(ship, scn.GetLSCard("pilot"));
                if (astromech)
                    scn.BoardAsPassenger(ship, scn.GetLSCard("droid"));
                toPhase(scn, LS, Phase.MOVE, 5);
                assertEquals(id + " astromech " + astromech, astromech || !id.endsWith("o"), scn.LSCardActionAvailable(ship, "hyperspeed"));
            }
        }
    }

    @Test
    public void TheDroidekaOfJuly2022HasAbility() {
        for (String id : List.of("200_80o1", "200_80")) {
            var scn = scenario("D:one=" + id, "D:two=" + id);
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("one"), scn.GetDSCard("two"));
            scn.SkipToPhase(Phase.CONTROL);
            boolean printedAbility = id.equals("200_80o1");
            assertEquals(id, printedAbility ? 3 : 0, scn.GetAbility(scn.GetDSCard("one")));
            assertEquals(id, printedAbility ? 6 : 0, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
            assertTrue(id, Filters.droid.accepts(scn.game(), scn.GetDSCard("one")));
        }
    }

    private static int icons(VirtualTableScenario scn, PhysicalCardImpl location, Icon icon) {
        return scn.game().getModifiersQuerying().getIconCount(scn.gameState(), location, icon);
    }

    @Test
    public void ForceIconsOfTheLocationsAreThePrintedOnes() {
        for (var entry : Map.of("3_60o1", new int[]{0, 1}, "3_60", new int[]{1, 0}).entrySet()) {
            var scn = scenario("L:site=" + entry.getKey());
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("site"));
            assertEquals(entry.getKey(), entry.getValue()[0], icons(scn, scn.GetLSCard("site"), Icon.LIGHT_FORCE));
            assertEquals(entry.getKey(), entry.getValue()[1], icons(scn, scn.GetLSCard("site"), Icon.DARK_FORCE));
        }
        for (var entry : Map.of("213_26o1", 1, "213_26", 0).entrySet())
            assertEquals(entry.getKey(), entry.getValue().intValue(), card(entry.getKey()).getIconCount(Icon.LIGHT_FORCE));
    }

    private static boolean matchesInPlay(String side, String id, Filter filter) {
        var scn = scenario(side + ":card=" + id);
        scn.StartGame();
        Function<String, PhysicalCardImpl> get = side.equals("L") ? scn::GetLSCard : scn::GetDSCard;
        scn.MoveCardsToLocation(side.equals("L") ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), get.apply("card"));
        scn.SkipToPhase(Phase.CONTROL);
        return filter.accepts(scn.game(), get.apply("card"));
    }

    @Test
    public void CardsOnTableAreSeenByWhatIsPrintedOnThem() {
        assertFalse(matchesInPlay("L", "200_1o", Filters.icon(Icon.EPISODE_I)));
        assertFalse(matchesInPlay("L", "200_1o", Filters.Clone_Army));
        assertTrue(matchesInPlay("L", "200_1o1", Filters.icon(Icon.EPISODE_I)));
        assertFalse(matchesInPlay("L", "200_1o1", Filters.Clone_Army));
        assertTrue(matchesInPlay("L", "200_1", Filters.Clone_Army));
        assertFalse(matchesInPlay("D", "212_3o", Filters.female));
        assertTrue(matchesInPlay("D", "212_3", Filters.female));
        assertTrue(matchesInPlay("L", "6_3o1", Filters.pilot));
        assertFalse(matchesInPlay("L", "6_3", Filters.pilot));
        assertFalse(matchesInPlay("D", "223_15o", Filters.icon(Icon.ENDOR)));
        assertTrue(matchesInPlay("D", "223_15", Filters.icon(Icon.ENDOR)));
    }
}
