package com.gempukku.swccgo.cards.set223.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.communication.GameStateListener;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_042_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("passage", "223_042");
                    put("tapes", "203_14");
                    put("r2", "2_14");
                    put("falcon", "220_7");
                    put("han", "224_16");
                    put("plainHan", "1_11");
                    put("leia", "1_17");
                    put("dodonna", "1_10");
                    put("luke", "1_19");
                    put("system", "1_126");
                    put("system2", "1_121");
                }},
                new HashMap<>()
                {{
                    put("shadow", "102_8");
                }},
                10,
                10,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /**
     * Records the game messages sent from now on (the replay of earlier messages on registration is discarded).
     */
    private List<String> RecordMessages(VirtualTableScenario scn) {
        List<String> messages = new ArrayList<>();
        GameStateListener listener = (GameStateListener) Proxy.newProxyInstance(GameStateListener.class.getClassLoader(),
                new Class<?>[]{GameStateListener.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "sendMessage": messages.add((String) args[0]); return null;
                        case "hashCode": return System.identityHashCode(proxy);
                        case "equals": return proxy == args[0];
                        case "toString": return "message recorder";
                    }
                    Class<?> type = method.getReturnType();
                    if (type == boolean.class) return false;
                    if (type == int.class) return 0;
                    if (type == long.class) return 0L;
                    return null;
                });
        scn.game().addGameStateListener(scn.LS, listener);
        messages.clear();
        return messages;
    }

    @Test
    public void PassageToTheAlderaanSystemStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("passage").getBlueprint();
        
        assertEquals("Passage To The Alderaan System", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void PassageReshufflesReserveDeckWhenNoFalconOrHanFound() {
        //"...from hand and/or Reserve Deck; reshuffle": the Reserve Deck is reshuffled after searching it, even if nothing is found
        var scn = GetScenario();

        var passage = scn.GetLSCard("passage");

        scn.StartGame();

        scn.MoveCardsToLSSideOfTable(passage);

        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(passage, "Deploy Falcon and Han"));

        var messages = RecordMessages(scn);
        scn.LSUseCardAction(passage, "Deploy Falcon and Han");
        //no Falcon or Han: both players may verify the Reserve Deck after the unsuccessful search
        assertTrue(scn.LSDecisionAvailable("Verify Reserve Deck"));
        assertTrue(scn.DSDecisionAvailable("Verify Reserve Deck"));
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();

        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertEquals(1, messages.stream().filter(m -> m.startsWith(VirtualTableScenario.LS + " shuffles Reserve Deck")).count());
    }

    @Test
    public void PassageToTheAlderaanSystemDeploysOnlyIfStolenDataTapesOnTable() {
        var scn = GetScenario();
        var passage = scn.GetLSCard("passage");
        var r2 = scn.GetLSCard("r2");

        scn.StartGame();
        scn.MoveCardsToLSHand(passage);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), r2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(passage));

        scn.AttachCardsTo(r2, scn.GetLSCard("tapes"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(passage);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, passage);
    }

    @Test
    public void PassageToTheAlderaanSystemTakesAGeneralOrSenatorIntoHandTwicePerGame() {
        var scn = GetScenario();
        //test1: a senator (Leia) and a general (Dodonna) may be chosen, not Luke
        //test2: twice, but not a third time

        var passage = scn.GetLSCard("passage");
        var leia = scn.GetLSCard("leia");
        var dodonna = scn.GetLSCard("dodonna");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(passage);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(leia, dodonna, scn.GetLSCard("luke"));
        scn.LSUseCardAction(passage, "Take card into hand");
        assertEquals(2, scn.LSGetSelectableCount()); //test1
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertInHand(leia);

        scn.DSPass();
        scn.LSUseCardAction(passage, "Take card into hand");
        scn.LSChooseCard(dodonna);
        scn.PassAllResponses();
        assertInHand(dodonna); //test2

        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(passage)); //test2
    }

    @Test
    public void PassageToTheAlderaanSystemDeploysFalconForOneLessAndHanTogether() {
        var scn = GetScenario();
        //test1: Falcon from hand and Han from Reserve Deck; Premiere Han may not be chosen
        //test2: Falcon costs 1 less, Han his full deploy cost
        //test3: once per game

        var passage = scn.GetLSCard("passage");
        var falcon = scn.GetLSCard("falcon");
        var han = scn.GetLSCard("han");
        var system = scn.GetLSCard("system");

        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLSSideOfTable(passage);
        scn.MoveCardsToLSHand(falcon, scn.GetLSCard("plainHan"));
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(han);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(passage, "Deploy Falcon and Han");
        scn.LSChooseCard(falcon);
        scn.LSChooseCards(falcon, han); //test1
        scn.PassAllResponses();
        scn.LSChooseCard(system);
        scn.PassAllResponses();
        assertAtLocation(system, falcon);
        assertTrue(scn.IsAboardAsPilot(falcon, han)); //test1
        assertEquals(force - 2 - 3, scn.GetLSForcePileCount()); //test2

        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(passage, "Deploy Falcon and Han")); //test3
    }

    @Test
    public void PassageToTheAlderaanSystemMakesFalconImmuneToGravityShadow() {
        //test1: without the Effect, Dark Side may play Gravity Shadow on the moving Falcon
        //test2: with it, not
        assertTrue(GravityShadowPlayable(false)); //test1
        assertFalse(GravityShadowPlayable(true)); //test2
    }

    private boolean GravityShadowPlayable(boolean passageOnTable) {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var system = scn.GetLSCard("system");
        var system2 = scn.GetLSCard("system2");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveLocationToTable(system2);
        if (passageOnTable)
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("passage"));
        scn.MoveCardsToDSHand(scn.GetDSCard("shadow"));
        scn.MoveCardsToLocation(system, falcon);
        scn.BoardAsPilot(falcon, scn.GetLSCard("han"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.LSMoveCard(falcon, system2);
        scn.PassResponses("Use 1 Force");
        scn.DSExpectDecision("Optional responses");
        return scn.DSActionAvailable("Target pilot character aboard");
    }
}
