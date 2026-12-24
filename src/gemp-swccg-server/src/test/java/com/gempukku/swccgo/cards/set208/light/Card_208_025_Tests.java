package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_208_025_Tests {
    private static final StartingSetup LSStart = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("chosen", "208_25");
                put("pyre", "217_34");
                put("prophecy", "208_14");
                put("village", "8_73");
                put("conflict", "9_34");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChoose("Left");
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("leia", "1_17");
                    put("han", "1_11");
                    put("farm", "1_132");
                }},
                new HashMap<>()
                {{
                    put("dstrooper", "1_194");
                }},
                10,
                10,
                LSStart,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void HeIsTheChosenOneBackPeeksOnlyAtTheChosenNumberOfCards() {
        var scn = GetScenario();

        var chosen = scn.GetLSCard("chosen");
        var village = scn.GetLSCard("village");
        var pyre = scn.GetLSCard("pyre");
        var prophecy = scn.GetLSCard("prophecy");
        var conflict = scn.GetLSCard("conflict");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var farm = scn.GetLSCard("farm");
        var marketplace = scn.GetDSCard("starting-location");

        scn.StartGame();

        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(village, luke);
        scn.MoveCardsToLocation(marketplace, trooper);
        scn.MoveCardsToLocation(farm, trooper2);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(chosen.isFlipped());
        scn.MoveCardsToTopOfOwnReserveDeck(leia, han);
        scn.LSUseCardAction(chosen, "Peek");
        assertEquals(3, scn.LSGetChoiceMax());
        scn.LSDecided(2);
        assertEquals(2, scn.LSGetCardChoiceCount());
        assertTrue(scn.LSHasCardChoicesAvailable(leia, han));
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertInZone(Zone.HAND, leia);
    }
}
