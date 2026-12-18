package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Two Light Utinni Effects that retrieve when their target reaches them.
 * <ul>
 *   <li>Our Most Desperate Hour (1_58): "Deploy on Alderaan. Target one Rebel at Tatooine. When Target reaches Utinni
 *   Effect, retrieve one lost Force for each Force-Attuned character you have on table, two for each Force-Sensitive or
 *   Jedi." Luke Skywalker (1_19, ability 4) pilots the Millennium Falcon (1_143) at Tatooine (1_127) and is the target;
 *   the Falcon makes the hyperspeed jump to Alderaan (1_121). Force-Sensitive is ability 4 or 5, Force-Attuned ability 3.
 *   On table besides Luke: Obi-Wan Kenobi (1_21, Jedi) and BoShek (1_4, ability 4) or Leia Organa (1_17, ability 3).</li>
 *   <li>The First Transport Is Away! (3_39): "Deploy on any system (except Hoth). Target a Medium Transport at a Hoth
 *   site. When reached by target: Retrieve X Force, where X = twice the number of passengers." It deploys on Ord Mantell
 *   (3_64) targeting Luminous (9_77, a Medium Transport) at Hoth: Echo Docking Bay (3_59) with Rebel Troopers (1_28)
 *   aboard as passengers. Luminous takes off to Hoth (3_55), then jumps to Ord Mantell.</li>
 * </ul>
 * 10 filler cards are in Light's Lost Pile to be retrieved.
 */
final class UtinniRetrievalTable {
    private UtinniRetrievalTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hour", "1_58");
                    put("alderaan", "1_121");
                    put("tatooine", "1_127");
                    put("falcon", "1_143");
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("boshek", "1_4");
                    put("leia", "1_17");
                    put("first", "3_39");
                    put("luminous", "9_77");
                    put("hoth", "3_55");
                    put("ord", "3_64");
                    put("dockingBay", "3_59");
                    put("trooper1", "1_28");
                    put("trooper2", "1_28");
                    put("trooper3", "1_28");
                }},
                new HashMap<>(),
                30, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** 10 cards into Light's Lost Pile. */
    static void fillLostPile(VirtualTableScenario scn) {
        for (int i = 21; i <= 30; i++)
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(i));
        assertEquals(10, scn.GetLSLostPileCount());
    }

    /**
     * Luke pilots the Falcon at Tatooine; the given other characters stand at Light's starting site. Our Most Desperate
     * Hour deploys on Alderaan targeting Luke, then the Falcon jumps to Alderaan in the move phase.
     */
    static void desperateHour(VirtualTableScenario scn, PhysicalCardImpl... others) {
        var hour = scn.GetLSCard("hour");
        var alderaan = scn.GetLSCard("alderaan");
        var tatooine = scn.GetLSCard("tatooine");
        var falcon = scn.GetLSCard("falcon");
        var luke = scn.GetLSCard("luke");
        scn.MoveLocationToTable(alderaan);
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, falcon);
        scn.BoardAsPilot(falcon, luke);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), others);
        scn.MoveCardsToLSHand(hour);
        fillLostPile(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSPlayCard(hour);
        scn.LSChooseCard(alderaan);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(alderaan, hour));

        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(falcon, "hyperspeed");
        scn.LSChooseCard(alderaan);
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(alderaan, falcon));
    }

    /**
     * Luminous at Hoth: Echo Docking Bay with the given Rebel Troopers aboard as passengers. In Light's deploy phase The
     * First Transport Is Away! deploys on Ord Mantell targeting Luminous (X is set then); Luminous takes off to Hoth that
     * turn and jumps to Ord Mantell next turn.
     */
    static void firstTransport(VirtualTableScenario scn, PhysicalCardImpl... passengers) {
        var first = scn.GetLSCard("first");
        var luminous = scn.GetLSCard("luminous");
        var hoth = scn.GetLSCard("hoth");
        var ord = scn.GetLSCard("ord");
        scn.MoveLocationToTable(scn.GetLSCard("dockingBay"));
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(ord);
        scn.MoveCardsToLocation(scn.GetLSCard("dockingBay"), luminous);
        scn.BoardAsPassenger(luminous, passengers);
        scn.MoveCardsToLSHand(first);
        fillLostPile(scn);

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(4);
        scn.LSPlayCard(first);
        scn.LSChooseCard(ord);
        scn.LSChooseCard(luminous);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(ord, first));

        scn.SkipToPhase(Phase.MOVE);
        scn.LSUseCardAction(luminous, "Take off");
        scn.LSChooseCard(hoth);
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(hoth, luminous));

        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSUseCardAction(luminous, "hyperspeed");
        scn.LSChooseCard(ord);
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(ord, luminous));
    }
}
