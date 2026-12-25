package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_219_022_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("thunderflare", "219_22");
                }},
                10, 10,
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
    public void ThunderflareCarriesPilotsPassengersAndTIEsButNoVehicles() {
        // Printed: "May add 6 pilots, 8 passengers, and 4 TIEs."
        var card = GetScenario().GetDSCard("thunderflare").getBlueprint();

        assertEquals(Title.Thunderflare, card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(6, card.getPilotCapacity());
        assertEquals(8, card.getPassengerCapacity());
        assertEquals(4, card.getStarfighterOrTIECapacity());
        assertEquals(0, card.getVehicleCapacity());
    }
}
