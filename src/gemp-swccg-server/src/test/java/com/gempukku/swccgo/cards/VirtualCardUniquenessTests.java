package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Virtual cards whose printed title has, or lacks, the uniqueness dot of a unique card. */
public class VirtualCardUniquenessTests {
    private Uniqueness UniquenessOf(String blueprintId) {
        return VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(blueprintId).getUniqueness();
    }

    @Test
    public void VirtualCardsPrintedWithoutDotAreUnrestricted() {
        assertEquals(Uniqueness.UNRESTRICTED, UniquenessOf("217_37")); // Hero Of A Thousand Devices (V)
        assertEquals(Uniqueness.UNRESTRICTED, UniquenessOf("223_37")); // Eyes In The Dark (V)
        assertEquals(Uniqueness.UNRESTRICTED, UniquenessOf("1240_85")); // Eyes In The Dark (V), Virtual Block 4
        assertEquals(Uniqueness.UNRESTRICTED, UniquenessOf("601_18")); // Lightsaber Deficiency (V), Virtual Block 6
        assertEquals(Uniqueness.UNRESTRICTED, UniquenessOf("601_159")); // Ket Maliss (V), Virtual Block 1
        assertEquals(Uniqueness.UNRESTRICTED, UniquenessOf("1103_38")); // Ket Maliss (V), Virtual Set 3
    }

    @Test
    public void VirtualCardsPrintedWithDotAreUnique() {
        assertEquals(Uniqueness.UNIQUE, UniquenessOf("1220_33")); // Forced Landing (V), Virtual Block 2
        assertEquals(Uniqueness.UNIQUE, UniquenessOf("601_44")); // Flash Of Insight (V), Virtual Block 2
    }

    @Test
    public void FlashOfInsightSecondCopyMayNotBeDeployed() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("first", "601_44"); // Flash Of Insight (V)
                    put("second", "601_44"); // Flash Of Insight (V)
                }},
                new HashMap<>());
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("first"), scn.GetLSCard("second"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("second")));
        scn.LSPlayCard(scn.GetLSCard("first"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("first"));
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("second")));
    }
}
