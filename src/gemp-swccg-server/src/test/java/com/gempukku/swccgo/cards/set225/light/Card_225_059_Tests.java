package com.gempukku.swccgo.cards.set225.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Card_225_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("goto", "225_59");
                    put("son", "4_1");
                    put("luke", "1_19");
                    put("saber", "3_71");
                    put("bensaber", "1_157");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("sense", "1_267");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void YouWillGoToTheDagobahSystemStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("goto").getBlueprint();

        assertEquals("You Will Go To The Dagobah System", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario InHand() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("goto"));
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("son"), scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("saber"), scn.GetLSCard("bensaber"));
        return scn;
    }

    @Test
    public void YouWillGoToTheDagobahSystemTakesDagobahLukeIntoHandFromReserveDeck() {
        //test1: only the [Dagobah] Luke; test2: a Lost Interrupt
        var scn = InHand();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("goto"), "Take Luke");
        for (int i = 0; i < 10 && !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("son")); i++) Step(scn);
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("luke"))); //test1
        scn.LSChooseCard(scn.GetLSCard("son"));
        Settle(scn);
        assertEquals(Zone.HAND, scn.GetLSCard("son").getZone());
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("goto"))); //test2
    }

    @Test
    public void YouWillGoToTheDagobahSystemRetrievesAnakinsLightsaberIntoHand() {
        //test1: Anakin's Lightsaber; test2: not Obi-Wan's; test3: a Lost Interrupt
        var scn = InHand();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("goto"), "Retrieve");
        for (int i = 0; i < 40 && scn.GetLSCard("saber").getZone() != Zone.HAND; i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("saber"))) {
                assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("bensaber")));
                scn.LSChooseCard(scn.GetLSCard("saber"));
            } else Step(scn);
        }
        Settle(scn);
        assertEquals(Zone.HAND, scn.GetLSCard("saber").getZone()); //test1
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("bensaber"))); //test2
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("goto"))); //test3
    }

    @Test
    public void YouWillGoToTheDagobahSystemIsImmuneToSense() {
        for (String action : new String[]{"Take Luke", "Retrieve"}) {
            var scn = InHand();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
            scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSPlayCard(scn.GetLSCard("goto"), action);
            assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("sense")));
        }
    }

    private static final StartingSetup MIND_WHAT_YOU_HAVE_LEARNED = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "225_53"); // Mind What You Have Learned (V)
                put("corridor", "225_40"); // Cloud City: Beldon's Corridor
                put("hut", "4_89"); // Dagobah: Yoda's Hut
                put("yoda", "4_2"); // Yoda
                put("disintegrations", "225_55"); // No Disintegrations! (V)
                put("patience", "225_57"); // Patience!
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private static final StartingSetup PLAY_AS_STARTING_INTERRUPT = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>();
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("goto"));
            PassUntilOffered(scn, scn.GetLSCard("hero"));
            assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("opee")));
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("honor")));
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("wokling")));
            scn.LSChooseCard(scn.GetLSCard("hero"));
            for (int i = 0; i < 40 && !scn.AwaitingDSActivatePhaseActions(); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        }

        private void PassUntilOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
            for (int i = 0; i < 40 && !mayChoose(scn, VirtualTableScenario.LS, card); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        }
    };

    private static final StartingSetup MAY_NOT_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>();
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 40 && !scn.AwaitingDSActivatePhaseActions(); i++) {
                assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("goto")));
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
        }
    };

    @Test
    public void YouWillGoToTheDagobahSystemDeploysTwoFreeEffectsAtStartAndReturnsToHand() {
        //test1: two Effects always immune to Alter; test2: not Honor Of The Jedi, not Wokling; test3: the Interrupt is in hand
        var scn = StartedWith(MIND_WHAT_YOU_HAVE_LEARNED, PLAY_AS_STARTING_INTERRUPT);
        scn.StartGame(false);
        assertEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("hero").getZone()); //test1
        assertEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("opee").getZone());
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("honor").getZone()); //test2
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("wokling").getZone());
        assertEquals(Zone.HAND, scn.GetLSCard("goto").getZone()); //test3
    }

    @Test
    public void YouWillGoToTheDagobahSystemMayNotStartWithoutYourDagobahObjective() {
        var scn = StartedWith(StartingSetup.DefaultLSGroundLocation, MAY_NOT_START);
        scn.StartGame();
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("hero").getZone());
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("opee").getZone());
    }

    private VirtualTableScenario StartedWith(StartingSetup start, StartingSetup interrupt) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("goto", "225_59");
                    put("hero", "217_37"); // Hero Of A Thousand Devices (V)
                    put("opee", "13_36"); // Opee Sea Killer
                    put("honor", "9_33"); // Honor Of The Jedi, not immune to Alter
                    put("wokling", "200_47"); // Wokling (V)
                }},
                new HashMap<>(),
                30, 30, start, StartingSetup.DefaultDSGroundLocation,
                interrupt, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (prompt.startsWith("Choose card to put on Lost Pile")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("cardId") && scn.GetAwaitingDecisionParams(decider).containsKey("min")
                && !scn.GetADParam(decider, "min")[0].equals("0")) {
            var selectable = scn.GetAwaitingDecisionParams(decider).get("selectable");
            int first = selectable == null ? 0 : List.of(selectable).indexOf("true");
            scn.PlayerDecided(decider, scn.GetADParam(decider, "cardId")[first]);
        } else scn.PlayerPass(decider);
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }
}
