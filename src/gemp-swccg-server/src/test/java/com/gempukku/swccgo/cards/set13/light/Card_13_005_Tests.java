package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** An Unusual Amount Of Fear */
public class Card_13_005_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "13_5"); // An Unusual Amount Of Fear
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                OutsideOfDeck(), StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    /** The Defensive Shields each game starts with outside the deck. */
    private static StartingSetup OutsideOfDeck() {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("s1", "13_8"); // Battle Plan
                    put("s2", "13_35"); // Only Jedi Carry That Weapon
                    put("s3", "13_37"); // Ounee Ta
                    put("s4", "13_47"); // Wise Advice
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    @Test
    public void AnUnusualAmountOfFearStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("An Unusual Amount Of Fear", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AnUnusualAmountOfFearStacksDefensiveShieldsFromOutsideDeckBeforeGameStarts() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.IsCardActive(scn.GetLSCard("card")));
        assertInZone(Zone.STACKED, scn.GetLSCard("s1"), scn.GetLSCard("s2"), scn.GetLSCard("s3"), scn.GetLSCard("s4"));
        for (String name : List.of("s1", "s2", "s3", "s4"))
            assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), scn.GetLSCard(name)));
    }

    @Test
    public void AnUnusualAmountOfFearPlaysThreeDefensiveShieldsPerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToLSTurn(Phase.CONTROL);
        for (String name : List.of("s1", "s2", "s3")) {
            scn.LSUseCardAction(scn.GetLSCard("card"), "Play a Defensive Shield");
            scn.LSChooseCard(scn.GetLSCard(name));
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard(name));
            scn.DSPass();
        }
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
