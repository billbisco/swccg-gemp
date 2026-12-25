package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.communication.GameStateListener;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_210_043_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>()
                {{
                    put("luke", "1_19");
                }},
                new HashMap<>()
                {{
                    put("terminal", "210_043");
                    put("terminal2", "210_43");
                    put("comlink", "1_201");
                    put("comlink2", "1_201");
                    put("bolt", "1_205");
                    put("droid", "2_99");
                    put("vader", "1_168");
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
        scn.game().addGameStateListener(scn.DS, listener);
        messages.clear();
        return messages;
    }

    @Test
    public void DeathStarReactorTerminalVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("terminal").getBlueprint();
        
        assertEquals("Death Star Reactor Terminal", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DeathStarReactorTerminalReshufflesReserveDeckWhenNoDeviceFound() {
        //"may deploy a device ... from Lost Pile or Reserve Deck (reshuffle)": the Reserve Deck is reshuffled after searching it
        var scn = GetScenario();

        var terminal = scn.GetDSCard("terminal");

        scn.StartGame();

        scn.MoveCardsToDSSideOfTable(terminal);

        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardActionAvailable(terminal, "Deploy device from Reserve Deck"));

        var messages = RecordMessages(scn);
        scn.DSUseCardAction(terminal, "Deploy device from Reserve Deck");
        //no device: both players may verify the Reserve Deck after the unsuccessful search
        assertTrue(scn.DSDecisionAvailable("Verify Reserve Deck"));
        assertTrue(scn.LSDecisionAvailable("Verify Reserve Deck"));
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();

        assertEquals(1, messages.stream().filter(m -> m.startsWith(VirtualTableScenario.DS + " shuffles Reserve Deck")).count());
    }

    /** Death Star Reactor Terminal on table and a Comlink on Vader, in Dark Side's deploy phase. */
    private void SetUpTerminal(VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("terminal"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("droid"));
        scn.EnsureDSForcePile(5);
    }

    @Test
    public void DeathStarReactorTerminalVIsUnique() {
        var scn = GetScenario();
        SetUpTerminal(scn);
        scn.MoveCardsToDSHand(scn.GetDSCard("terminal2"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("terminal2")));
    }

    @Test
    public void DeathStarReactorTerminalVPeeksAtAsManyCardsAsYouHaveDevicesOnTableAndTakesOne() {
        var scn = GetScenario();
        //test1: without a device on table there is nothing to peek at
        //test2: with two devices, two cards are seen and one goes to hand
        //test3: once per turn, whichever choice was used

        var terminal = scn.GetDSCard("terminal");
        var vader = scn.GetDSCard("vader");
        var top = scn.GetDSDestiny(7);
        var second = scn.GetDSDestiny(6);

        SetUpTerminal(scn);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(terminal, "Peek")); //test1
        scn.AttachCardsTo(vader, scn.GetDSCard("comlink"), scn.GetDSCard("comlink2"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSForcePile(second, top);
        scn.DSUseCardAction(terminal, "Peek");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetBPChoices().size()); //test2
        scn.DSChooseCard(second);
        scn.PassAllResponses();
        assertInHand(second); //test2
        assertEquals(top, scn.GetTopOfDSForcePile()); //test2
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(terminal)); //test3
    }

    @Test
    public void DeathStarReactorTerminalVDeploysADeviceFromReserveDeckOrLostPileButNotRestrainingBolt() {
        //test1: from Reserve Deck
        //test2: from Lost Pile
        var scn = GetScenario();
        SetUpTerminal(scn);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("comlink"), scn.GetDSCard("bolt"));
        scn.DSUseCardAction(scn.GetDSCard("terminal"), "Deploy device from Reserve Deck");
        assertEquals(2, scn.DSGetSelectableCount()); // both copies of Comlink, not Restraining Bolt
        scn.DSChooseCard(scn.GetDSCard("comlink"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetDSCard("comlink"))); //test1

        scn = GetScenario();
        SetUpTerminal(scn);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("comlink"), scn.GetDSCard("bolt"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("terminal"), "Deploy device from Lost Pile");
        assertEquals(1, scn.DSGetSelectableCount()); // not Restraining Bolt
        scn.DSChooseCard(scn.GetDSCard("comlink"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("vader"), scn.GetDSCard("comlink"))); //test2
    }

    @Test
    public void DeathStarReactorTerminalVMayNotBeUsedInOpponentsTurn() {
        var scn = GetScenario();
        SetUpTerminal(scn);
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("comlink"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("terminal")));
    }
}
