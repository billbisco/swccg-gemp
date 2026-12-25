package com.gempukku.swccgo.game.formats;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.game.SwccgFormat;
import com.gempukku.swccgo.game.SwccgGame;
import com.gempukku.swccgo.logic.decisions.CardTitleAwaitingDecision;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** The cards of a format, which a card that names a title or a type goes through. */
public class FormatPoolTests {
    @Test
    public void GamesThatAskAtOnceAllGetTheWholePool() throws Exception {
        SwccgFormat format = new SwccgoFormatLibrary(new SwccgCardBlueprintLibrary()).getFormat("open");
        ExecutorService games = Executors.newFixedThreadPool(4);
        try {
            List<Callable<Integer>> asks = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                int later = i * 150;
                asks.add(() -> {
                    Thread.sleep(later);
                    return format.getAllCardBlueprintsValidInFormat().size();
                });
            }
            List<Integer> sizes = new ArrayList<>();
            for (Future<Integer> size : games.invokeAll(asks))
                sizes.add(size.get());
            int all = format.getAllCardBlueprintsValidInFormat().size();
            assertTrue("" + all, all > 3000);
            assertEquals(List.of(all, all, all, all), sizes);
        } finally {
            games.shutdownNow();
        }
    }

    @Test
    public void TitlesAreOnlyLookedUpWhenTheQuestionIsAsked() throws Exception {
        SwccgFormat format = mock(SwccgFormat.class);
        SwccgGame game = mock(SwccgGame.class);
        when(game.getFormat()).thenReturn(format);
        SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
        when(format.getAllCardBlueprintsValidInFormat()).thenReturn(List.of(library.getSwccgoCardBlueprint("4_153"), library.getSwccgoCardBlueprint("1_19"),
                library.getSwccgoCardBlueprint("1_113")));
        String[] chosen = {null};
        CardTitleAwaitingDecision decision = new CardTitleAwaitingDecision(game, "Choose an Interrupt card title", CardCategory.INTERRUPT) {
            @Override
            protected void cardTitleChosen(String cardTitle) {
                chosen[0] = cardTitle;
            }
        };
        verify(format, never()).getAllCardBlueprintsValidInFormat();
        assertEquals(List.of("Surprise Assault", "Voyeur"), Arrays.asList(decision.getDecisionParameters().get("results")));
        decision.decisionMade("1");
        assertEquals("Voyeur", chosen[0]);
    }
}
