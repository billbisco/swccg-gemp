package com.gempukku.swccgo.rules.layout;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;

public class StarshipSitesTests {
    //Starship and vehicle sites
    //Non-unique sites are lost if their starship or vehicle leaves table. Unique sites (Executor: Main Corridor) operate
    //independently of the starship and do not leave play even if it does.

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sandcrawler", "1_150");
                    put("loadingBay", "2_66");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("executor", "4_167");
                    put("mainCorridor", "4_162");
                    put("trooper", "1_194");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void makeLost(VirtualTableScenario scn, PhysicalCardImpl card) {
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSExecuteAdHocEffect(card, new LoseCardFromTableEffect(new TopLevelGameTextAction(card, scn.DS, card.getCardId()), card));
        scn.PassAllResponses();
        scn.PassCardLeavingTable();
    }

    @Test
    public void UniqueStarshipSiteStaysWhenStarshipIsLost() {
        var scn = GetScenario();
        var executor = scn.GetDSCard("executor");
        var mainCorridor = scn.GetDSCard("mainCorridor");
        var trooper = scn.GetDSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), executor);
        scn.MoveLocationToTable(mainCorridor);
        scn.MoveCardsToLocation(mainCorridor, trooper);

        makeLost(scn, executor);
        assertInZone(Zone.LOST_PILE, executor);
        assertInZone(Zone.LOCATIONS, mainCorridor);
        assertAtLocation(mainCorridor, trooper);
    }

    @Test
    public void NonUniqueVehicleSiteIsLostWithVehicle() {
        var scn = GetScenario();
        var sandcrawler = scn.GetLSCard("sandcrawler");
        var loadingBay = scn.GetLSCard("loadingBay");
        var rebel = scn.GetLSCard("rebel");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), sandcrawler);
        scn.MoveLocationToTable(loadingBay);
        loadingBay.setRelatedStarshipOrVehicle(sandcrawler);
        scn.MoveCardsToLocation(loadingBay, rebel);

        makeLost(scn, sandcrawler);
        for (int i = 0; i < 2; ++i) {
            scn.LSExpectDecision("Lost Pile");
            scn.LSDecided(scn.LSGetCardChoices().getFirst());
            scn.PassAllResponses();
        }
        assertInZone(Zone.LOST_PILE, sandcrawler, loadingBay, rebel);
    }
}
