package com.gempukku.swccgo.cards.set227.light;

import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_227_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
            new HashMap<>() {{
                put("combo", "227_26");
                put("luke", "1_19");
            }},
            new HashMap<>() {{
            }},
            10,
            10,
            StartingSetup.DefaultLSGroundLocation,
            StartingSetup.DefaultDSGroundLocation,
            StartingSetup.NoLSStartingInterrupts,
            StartingSetup.NoDSStartingInterrupts,
            StartingSetup.NoLSShields,
            StartingSetup.NoDSShields,
            VirtualTableScenario.Open
        );
    }

    @Test
    public void TheMandalorianAndGroguCountsAsTheMandalorianAndGrogu() {
        //test1: printed title stays The Mandalorian & Grogu
        //test2: getTitles lists the two component titles
        //test3: title filter The Mandalorian accepts the combo
        //test4: title filter Grogu accepts the combo
        //test5: those title filters do not accept Luke
        var scn = GetScenario();
        var combo = scn.GetLSCard("combo");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();

        assertEquals("The Mandalorian & Grogu", combo.getTitle()); //test1
        assertEquals(List.of("The Mandalorian", "Grogu"), combo.getTitles()); //test2
        assertTrue(Filters.title("The Mandalorian").accepts(scn.game(), combo)); //test3
        assertTrue(Filters.title("Grogu").accepts(scn.game(), combo)); //test4
        assertFalse(Filters.title("The Mandalorian").accepts(scn.game(), luke)); //test5
        assertFalse(Filters.title("Grogu").accepts(scn.game(), luke)); //test5
    }
}
