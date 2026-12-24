package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_2_028_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_28");
                    put("luke", "1_19");
                    put("cantina", "1_128");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("seeker", "1_321");
                    put("vader", "1_168");
                }},
                15, 15,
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
    public void RemoteStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Deploys the card, passes the opponent's action, and returns how much Force that used. The target is null for a card that deploys on table. */
    private int LSForceSpentToDeploy(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        int before = scn.GetLSForcePileCount();
        scn.LSDeployCard(card);
        if (target != null) {
            scn.LSChooseCard(target);
        }
        scn.PassAllResponses();
        scn.DSPass();
        return before - scn.GetLSForcePileCount();
    }

    @Test
    public void RemoteDeploysAtAnySiteAndMovesLikeACharacterForOneForceEach() {
        var scn = GetScenario();
        var remote = scn.GetLSCard("card");
        var cantina = scn.GetLSCard("cantina");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLSHand(remote);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        assertEquals(1, LSForceSpentToDeploy(scn, remote, cantina));
        assertAtLocation(cantina, remote);
        scn.SkipToPhase(Phase.MOVE);
        int before = scn.GetLSForcePileCount();
        scn.LSMoveCard(remote, site);
        scn.PassAllResponses();
        assertAtLocation(site, remote);
        assertEquals(1, before - scn.GetLSForcePileCount());
    }

    private void RemoteWithLukeAndSeeker(VirtualTableScenario scn) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
    }

    @Test
    public void RemoteAddsOneToPowerOfCharacterPresentOnceForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: any character present may be chosen, not one elsewhere
        //test2: power +1 this turn only
        //test3: only one of its actions each control phase
        var remote = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        RemoteWithLukeAndSeeker(scn);
        int power = scn.GetPower(luke);
        int forfeit = scn.GetForfeit(luke);
        scn.LSUseCardAction(remote, "power +1");
        assertTrue(scn.LSHasCardChoicesAvailable(luke, scn.GetDSCard("vader"))); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("han")));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(power + 1, scn.GetPower(luke)); //test2
        assertEquals(forfeit, scn.GetForfeit(luke));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(remote)); //test3
        scn.SkipToDSTurn();
        assertEquals(power, scn.GetPower(luke)); //test2
    }

    @Test
    public void RemoteAddsOneToForfeitOfCharacterPresent() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        RemoteWithLukeAndSeeker(scn);
        int power = scn.GetPower(luke);
        int forfeit = scn.GetForfeit(luke);
        scn.LSUseCardAction(scn.GetLSCard("card"), "forfeit +1");
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(forfeit + 1, scn.GetForfeit(luke));
        assertEquals(power, scn.GetPower(luke));
    }

    @Test
    public void RemoteUsesTwoForceToCancelSeekerPresent() {
        var scn = GetScenario();
        var remote = scn.GetLSCard("card");
        var seeker = scn.GetDSCard("seeker");
        RemoteWithLukeAndSeeker(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), seeker);
        scn.SkipToLSTurn(Phase.CONTROL);
        int before = scn.GetLSForcePileCount();
        scn.LSUseCardAction(remote, "Cancel a seeker");
        scn.LSChooseCard(seeker);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, seeker);
        assertEquals(2, before - scn.GetLSForcePileCount());
    }
}
