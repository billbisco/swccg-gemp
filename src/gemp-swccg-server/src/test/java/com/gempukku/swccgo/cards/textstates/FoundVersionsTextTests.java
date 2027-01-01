package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.cards.BaseCardPrintTests;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Card versions that no list had: exact text, label, dates, and that each is the same card as its bare id. The rows are
 * in FoundVersionsTable. The played tests are in the FoundVersions...GameplayTests classes.
 */
public class FoundVersionsTextTests {
    private static List<String[]> rows() {
        List<String[]> rows = new ArrayList<>();
        for (String[][] part : FoundVersionsTable.all())
            rows.addAll(Arrays.asList(part));
        return rows;
    }

    private static String text(SwccgCardBlueprint card) {
        if (card.getCardCategory() == com.gempukku.swccgo.common.CardCategory.LOCATION)
            return "Light: " + nullToEmpty(card.getLocationLightSideGameText()) + " Dark: " + nullToEmpty(card.getLocationDarkSideGameText());
        return card.getGameText().replace('\n', ' ');
    }

    private static String nullToEmpty(String text) {
        return text == null ? "" : text;
    }

    @Test
    public void EveryFoundVersionHasItsPrintedTextAndIsTheSameCardAsTheBareCard() {
        SwccgCardBlueprintLibrary library = new SwccgCardBlueprintLibrary();
        List<String[]> rows = rows();
        assertFalse(rows.isEmpty());
        for (String[] row : rows) {
            String id = row[0];
            SwccgCardBlueprint state = library.getSwccgoCardBlueprint(id);
            assertNotNull(id, state);
            assertEquals(id, row[5], text(state));
            if (row[1].isEmpty())
                continue; // a card of its own, not a text state
            SwccgCardBlueprint bare = library.getSwccgoCardBlueprint(TextState.currentIdOf(id));
            assertNotNull(id, bare);
            assertNotNull(id, state.getTextState());
            assertEquals(id, TextState.currentIdOf(id), state.getTextState().currentId());
            assertEquals(id, row[1], state.getTextState().label());
            assertEquals(id, LocalDate.parse(row[2]), state.getTextState().printedOn());
            assertEquals(id, LocalDate.parse(row[3]), state.getTextState().supersededOn());
            assertEquals(id, bare.getTitle(), state.getTitle());
            assertEquals(id, bare.getSide(), state.getSide());
            assertEquals(id, bare.getCardCategory(), state.getCardCategory());
            assertEquals(id, bare.getRarity(), state.getRarity());
            assertEquals(id, bare.getExpansionSet(), state.getExpansionSet());
            BaseCardPrintTests.assertPrintedLore(bare, state);
            String stats = "";
            stats += stat("destiny", bare.getDestiny(), state.getDestiny());
            stats += stat("power", bare.hasPowerAttribute() ? bare.getPower() : null, state.hasPowerAttribute() ? state.getPower() : null);
            stats += stat("deploy", deployCost(bare), deployCost(state));
            stats += stat("forfeit", bare.hasForfeitAttribute() ? bare.getForfeit() : null, state.hasForfeitAttribute() ? state.getForfeit() : null);
            stats += stat("politics", bare.hasPoliticsAttribute() ? bare.getPolitics() : null, state.hasPoliticsAttribute() ? state.getPolitics() : null);
            stats += bare.getCardTypes().equals(state.getCardTypes()) ? "" : "types=" + state.getCardTypes().toString().replace(" ", "") + " ";
            stats += bare.getUniqueness() == state.getUniqueness() ? "" : "uniqueness=" + state.getUniqueness() + " ";
            assertEquals(id, row[4], stats.trim());
            if (stats.isEmpty())
                assertNotEquals(id, text(bare), text(state));
            assertEquals(id, "[" + row[1] + "]", GameUtils.getFullName(state).replaceAll(".*(\\[[^\\[]*])$", "$1"));
        }
    }

    private static Float deployCost(SwccgCardBlueprint card) {
        try {
            return card.getDeployCost();
        } catch (UnsupportedOperationException hasNone) {
            return null;
        }
    }

    private static String stat(String name, Float bare, Float state) {
        return java.util.Objects.equals(bare, state) ? "" : name + "=" + (state == null ? "none" : state.toString().replaceAll("\\.0$", "")) + " ";
    }
}
