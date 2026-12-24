package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_204_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("dunes", "1_130"); // Tatooine: Dune Sea
                }},
                new HashMap<>() {{
                    put("holocam", "1_204"); // Observation Holocam
                    put("vader", "1_168");
                    put("storm", "1_194");
                    put("storm2", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ObservationHolocamStatsAreCorrect() {
        /**
         * Title: Observation Holocam
         * Side: Dark
         * Type: Device
         * Uniqueness: UNRESTRICTED
         * Destiny: 3
         * Icons: Device
         * Keywords: Deploys On Location, Deploys On Site
         * Set: Premiere Limited
         * Lore: Remote surveillance viewers with droid controllers supplement security. Can activate alarms and automated weapons when needed, bringing help to endangered locations.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("holocam").getBlueprint();

        assertEquals("Observation Holocam", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals("Remote surveillance viewers with droid controllers supplement security. Can activate alarms and automated weapons when needed, bringing help to endangered locations.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ObservationHolocamAddsPowerOfOneCharacterAtAdjacentSiteOncePerBattle() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("dunes"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSStartingLocation(), scn.GetLSCard("dunes")));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("holocam"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("ben"));
        scn.MoveCardsToLocation(scn.GetLSCard("dunes"), scn.GetDSCard("storm"), scn.GetDSCard("storm2"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("holocam"));
        scn.DSChooseCard(scn.GetDSCard("storm"));
        scn.PassAllResponses();
        scn.LSPass();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("holocam")));
    }
}
