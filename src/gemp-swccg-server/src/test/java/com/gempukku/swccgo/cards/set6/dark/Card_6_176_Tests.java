package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_176_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("speeder", "3_069"); //maneuver 4
                }},
                new HashMap<>()
                {{
                    put("cannon", "6_176"); //Double Laser Cannon
                    put("barge", "6_172"); //Jabba's Sail Barge
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private boolean speederHitWithDestiny(int destiny) {
        var scn = GetScenario();

        var speeder = scn.GetLSCard("speeder");
        var cannon = scn.GetDSCard("cannon");
        var barge = scn.GetDSCard("barge");
        var warrior = scn.GetDSFiller(1);
        var site = scn.GetDSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLocation(site, barge, speeder);
        scn.BoardAsPassenger(barge, warrior);
        scn.AttachCardsTo(barge, cannon);
        scn.EnsureDSForcePile(6);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        int force = scn.GetDSForcePileCount();

        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(cannon, "Fire");
        scn.DSChooseCard(warrior);
        scn.DSChooseCard(speeder);
        scn.PassAllResponses();

        assertEquals(4, scn.GetDefense(speeder));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        return speeder.isHit();
    }

    @Test
    public void DoubleLaserCannonHitsWhenDestinyPlusTwoIsMoreThanDefenseValue() {
        assertTrue(speederHitWithDestiny(3));
    }

    @Test
    public void DoubleLaserCannonMissesWhenDestinyPlusTwoEqualsDefenseValue() {
        assertFalse(speederHitWithDestiny(2));
    }
}
