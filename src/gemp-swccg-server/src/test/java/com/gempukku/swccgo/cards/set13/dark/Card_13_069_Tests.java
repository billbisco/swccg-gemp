package com.gempukku.swccgo.cards.set13.dark;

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

/** Fear Is My Ally */
public class Card_13_069_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "13_69"); // Fear Is My Ally
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, OutsideOfDeck(),
                VirtualTableScenario.Open);
    }

    /** The Defensive Shields each game starts with outside the deck. */
    private static StartingSetup OutsideOfDeck() {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("s1", "13_54"); // Battle Order
                    put("s2", "13_81"); // Oppressive Enforcement
                    put("s3", "13_84"); // Resistance
                    put("s4", "13_51"); // A Useless Gesture
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    @Test
    public void FearIsMyAllyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Fear Is My Ally", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
    public void FearIsMyAllyStacksDefensiveShieldsFromOutsideDeckBeforeGameStarts() {
        var scn = GetScenario();
        scn.StartGame();
        assertTrue(scn.IsCardActive(scn.GetDSCard("card")));
        assertInZone(Zone.STACKED, scn.GetDSCard("s1"), scn.GetDSCard("s2"), scn.GetDSCard("s3"), scn.GetDSCard("s4"));
        for (String name : List.of("s1", "s2", "s3", "s4"))
            assertTrue(scn.IsStackedOn(scn.GetDSCard("card"), scn.GetDSCard(name)));
    }

    @Test
    public void FearIsMyAllyPlaysThreeDefensiveShieldsPerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.SkipToDSTurn(Phase.CONTROL);
        for (String name : List.of("s1", "s2", "s3")) {
            scn.DSUseCardAction(scn.GetDSCard("card"), "Play a Defensive Shield");
            scn.DSChooseCard(scn.GetDSCard(name));
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard(name));
            scn.LSPass();
        }
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
