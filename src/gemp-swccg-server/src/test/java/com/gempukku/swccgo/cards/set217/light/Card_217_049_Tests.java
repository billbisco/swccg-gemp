package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_217_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("destiny", "217_49");
                    put("last", "210_20"); // Luke Skywalker, The Last Jedi ([Episode VII] Jedi)
                    put("obiwan", "1_21"); // (Jedi without that icon)
                    put("finn", "204_6"); // ([Episode VII], no Jedi)
                    put("trooper", "1_28");
                    put("trench", "3_63"); // Hoth: Snow Trench
                    put("perimeter", "3_56"); // Hoth: Defensive Perimeter
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TheDestinyOfAJediStatsAreCorrect() {
        /**
         * Title: The Destiny Of A Jedi
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_STARTING
         * Uniqueness: UNRESTRICTED
         * Destiny: 3
         * Icons: Interrupt, Episode Vii, Virtual Set 17
         * Set: Virtual Set 17
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("destiny").getBlueprint();

        assertEquals("The Destiny Of A Jedi", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_STARTING, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Sites(boolean last, boolean trooper) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("trench"));
        scn.MoveLocationToTable(scn.GetLSCard("perimeter"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("trench"), scn.GetLSCard("perimeter")));
        scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetLSCard("obiwan"), scn.GetLSCard("finn"));
        if (last) scn.MoveCardsToLocation(scn.GetLSCard("trench"), scn.GetLSCard("last"));
        scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetDSCard("vader"));
        if (trooper) scn.MoveCardsToLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("trooper"));
        scn.MoveCardsToHand(scn.GetLSCard("destiny"));
        return scn;
    }

    private void React(VirtualTableScenario scn) {
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("destiny"), "react");
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("destiny"), "react");
        for (int i = 0; i < 12 && !scn.CardsAtLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("last")); i++) {
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("obiwan")));
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("finn")));
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("last"))) scn.LSChooseCard(scn.GetLSCard("last"));
            else Step(scn);
        }
        assertAtLocation(scn.GetLSCard("perimeter"), scn.GetLSCard("last"));
        assertEquals(1, force - scn.GetLSForcePileCount());
    }

    @Test
    public void TheDestinyOfAJediMovesYourEpisodeVIIJediAsReactToBattle() {
        //test1: he moves for 1 Force; test2: he is in the battle; test3: Used Interrupt
        var scn = Sites(true, true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("perimeter"));
        React(scn); //test1
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("last"))); //test2
        assertInZone(Zone.USED_PILE, scn.GetLSCard("destiny")); //test3
    }

    @Test
    public void TheDestinyOfAJediMovesYourEpisodeVIIJediAsReactToForceDrain() {
        var scn = Sites(true, false);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.DSForceDrainAt(scn.GetLSCard("perimeter"));
        React(scn);
    }

    @Test
    public void TheDestinyOfAJediDoesNotMoveOtherCharacters() {
        var scn = Sites(false, true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetLSCard("perimeter"));
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("destiny"), "react", scn::AwaitingDSWeaponsSegmentActions));
    }

    @Test
    public void TheDestinyOfAJediIsNotOfferedWithoutBattleOrForceDrainOfOpponent() {
        var scn = Sites(true, true);
        scn.SkipToLSTurn(Phase.BATTLE);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("destiny")));
        scn.LSInitiateBattle(scn.GetLSCard("perimeter"));
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("destiny"), "react", scn::AwaitingLSWeaponsSegmentActions));
    }

    private static final StartingSetup LEGEND = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "211_36"); // The Galaxy May Need A Legend
                put("saddle", "210_1"); // Ahch-To: Saddle
                put("niima", "204_27"); // Jakku: Niima Outpost Shipyard
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("niima"));
        }
    };

    private static final StartingSetup DESTINY = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>();
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("destiny"));
        }
    };

    @Test
    public void TheDestinyOfAJediStartingDeploysBeWithMeAndUpToTwoFreeEffectsAlwaysImmuneToAlter() {
        //test1: only an Effect that is always immune to Alter; test2: Be With Me and the chosen Effects; test3: Interrupt lost
        for (int effects : new int[]{2, 1, 0}) {
            var scn = new VirtualTableScenario(
                    new HashMap<>() {{
                        put("destiny", "217_49");
                        put("bewithme", "217_29"); // Be With Me
                        put("tuanul", "204_31"); // Jakku: Tuanul Village
                        put("free1", "200_43");
                        put("free2", "200_42");
                        put("klorslug", "1_53"); // K'lor'slug (not immune to Alter)
                    }},
                    new HashMap<>(),
                    30, 30, LEGEND, StartingSetup.DefaultDSGroundLocation,
                    DESTINY, StartingSetup.NoDSStartingInterrupts,
                    StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
            scn.StartGame();
            for (int i = 0; i < 40 && !scn.AwaitingDSActivatePhaseActions() && !scn.AwaitingLSActivatePhaseActions(); i++) {
                assertTrue(!LSMayChoose(scn, "klorslug")); //test1
                if (LSMayChoose(scn, "free1")) {
                    if (effects == 0) scn.LSPass();
                    else if (effects == 2 && Integer.parseInt(scn.GetADParam(VirtualTableScenario.LS, "max")[0]) > 1) scn.LSChooseCards(scn.GetLSCard("free1"), scn.GetLSCard("free2"));
                    else scn.LSChooseCard(scn.GetLSCard("free1"));
                } else if (LSMayChoose(scn, "free2")) {
                    if (effects == 2) scn.LSChooseCard(scn.GetLSCard("free2"));
                    else scn.LSPass();
                } else Step(scn);
            }
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("bewithme")); //test2
            assertEquals(effects > 0, scn.GetLSCard("free1").getZone() == Zone.SIDE_OF_TABLE);
            assertEquals(effects == 2, scn.GetLSCard("free2").getZone() == Zone.SIDE_OF_TABLE);
            assertInZone(Zone.LOST_PILE, scn.GetLSCard("destiny")); //test3
        }
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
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

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
