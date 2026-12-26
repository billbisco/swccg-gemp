package com.gempukku.swccgo.ai;

import com.gempukku.swccgo.achievements.BattleAchievementWatcher;
import com.gempukku.swccgo.cards.AbstractRebel;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.CardInfoRecordingAccess;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.modifiers.PowerModifier;
import com.gempukku.swccgo.logic.timing.AchievementListener;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * A few fixed random games with every card ({@link RandomPlayFuzzer}, pool "all"), cut off early to stay quick. The long
 * hunt is run by hand with tools/selfplay.sh. A failure here is replayed with its seed.
 */
public class SelfPlayTests {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Test
    public void RandomGamesDoNotCrashStopOrLoseCards() throws Exception {
        RandomPlayFuzzer fuzzer = RandomPlayFuzzer.everyCard();
        fuzzer.setMaxDecisions(500);
        List<String> failures = new ArrayList<>();
        // 3 is a game of two decks of one side
        for (long seed : new long[]{1, 2, 3, 4}) {
            String failure = fuzzer.play(seed);
            if (failure != null)
                failures.add("seed " + seed + ": " + failure);
        }
        assertEquals("", String.join("\n", failures));
        assertTrue("cards used: " + fuzzer.getPlayed().size(), fuzzer.getPlayed().size() > 100);
        assertTrue("positions taken back: " + fuzzer.getUndone(), fuzzer.getUndone() > 5);
        assertTrue("games saved and loaded: " + fuzzer.getSaved(), fuzzer.getSaved() > 1);
    }

