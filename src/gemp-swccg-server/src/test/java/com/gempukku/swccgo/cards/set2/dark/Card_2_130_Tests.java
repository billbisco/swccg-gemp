package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_2_130_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kessel", "1_126");
                }},
                new HashMap<>() {{
                    put("ignition", "2_130");
                    put("deathstar", "2_143");
                    put("laser", "2_161");
                    put("corridor", "1_284");
                    put("bay", "1_285");
                    put("warroom", "1_287");
                    put("core", "1_283");
                    put("gunner1", "2_86");
                    put("gunner2", "2_86");
                    put("gunner3", "2_86");
                }},
                20, 20,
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
    public void CommencePrimaryIgnitionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ignition").getBlueprint();

        assertEquals("Commence Primary Ignition", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EPIC_EVENT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The Death Star with four sites orbits Kessel (no sites, so X and Z are 0); each gunner on it adds 2 to the total. Returns whether Kessel is 'blown away'. */
    private boolean BlowsAwayKessel(VirtualTableScenario scn, int gunners, boolean emptyReserveDeck, int destiny) {
        var kessel = scn.GetLSCard("kessel");
        var ignition = scn.GetDSCard("ignition");
        var deathstar = scn.GetDSCard("deathstar");
        var laser = scn.GetDSCard("laser");
        var corridor = scn.GetDSCard("corridor");
        var bay = scn.GetDSCard("bay");
        var warroom = scn.GetDSCard("warroom");
        var core = scn.GetDSCard("core");
        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(kessel);
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(bay);
        scn.MoveLocationToTable(warroom);
        scn.MoveLocationToTable(core);
        scn.AttachCardsTo(deathstar, laser);
        deathstar.setSystemOrbited(Title.Kessel);
        for (int i = 1; i <= gunners; ++i) scn.MoveCardsToLocation(warroom, scn.GetDSCard("gunner" + i));
        scn.MoveCardsToDSHand(ignition);
        scn.SkipToPhase(Phase.CONTROL);
        if (emptyReserveDeck) scn.DSActivateForceCheat(scn.GetDSReserveDeckCount());
        else scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(ignition);
        scn.PassAllResponses();
        if (scn.AwaitingLSForceLossPayment()) scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return kessel.isBlownAway();
    }

    @Test
    public void CommencePrimaryIgnitionSucceedsIfTotalIsMoreThanEight() {
        var scn = GetScenario();
        //test1: 5 + 4 sites
        //test2: 1 + 4 sites + 6
        assertTrue(BlowsAwayKessel(scn, 0, false, 5)); //test1
        assertTrue(BlowsAwayKessel(GetScenario(), 3, false, 1)); //test2
    }

    @Test
    public void CommencePrimaryIgnitionFailsIfTotalIsEightAndIsUsed() {
        var scn = GetScenario();
        var ignition = scn.GetDSCard("ignition");

        assertFalse(BlowsAwayKessel(scn, 0, false, 4));
        assertTrue(scn.GetDSUsedPile().contains(ignition));
    }

    @Test
    public void CommencePrimaryIgnitionFailsIfDestinyDrawFails() {
        var scn = GetScenario();
        //test1: 4 sites + 6 would be enough, but there is no card to draw
        assertFalse(BlowsAwayKessel(scn, 3, true, 0)); //test1
    }
}
