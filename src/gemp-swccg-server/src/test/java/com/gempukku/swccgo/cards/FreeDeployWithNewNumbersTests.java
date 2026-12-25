package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.*;

/** A card gets a new number each time it goes to a pile or a hand; what it always has (here: deploying free) goes on. */
public class FreeDeployWithNewNumbersTests {
    @Test
    public void TroopersDeployFreeAfterTheirNumberChanged() {
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("storm", "1_194");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        var trooper = scn.GetLSCard("trooper");
        var storm = scn.GetDSCard("storm");
        int trooperBefore = trooper.getCardId(), stormBefore = storm.getCardId();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(trooper);
        scn.MoveCardsToDSHand(storm);
        assertNotEquals(trooperBefore, trooper.getCardId());
        assertNotEquals(stormBefore, storm.getCardId());

        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(storm, site);
        assertAtLocation(site, storm);
        assertEquals(force, scn.GetDSForcePileCount()); //test1: with Vader there the Stormtrooper is free

        scn.SkipToLSTurn(Phase.DEPLOY);
        force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(trooper, site);
        assertAtLocation(site, trooper);
        assertEquals(force, scn.GetLSForcePileCount()); //test2: with Luke there the Rebel Trooper is free
    }
}
