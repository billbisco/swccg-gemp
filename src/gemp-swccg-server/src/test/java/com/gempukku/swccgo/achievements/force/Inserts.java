package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Shared steps for insert-card achievements. The insert is deployed for real. The Reserve Deck shuffle will not
 * leave an insert on top, so the other cards are moved off. Deploying a trooper that was already in hand is the
 * effect that reveals it.
 */
final class Inserts {
    private Inserts() {
    }

    static VirtualTableScenario open(HashMap<String, String> light, HashMap<String, String> dark) {
        return new VirtualTableScenario(
                light,
                dark,
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Dark deploys {@code insert} into Light's Reserve Deck and the insert resolves. */
    static void darkResolves(VirtualTableScenario scn, PhysicalCardImpl insert) {
        var trooper = scn.GetDSFiller(1);
        scn.MoveCardsToHand(insert, trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.DSDeployCard(insert);
        scn.PassAllResponses();
        leaveOnlyInsert(scn, scn.LS, true);
        assertEquals(1, scn.gameState().getReserveDeck(scn.LS, false).size());
        scn.LSPass();
        scn.PassAllResponses();
        scn.DSDeployCard(trooper);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
    }

    /** Light deploys {@code insert} into Dark's Reserve Deck and the insert resolves. */
    static void lightResolves(VirtualTableScenario scn, PhysicalCardImpl insert) {
        var trooper = scn.GetLSFiller(1);
        scn.MoveCardsToHand(insert, trooper);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.LSDeployCard(insert);
        scn.PassAllResponses();
        leaveOnlyInsert(scn, scn.DS, false);
        assertEquals(1, scn.gameState().getReserveDeck(scn.DS, false).size());
        scn.DSPass();
        scn.PassAllResponses();
        scn.LSDeployCard(trooper);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
    }

    /**
     * Dark inserts {@code insert}. {@code canceler} is put on Light's side of the table only after that deploy, then a
     * trooper deploy reveals the insert so the canceler cancels the reveal.
     */
    static void lightCancels(VirtualTableScenario scn, PhysicalCardImpl insert, PhysicalCardImpl canceler) {
        var trooper = scn.GetDSFiller(1);
        scn.MoveCardsToHand(insert, trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.DSDeployCard(insert);
        scn.PassAllResponses();
        leaveOnlyInsert(scn, scn.LS, true);
        assertEquals(1, scn.gameState().getReserveDeck(scn.LS, false).size());
        scn.MoveCardsToLSSideOfTable(canceler);
        scn.LSPass();
        scn.PassAllResponses();
        scn.DSDeployCard(trooper);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
    }

    /** Moves every non-insert card off that player's Reserve Deck. The insert stays, and is then on top. */
    private static void leaveOnlyInsert(VirtualTableScenario scn, String owner, boolean light) {
        var reserve = scn.gameState().getReserveDeck(owner, false);
        var copy = new ArrayList<PhysicalCardImpl>();
        for (var card : reserve)
            copy.add((PhysicalCardImpl) card);
        for (var card : copy) {
            if (card.isInserted())
                continue;
            if (light)
                scn.MoveCardsToTopOfLSUsedPile(card);
            else
                scn.MoveCardsToTopOfDSUsedPile(card);
        }
    }
}
