package com.gempukku.swccgo.rules.react;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ReactLimitsTests {
    //Rulebook appendix, 'React':
    //A 'react' to a Force drain cancels it, so there is no second 'react' to that Force drain.
    //Force used is a cost and is not recovered if the 'react' is canceled.
    //When a non-unique card deploys as a 'react' and that is canceled, no copy may deploy as a 'react' that turn.
    //A card that moved or deployed as a 'react' may not take part in another 'react' that turn.

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cz3", "1_6"); //'react' by deploying cards
                    put("talz", "1_31");
                    put("talz2", "1_31");
                    put("wolfman", "1_30"); //may move to an adjacent site as a 'react'
                    put("wolfman2", "1_30");
                    put("cantina", "1_128");
                    put("jp", "7_131"); //Tatooine: Jabba's Palace
                }},
                new HashMap<>() {{
                    put("sense", "1_267");
                    put("vader", "1_168");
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

    private boolean lsActionComesUp(VirtualTableScenario scn, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(card)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void ReactByMovingCancelsForceDrainAndEndsFurtherReacts() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        var marketplace = scn.GetDSStartingLocation();
        var wolfman = scn.GetLSCard("wolfman");
        var wolfman2 = scn.GetLSCard("wolfman2");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(marketplace, wolfman, wolfman2);
        scn.MoveCardsToLocation(cantina, scn.GetDSFiller(1));
        scn.LSActivateForceCheat(3);

        scn.SkipToPhase(Phase.CONTROL);
        int lifeForce = scn.GetLSLifeForceRemaining();
        int force = scn.GetLSForcePileCount();
        scn.DSForceDrainAt(cantina);
        assertTrue(scn.LSCardActionAvailable(wolfman2, "react"));
        scn.LSUseCardAction(wolfman, "react");
        scn.LSChooseCard(cantina);
        assertFalse(lsActionComesUp(scn, wolfman2));

        assertAtLocation(cantina, wolfman);
        assertAtLocation(marketplace, wolfman2);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(lifeForce, scn.GetLSLifeForceRemaining());
        assertTrue(scn.AwaitingLSControlPhaseActions());
    }

    @Test
    public void ReactByTheSameCardOnlyOncePerTurn() {
        //the wolfman moves to the Cantina as a 'react' to a Force drain, then may not 'react' to a battle next door
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        var marketplace = scn.GetDSStartingLocation();
        var wolfman = scn.GetLSCard("wolfman");
        var wolfman2 = scn.GetLSCard("wolfman2");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(marketplace, wolfman, scn.GetLSFiller(1), scn.GetDSFiller(2));
        scn.MoveCardsToLocation(cantina, scn.GetDSFiller(1), scn.GetDSFiller(3));
        scn.LSActivateForceCheat(5);

        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(cantina);
        scn.LSUseCardAction(wolfman, "react");
        scn.LSChooseCard(cantina);
        scn.PassAllResponses();

        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToLocation(cantina, wolfman2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(marketplace);
        assertTrue(scn.LSCardActionAvailable(wolfman2, "react"));
        assertFalse(scn.LSCardActionAvailable(wolfman, "react"));
    }

    @Test
    public void ReactByDeployingMayBeMadeCardByCardInABattle() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        var talz = scn.GetLSCard("talz");
        var talz2 = scn.GetLSCard("talz2");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("cz3"), scn.GetLSFiller(1), scn.GetDSFiller(1));
        scn.MoveCardsToHand(talz, talz2);
        scn.LSActivateForceCheat(8);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(cantina);
        scn.LSUseCardAction(scn.GetLSCard("cz3"));
        scn.LSChooseCard(talz);
        assertTrue(lsActionComesUp(scn, scn.GetLSCard("cz3")));
        scn.LSUseCardAction(scn.GetLSCard("cz3")); //only one card left, so it is chosen automatically
        scn.PassAllResponses();

        assertAtLocation(cantina, talz, talz2);
        assertTrue(scn.IsParticipatingInBattle(talz));
        assertTrue(scn.IsParticipatingInBattle(talz2));
    }

    @Test
    public void ReactByDeployingCanceledStopsOtherCopiesAndKeepsTheCost() {
        var scn = GetScenario();
        var cantina = scn.GetLSCard("cantina");
        var talz = scn.GetLSCard("talz");
        var talz2 = scn.GetLSCard("talz2");
        var sense = scn.GetDSCard("sense");

        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, scn.GetLSCard("cz3"), scn.GetLSFiller(1), scn.GetDSCard("vader"));
        scn.MoveCardsToHand(talz, talz2, scn.GetLSFiller(2), sense);
        scn.LSActivateForceCheat(8);
        scn.EnsureDSForcePile(4);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(cantina);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("cz3"));
        scn.LSChooseCard(talz);
        for (int i = 0; i < 10 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(sense)); ++i) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(sense);
        scn.DSChooseCard(scn.GetDSCard("vader"));

        assertTrue(lsActionComesUp(scn, scn.GetLSCard("cz3")));
        assertTrue(scn.GetLSForcePileCount() < force);
        scn.LSUseCardAction(scn.GetLSCard("cz3")); //the trooper is the only choice, so it is chosen automatically
        scn.PassAllResponses();
        assertAtLocation(cantina, scn.GetLSFiller(2));
        assertFalse(scn.CardsAtLocation(cantina, talz));
        assertEquals(Zone.HAND, talz2.getZone());
    }
}
