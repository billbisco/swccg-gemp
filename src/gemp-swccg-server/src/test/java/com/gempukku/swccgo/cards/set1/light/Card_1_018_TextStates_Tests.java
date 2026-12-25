package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.cards.BaseCardPrintTests;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

/**
 * LIN-V8K (Elleyein-Veeatekay) text states (docs/legacy-versions.md, "Text states"): 1_18o as printed (Premiere, 1995) and the bare card
 * 1_18 unchanged. Texts from wiki.swccg.com [[LIN-V8K (Elleyein-Veeatekay)]] and [[LIN-V8K (Elleyein-Veeatekay) (PC Errata)]]. The printed text plays as the current card
 * ("Lays mines" names no game action (Premiere has no mines), so only the defuse ability plays), so the printed state reuses the current card's game text code.
 */
public class Card_1_018_TextStates_Tests {
    private static final String PRINTED_TEXT = "Lays mines. OR At any time during your turn, may use 1 Force to 'defuse' (lose) any one mine at same site.";
    private static final String CURRENT_TEXT = "At any time during your turn, may use 1 Force to 'defuse' (lose) any one mine at same site.";

    private static VirtualTableScenario GetScenario(String id) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", id);
                }},
                new HashMap<>() {{
                    put("filler", "1_194");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void LINV8KElleyeinVeeatekayPrintedHasThePrintedTextAndTextState() {
        var scn = GetScenario("1_18o");
        var printed = scn.GetLSCard("card").getBlueprint();
        var bare = GetScenario("1_18").GetLSCard("card").getBlueprint();
        assertEquals(PRINTED_TEXT, printed.getGameText());
        TextState state = printed.getTextState();
        assertEquals("1_18", state.currentId());
        assertEquals("Printed", state.label());
        assertEquals(LocalDate.of(1995, 12, 1), state.printedOn());
        assertEquals(bare.getTitle(), printed.getTitle());
        BaseCardPrintTests.assertPrintedUniqueness(bare, printed);
        assertEquals(bare.getPersonas(), printed.getPersonas());
        assertEquals(bare.getSide(), printed.getSide());
        assertEquals(bare.getCardTypes(), printed.getCardTypes());
        assertEquals(bare.getCardSubtype(), printed.getCardSubtype());
        assertEquals(bare.getRarity(), printed.getRarity());
        assertEquals(bare.getExpansionSet(), printed.getExpansionSet());
        BaseCardPrintTests.assertPrintedLore(bare, printed);
        assertEquals(bare.getDestiny(), printed.getDestiny(), scn.epsilon);
        assertEquals("LIN-V8K (Elleyein-Veeatekay) [Printed]", GameUtils.getFullName(printed));
    }

    @Test
    public void LINV8KElleyeinVeeatekayPrintedPlaysAsTheCurrentCard() {
        var printed = GetScenario("1_18o").GetLSCard("card").getBlueprint();
        var bare = GetScenario("1_18").GetLSCard("card").getBlueprint();
        // Same game text code: the printed class only changes the text and the text-state information
        assertSame(Card1_018.class, printed.getClass().getSuperclass());
        assertSame(Card1_018.class, bare.getClass());
    }

    @Test
    public void LINV8KElleyeinVeeatekayBareCardIsUnchanged() {
        var bare = GetScenario("1_18").GetLSCard("card").getBlueprint();
        assertEquals(CURRENT_TEXT, bare.getGameText());
        assertNull(bare.getTextState());
        assertEquals("LIN-V8K (Elleyein-Veeatekay)", GameUtils.getFullName(bare));
    }
}
