package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_3_120_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("speeder", "1_149");
                    put("speeder2", "3_69");
                    put("ridge", "3_62");
                    put("trench", "3_63");
                    put("driver", "1_28");
                }},
                new HashMap<>() {{
                    put("landing", "3_120");
                    put("plains", "3_148");
                    put("walker", "3_155");
                    put("gun", "3_158");
                    put("empty", "3_154");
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
    public void CrashLandingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("landing").getBlueprint();

        assertEquals("Crash Landing", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario WalkerAtRidge(boolean weapon, String speederSite) {
        var scn = GetScenario();
        scn.StartGame();
        for (String name : new String[]{"trench", "ridge"})
        scn.MoveLocationToTable(scn.GetLSCard(name));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetDSCard("walker"));
        if (weapon)
        scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("gun"));
        scn.MoveCardsToLocation(speederSite.equals("plains") ? scn.GetDSCard("plains") : speederSite.isEmpty() ? scn.GetDSStartingLocation() : scn.GetLSCard(speederSite), scn.GetLSCard("speeder"));
        scn.MoveCardsToDSHand(scn.GetDSCard("landing"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    private void Play(VirtualTableScenario scn, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("landing"));
        scn.DSChooseCard(scn.GetDSCard("walker"));
        scn.DSChooseCard(scn.GetLSCard("speeder"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("landing"));
    }

    @Test
    public void CrashLandingCrashesVehicleAtSameOrAdjacentSiteIfDestinyIsMoreThanThree() {
        //test1: same site; test2: adjacent site; test3: destiny 3 fails
        var scn = WalkerAtRidge(false, "ridge");
        Play(scn, 4);
        assertTrue(scn.GetLSCard("speeder").isCrashed()); //test1
        scn = WalkerAtRidge(false, "plains");
        Play(scn, 4);
        assertTrue(scn.GetLSCard("speeder").isCrashed()); //test2
        scn = WalkerAtRidge(false, "ridge");
        Play(scn, 3);
        assertFalse(scn.GetLSCard("speeder").isCrashed()); //test3
    }

    @Test
    public void CrashLandingAddsOneToDestinyIfWalkerHasVehicleWeapon() {
        //test1: 3 + 1; test2: 2 + 1 fails
        var scn = WalkerAtRidge(true, "ridge");
        Play(scn, 3);
        assertTrue(scn.GetLSCard("speeder").isCrashed()); //test1
        scn = WalkerAtRidge(true, "ridge");
        Play(scn, 2);
        assertFalse(scn.GetLSCard("speeder").isCrashed()); //test2
    }

    @Test
    public void CrashLandingNeedsVehicleWithinReachOfPilotedWalker() {
        //test1: vehicle at an unrelated site; test2: walker without a pilot
        var scn = WalkerAtRidge(false, "");
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("landing"))); //test1
        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("empty"), scn.GetLSCard("speeder"));
        scn.MoveCardsToDSHand(scn.GetDSCard("landing"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("landing"))); //test2
    }
}
