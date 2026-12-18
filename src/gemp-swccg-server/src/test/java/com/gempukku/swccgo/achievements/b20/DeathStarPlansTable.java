package com.gempukku.swccgo.achievements.b20;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Death Star Plans (1_46, Light Utinni Effect): "Deploy on any Death Star site (except docking bay). Target one of your
 * droids (not on Death Star). When target reaches Utinni Effect, 'steal' plans. If target then moves to any Yavin 4
 * site, draw 3 destiny. Retrieve that much lost Force. Lose Utinni Effect." Bothan Spy (7_5): "May be targeted (instead
 * of a droid) by Death Star Plans ... adds one destiny to Force retrieved with Death Star Plans."
 * <p>
 * The target walks Yavin 4: Docking Bay (1_136) -&gt; Death Star: Docking Bay (1_124) -&gt; Death Star: Trash Compactor
 * (1_125, where the plans are, so they are stolen) -&gt; Death Star: Docking Bay -&gt; Yavin 4: Docking Bay, using the
 * docking bays' transit. R2-X2 (1_24) is the droid.
 */
final class DeathStarPlansTable {
    private DeathStarPlansTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("spy", "7_5");
                    put("droid", "1_24");
                    put("plans", "1_46");
                    put("ds_site", "1_125");
                    put("ds_db", "1_124");
                    put("yavin_db", "1_136");
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /** The three sites on table, {@code target} at Yavin 4: Docking Bay, the plans in Light's hand. */
    static void setUp(VirtualTableScenario scn, PhysicalCardImpl target) {
        scn.MoveLocationToTable(scn.GetLSCard("ds_db"));
        scn.MoveLocationToTable(scn.GetLSCard("ds_site"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin_db"));
        scn.MoveCardsToLocation(scn.GetLSCard("yavin_db"), target);
        scn.MoveCardsToLSHand(scn.GetLSCard("plans"));
    }

    /**
     * Light deploys Death Star Plans targeting {@code target}, which then steals the plans and carries them back to Death
     * Star: Docking Bay. Ends in Light's move phase with the target there.
     */
    static void stealThePlansWith(VirtualTableScenario scn, PhysicalCardImpl target) {
        var plans = scn.GetLSCard("plans");
        var dsSite = scn.GetLSCard("ds_site");
        var dsDb = scn.GetLSCard("ds_db");
        var yavinDb = scn.GetLSCard("yavin_db");

        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(plans);
        scn.LSChooseCard(dsSite);
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dsSite, plans));

        scn.SkipToLSTurn(Phase.MOVE); // Yavin 4: Docking Bay -> Death Star: Docking Bay
        scn.LSUseCardAction(yavinDb);
        scn.LSChooseCard(dsDb);
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        scn.SkipToDSTurn();

        scn.SkipToLSTurn(Phase.MOVE); // Death Star: Docking Bay -> Trash Compactor: the plans are stolen
        scn.LSUseCardAction(target);
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        scn.SkipToDSTurn();

        scn.SkipToLSTurn(Phase.MOVE); // Trash Compactor -> Death Star: Docking Bay
        scn.LSUseCardAction(target);
        scn.LSChooseCard(dsDb);
        scn.PassAllResponses();
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.CardsAtLocation(dsDb, target));
    }

    /** 7 cards in Light's Lost Pile, and destiny 0, 1, 2, 3 on top of the Reserve Deck (0 drawn first). */
    static void prepareRetrieval(VirtualTableScenario scn) {
        for (int i = 0; i < 7; i++)
            scn.MoveCardsToTopOfLSLostPile(scn.GetTopOfLSForcePile());
        assertEquals(7, scn.GetLSLostPileCount());
        scn.PrepareLSDestiny(3);
        scn.PrepareLSDestiny(2);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(0);
    }

    /** The target carries the plans from Death Star: Docking Bay to Yavin 4: Docking Bay. */
    static void carryThePlansHome(VirtualTableScenario scn, PhysicalCardImpl target) {
        scn.LSUseCardAction(scn.GetLSCard("ds_db"));
        scn.LSChooseCard(scn.GetLSCard("yavin_db"));
        scn.LSChooseCard(target);
        scn.PassAllResponses();
        scn.PassAllResponses();
        assertTrue(scn.CardsAtLocation(scn.GetLSCard("yavin_db"), target));
    }
}