    /** The same games with and without somebody who looks for achievements: each question, the places of all cards at it, and the end are the same (swccg-guild/work#1447). */
    @Test
    public void LookingForAchievementsChangesNoGame() throws Exception {
        List<List<String>> courses = new ArrayList<>();
        int[] seen = {0}, earned = {0};
        for (boolean watched : new boolean[]{false, true}) {
            RandomPlayFuzzer fuzzer = RandomPlayFuzzer.everyCard("short");
            fuzzer.course = new ArrayList<>();
            if (watched)
                fuzzer.beforeStart = game -> {
                    BattleAchievementWatcher watcher = new BattleAchievementWatcher((player, achievement, detail) -> earned[0]++);
                    game.setAchievementListener((AchievementListener) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{AchievementListener.class}, (proxy, method, arguments) -> {
                        seen[0]++;
                        return method.invoke(watcher, arguments);
                    }));
                };
            for (long seed = 1; seed <= 4; seed++) {
                fuzzer.course.add("seed " + seed);
                assertNull(fuzzer.play(seed));
            }
            courses.add(fuzzer.course);
        }
        assertTrue("it looked " + seen[0] + " times", seen[0] > 1000);
        assertTrue("achievements earned: " + earned[0], earned[0] > 0);
        assertTrue("questions: " + courses.get(0).size(), courses.get(0).size() > 500);
        assertEquals(courses.get(0), courses.get(1));
    }

    @Test
    public void ShortGamesOfTwoToSixPlayersEndAsTheyShould() throws Exception {
        for (String kind : List.of("short", "seats")) {
            RandomPlayFuzzer fuzzer = RandomPlayFuzzer.everyCard(kind);
            if (kind.equals("seats"))
                fuzzer.setMaxDecisions(2000);
            List<String> failures = new ArrayList<>();
            for (long seed = 1; seed <= (kind.equals("seats") ? 2 : 4); seed++) {
                String failure = fuzzer.play(seed);
                if (failure != null)
                    failures.add(kind + " seed " + seed + ": " + failure);
            }
            assertEquals("", String.join("\n", failures));
            if (kind.equals("short"))
                assertEquals("games that ended: " + fuzzer.getEndings(), 4, fuzzer.getEndings().values().stream().mapToInt(Integer::intValue).sum());
        }
    }

    /** Two Light and one Dark deck: two seeds in a row play them all, and it is noted which of their cards were drawn and used. */
    @Test
    public void AListOfDecksIsPlayed() throws Exception {
        String light = "1_28:12,1_128:4,1_132:4,1_19^|13_1", dark = "1_194:12,1_290:4,1_295:4,1_168";
        RandomPlayFuzzer fuzzer = RandomPlayFuzzer.ofFile(List.of("first\tLight\t" + light, "second\tL\t1_28:16,1_133:8", "third\tDark\t" + dark, "# a remark", ""));
        for (long seed = 0; seed < 2; seed++)
            assertNull(fuzzer.play(seed));
        Map<String, int[]> use = fuzzer.getCardUse();
        assertEquals("both games have the only Dark deck", 2, use.get("1_194")[0]);
        assertEquals("one game has the first Light deck", 1, use.get("1_19")[0]);
        assertEquals("the other has the second", 1, use.get("1_133")[0]);
        assertTrue("outside the deck counts too", use.containsKey("13_1"));
        assertTrue("used " + use.get("1_194")[2] + " times", use.get("1_194")[2] > 0);
        for (int[] counts : use.values())
            assertTrue(counts[0] >= counts[1] && counts[1] >= counts[2]);
    }

    /** A planted fault: a Rebel that throws an exception when it is asked where it may deploy. */
    private static class Faulty extends AbstractRebel {
        Faulty() {
            super(Side.LIGHT, 3, 1, 1, 1, 1, "Planted Fault", Uniqueness.UNRESTRICTED, ExpansionSet.PREMIERE, Rarity.C1);
        }

        @Override
        protected Filter getGameTextValidDeployTargetFilter(SwccgGame game, PhysicalCard self, PlayCardOptionId playCardOptionId, boolean asReact) {
            throw new IllegalStateException("planted fault");
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void APlantedFaultIsCaughtAndItsSeedReplaysIt() throws Exception {
        String[] found = new String[2];
        for (int run = 0; run < 2; run++) {
            RandomPlayFuzzer fuzzer = new RandomPlayFuzzer(List.of("1_28", "1_194", "1_128", "1_290", "1_132", "1_295", "1_19", "1_168"));
            Field field = SwccgCardBlueprintLibrary.class.getDeclaredField("_blueprintMap");
            field.setAccessible(true);
            ((Map<String, SwccgCardBlueprint>) field.get(fuzzer.getLibrary())).put("1_19", new Faulty());
            fuzzer.setDetailFolder(folder.getRoot().toPath());
            found[run] = fuzzer.play(11);
        }
        assertNotNull("the planted fault was not found", found[0]);
        assertTrue(found[0], found[0].contains("planted fault"));
        assertEquals("the seed gives the same failure again", found[0], found[1]);
        String details = Files.readString(folder.getRoot().toPath().resolve("11.txt"));
        for (String part : new String[]{"planted fault", "Last events:", "Deck of alpha", "Deck of bravo", "On table:"})
            assertTrue(part, details.contains(part));
    }

    /** What the check of the cards says after something was broken in a game that was fine before. */
    private static String problemAfter(java.util.function.BiConsumer<VirtualTableScenario, PhysicalCardImpl> breakIt) {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("luke", "1_19", "rebel", "1_28", "rifle", "1_153")), new HashMap<>(Map.of("vader", "1_168")), 10, 10,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation, StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, scn.GetLSCard("rebel"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(luke, scn.GetLSCard("rifle"));
        var game = (DefaultSwccgGame) scn.game();
        var deckOf = RandomPlayFuzzer.deckOf(game);
        var counts = RandomPlayFuzzer.countByDeck(deckOf.values());
        assertNull(RandomPlayFuzzer.checkCards(game, deckOf, counts));
        assertTrue(RandomPlayFuzzer.checkCards(game, deckOf, Map.of(scn.LS, 1, scn.DS, 1)).startsWith("cards of each deck"));
        breakIt.accept(scn, luke);
        return String.valueOf(RandomPlayFuzzer.checkCards(game, deckOf, counts));
    }

    @Test
    public void BrokenCardsAreReported() {
        assertTrue(problemAfter((scn, luke) -> {
            luke.setZone(null);
            scn.gameState().addCardToZone(luke, Zone.HAND, scn.LS);
        }).matches("1_19 Luke Skywalker is in hand of .* and play"));
        assertTrue(problemAfter((scn, luke) -> luke.setZone(Zone.LOST_PILE)).contains("but its zone is LOST_PILE"));
        assertTrue(problemAfter((scn, luke) -> scn.GetLSCard("rifle").attachTo(null, false, false, false, false, false)).contains("is attached to nothing"));
        assertTrue(problemAfter((scn, luke) -> scn.ApplyAdHocModifier(new PowerModifier(luke, luke, Float.NaN))).contains("has power NaN"));
    }

    /** After an undo or a load the position is compared with this. */
    @Test
    public void AChangedPositionIsReported() throws Exception {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("luke", "1_19")), new HashMap<>(Map.of("vader", "1_168")), 10, 10,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation, StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        var luke = scn.GetLSCard("luke");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, scn.GetDSCard("vader"));
        var game = (DefaultSwccgGame) scn.game();
        var inspector = new CardInfoRecordingAccess(game, java.util.List.of(scn.DS, scn.LS));
        var before = RandomPlayFuzzer.position(game, scn.userFeedback(), inspector);
        assertNull(RandomPlayFuzzer.difference(before, RandomPlayFuzzer.position(game, scn.userFeedback(), inspector)));
        scn.ApplyAdHocModifier(new PowerModifier(luke, luke, 2));
        var stronger = RandomPlayFuzzer.position(game, scn.userFeedback(), inspector);
        assertTrue(RandomPlayFuzzer.difference(before, stronger).startsWith("card info of 1_19 Luke Skywalker"));
        scn.MoveCardsToHand(luke);
        assertTrue(RandomPlayFuzzer.difference(stronger, RandomPlayFuzzer.position(game, scn.userFeedback(), inspector)) != null);
    }
}
