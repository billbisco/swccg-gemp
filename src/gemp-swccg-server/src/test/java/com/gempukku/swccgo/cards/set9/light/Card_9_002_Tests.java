package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Combined Fleet Action */
public class Card_9_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("order", "9_2"); // Combined Fleet Action
                    put("tatooine", "1_127"); // Tatooine
                    put("kessel", "1_126"); // Kessel
                    put("camp", "1_131"); // Tatooine: Jawa Camp
                    put("xwing", "1_146"); // X-wing
                    put("frigate", "9_80"); // Nebulon-B Frigate
                    put("sandspeeder", "7_156"); // Sandspeeder
                    put("swoop", "7_151"); // Air-2 Racing Swoop
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("vader", "1_168"); // Darth Vader
                    put("extra", "1_248"); // I Have You Now
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CombinedFleetActionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("order").getBlueprint();

        assertEquals("Combined Fleet Action", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(6, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ADMIRALS_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ADMIRALS_ORDER);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Is the card offered in the pending Light Side choice from a card pile, and may it be chosen? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    private VirtualTableScenario GetTatooineScenario(boolean order) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveLocationToTable(scn.GetLSCard("camp"));
        if (order)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        return scn;
    }

    @Test
    public void CombinedFleetActionReducesPowerOfPlayersStarshipsWithoutBothStarfighterAndCapital() {
        var scn = GetTatooineScenario(false);
        var system = scn.GetLSCard("tatooine");
        var xwing = scn.GetLSCard("xwing");
        var frigate = scn.GetLSCard("frigate");
        var tie = scn.GetDSCard("tie");
        var destroyer = scn.GetDSCard("destroyer");
        scn.MoveCardsToLocation(system, xwing, destroyer);
        int xwingPower = scn.GetPower(xwing);
        int destroyerPower = scn.GetPower(destroyer);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("order"));
        // each player has only one kind, although both kinds are at the system
        assertEquals(xwingPower - 2, scn.GetPower(xwing));
        assertEquals(destroyerPower - 2, scn.GetPower(destroyer));

        scn.MoveCardsToLocation(system, frigate);
        assertEquals(xwingPower, scn.GetPower(xwing));
        assertEquals(4, scn.GetPower(frigate));
        assertEquals(destroyerPower - 2, scn.GetPower(destroyer));

        scn.MoveCardsToLocation(system, tie);
        assertEquals(destroyerPower, scn.GetPower(destroyer));

        // at another system on its own
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), frigate);
        assertEquals(4 - 2, scn.GetPower(frigate));
        assertEquals(xwingPower - 2, scn.GetPower(xwing));
    }

    /** The number of battle destiny Dark may draw at Jawa Camp, after I Have You Now has added two for Luke. */
    private int GetDSBattleDestinyDraws(boolean order, boolean occupied, boolean related) {
        var scn = GetTatooineScenario(order);
        var site = related ? scn.GetLSCard("camp") : scn.GetLSStartingLocation();
        if (occupied)
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("extra"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        if (TK(60, scn.DSCardPlayAvailable(scn.GetDSCard("extra")))) {
            scn.DSPlayCard(scn.GetDSCard("extra"));
            scn.PassAllResponses();
        }
        return Math.min(scn.GetDSBattleDestinyCount(), scn.GetDSBattleDestinyLimit());
    }

    @Test
    public void CombinedFleetActionLimitsOpponentToOneBattleDestinyAtSitesRelatedToSystemsYouOccupy() {
        assertEquals(3, GetDSBattleDestinyDraws(false, true, true));
        assertEquals(1, GetDSBattleDestinyDraws(true, true, true));
        assertEquals(3, GetDSBattleDestinyDraws(true, false, true));
        assertEquals(3, GetDSBattleDestinyDraws(true, true, false));
    }

    @Test
    public void CombinedFleetActionDeploysCombatVehicleFromReserveDeckOncePerDeployPhase() {
        var scn = GetTatooineScenario(true);
        var order = scn.GetLSCard("order");
        var sandspeeder = scn.GetLSCard("sandspeeder");
        scn.MoveCardsToBottomOfLSReserveDeck(sandspeeder, scn.GetLSCard("swoop"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.LSUseCardAction(order, "Deploy combat vehicle");
        assertTrue(LSMayChoose(scn, sandspeeder));
        assertFalse(LSMayChoose(scn, scn.GetLSCard("swoop"))); // a transport vehicle
        scn.LSChooseCard(sandspeeder);
        scn.LSChooseCard(scn.GetLSCard("camp"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("camp"), sandspeeder);

        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(order));
    }

    private static boolean TK(int n, boolean b) { System.out.println("\nTK 9_2 " + n + " " + b); return b; }
}
