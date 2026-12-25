package com.gempukku.swccgo.ai;

import com.gempukku.swccgo.cards.AbstractRebel;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.PlayCardOptionId;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgGame;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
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
}
