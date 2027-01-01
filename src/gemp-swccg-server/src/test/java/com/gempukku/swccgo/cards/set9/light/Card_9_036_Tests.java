package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_36");
                    put("home", "9_74");
                    put("ackbar", "9_6");
                    put("rendezvous", "7_123");
                }},
                new HashMap<>() {{
                    put("alter", "1_234");
                    put("vader", "1_168");
                    put("cantina", "1_290");
                }},
                15, 15,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void LaunchingTheAssaultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void LaunchingTheAssaultDeploysOnSystemAndTakesHomeOneIntoHandOncePerGame() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var home = scn.GetLSCard("home");
        var tibrin = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.MoveCardsToBottomOfOwnReserveDeck(home);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(card, scn.GetLSStartingLocation());
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), card));
        scn.DSPass();
        scn.LSUseCardAction(card);
        scn.LSChooseCard(home);
        scn.PassAllResponses();
        assertInHand(home);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(card));
    }

    private int DrainAtTibrinWithHomeOne(VirtualTableScenario scn, boolean withPilot) {
        var home = scn.GetLSCard("home");
        scn.StartGame();
        var tibrin = scn.GetLSStartingLocation();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(tibrin, home);
        if (withPilot) {
            scn.BoardAsPilot(home, scn.GetLSCard("ackbar"));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(tibrin);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void LaunchingTheAssaultAddsOneToForceDrainWhereStarCruiserIsPilotedByCharacter() {
        //test1: Home One with Admiral Ackbar piloting: 1 + 1
        //test2: only its permanent pilots: 1
        assertEquals(2, DrainAtTibrinWithHomeOne(GetScenario(), true)); //test1
        assertEquals(1, DrainAtTibrinWithHomeOne(GetScenario(), false)); //test2
    }

    @Test
    public void LaunchingTheAssaultIsCanceledWhenRendezvousPointOnTable() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        scn.StartGame();
        scn.AttachCardsTo(scn.GetLSStartingLocation(), card);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), card));
        scn.MoveLocationToTable(scn.GetLSCard("rendezvous"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, card);
    }

    @Test
    public void LaunchingTheAssaultIsImmuneToAlter() {
        var scn = GetScenario();
        var alter = scn.GetDSCard("alter");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
