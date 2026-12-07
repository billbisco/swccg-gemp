package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * swccg-guild/work#1514 (Bill, 7 Dec 2026): a deck may hold more Defensive Shields outside the deck than its Starting
 * Effect takes. In game the Starting Effect's number still applies: the player chooses up to that many to stack and
 * the rest stay outside the deck. (PR #235 had stacked nothing and printed "Invalid deck" instead.)
 */
public class StartingEffectStackChoiceTests {
    private static final String[] DS_SHIELDS = {
            "13_51", "13_52", "13_54", "13_61", "13_63", "13_66", "13_68", "13_72", "13_78",
            "13_81", "13_84", "13_86", "13_90", "13_95", "13_96", "13_98"
    };

    private final String[] trace = new String[1];

    private VirtualTableScenario scenario(int shields, int choose) {
        HashMap<String, String> pool = new HashMap<>();
        for (int i = 0; i < shields; i++)
            pool.put("s" + i, DS_SHIELDS[i]);
        StartingSetup outside = new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() { return pool; }

            @Override
            public void Setup(VirtualTableScenario scn) {
                for (int i = 0; i < 10 && scn.DSGetDecision() != null; i++) {
                    String text = scn.DSGetDecision().getText();
                    if (text.contains("to stack under")) {
                        trace[0] = scn.DSGetADParamAsList("min").getFirst() + "-" + scn.DSGetADParamAsList("max").getFirst();
                        PhysicalCardImpl[] chosen = new PhysicalCardImpl[choose];
                        for (int c = 0; c < choose; c++)
                            chosen[c] = scn.GetDSCard("s" + c);
                        scn.DSChooseCards(chosen);
                        return;
                    }
                    break;
                }
            }
        };
        return new VirtualTableScenario(
                new HashMap<>() {{ put("luke", "1_19"); }},
                new HashMap<>() {{ put("fear", "13_69"); }}, // Fear Is My Ally: "up to 10 cards"
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                outside,
                VirtualTableScenario.Open);
    }

    @Test
    public void SixteenShieldsOutsideTheDeckOfferAChoiceOfUpToTen() {
        VirtualTableScenario scn = scenario(16, 10);
        scn.StartGame();
        assertEquals("1-10", trace[0]);
        PhysicalCardImpl fear = scn.GetDSCard("fear");
        assertTrue(scn.IsCardActive(fear));
        assertEquals(10, scn.gameState().getStackedCards(fear).size());
        assertEquals(6, scn.gameState().getOutsideOfDeck(scn.DS).size());
        for (int i = 10; i < 16; i++)
            assertEquals(Zone.OUTSIDE_OF_DECK, scn.GetDSCard("s" + i).getZone());
    }

    @Test
    public void TheChoiceMayBeSmallerThanTen() {
        VirtualTableScenario scn = scenario(16, 7);
        scn.StartGame();
        assertEquals(7, scn.gameState().getStackedCards(scn.GetDSCard("fear")).size());
    }

    @Test
    public void TenOrFewerAreStackedWithoutAChoice() {
        VirtualTableScenario scn = scenario(10, 0);
        scn.StartGame();
        assertEquals(null, trace[0]);
        assertEquals(10, scn.gameState().getStackedCards(scn.GetDSCard("fear")).size());
    }
}
