package com.gempukku.swccgo.cards.set209.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_209_016_Tests {
    private static final StartingSetup LS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "211_36"); // The Galaxy May Need A Legend
                put("saddle", "210_1"); // Ahch-To: Saddle
                put("niima", "204_27"); // Jakku: Niima Outpost Shipyard
                put("brave", "209_16");
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("niima"));
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tuanul", "204_31"); // Jakku: Tuanul Village
                    put("poe", "204_8"); // Poe Dameron (Resistance leader)
                    put("statura", "208_1"); // Admiral U.O. Statura (Resistance leader)
                    put("finn", "204_6"); // Finn
                    put("leia", "207_5"); // General Leia Organa (Resistance leader, forfeit 8)
                    put("luke", "1_19");
                    put("madine", "8_14"); // General Crix Madine
                    put("lando", "216_35"); // Lando, Hero of the Rebellion (Resistance Agent)
                    put("trooper", "1_28");
                    put("planning", "9_41"); // Strike Planning
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("st1", "1_194");
                    put("alter", "1_234");
                }},
                30, 30, LS_START, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ABraveResistanceStatsAreCorrect() {
        /**
         * Title: A Brave Resistance
         * Side: Light
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Episode Vii, Virtual Set 9
         * Set: Virtual Set 9
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("brave").getBlueprint();

        assertEquals("A Brave Resistance", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario StartWithEffect() {
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("brave"));
        return scn;
    }

    @Test
    public void ABraveResistanceDoesNotDeployAfterStartOfGame() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("brave"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("brave")));
    }

    @Test
    public void ABraveResistanceTakesResistanceLeaderTwicePerGame() {
        //test1: only a Resistance leader; test2: twice; test3: not a third time
        var scn = StartWithEffect();
        var brave = scn.GetLSCard("brave");
        for (String leader : List.of("poe", "statura")) {
            StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
            scn.LSUseCardAction(brave, "into hand from Reserve Deck");
            assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("leia"))); //test1
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("finn")));
            assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("madine")));
            scn.LSChooseCard(scn.GetLSCard(leader));
            scn.PassAllResponses();
            assertInHand(scn.GetLSCard(leader)); //test2
            scn.DSPass();
        }
        assertFalse(scn.LSCardActionAvailable(brave, "into hand from Reserve Deck")); //test3
    }

    @Test
    public void ABraveResistanceMakesResistanceCharactersForfeitPlusOne() {
        //test1: printed forfeit less than 6; test2: 6 or more; test3: not a Resistance character
        var scn = Start();
        var site = scn.GetLSCard("niima");
        scn.MoveCardsToLocation(site, scn.GetLSCard("finn"), scn.GetLSCard("statura"), scn.GetLSCard("poe"), scn.GetLSCard("leia"), scn.GetLSCard("trooper"));
        int statura = scn.GetForfeit(scn.GetLSCard("statura"));
        int poe = scn.GetForfeit(scn.GetLSCard("poe"));
        int leia = scn.GetForfeit(scn.GetLSCard("leia"));
        int trooper = scn.GetForfeit(scn.GetLSCard("trooper"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("brave"));
        assertEquals(statura + 1, scn.GetForfeit(scn.GetLSCard("statura"))); //test1
        assertEquals(poe, scn.GetForfeit(scn.GetLSCard("poe"))); //test2
        assertEquals(leia, scn.GetForfeit(scn.GetLSCard("leia")));
        assertEquals(trooper, scn.GetForfeit(scn.GetLSCard("trooper"))); //test3
    }

    private int TotalPower(String character, boolean effect) {
        var scn = effect ? StartWithEffect() : Start();
        var site = scn.GetLSCard("niima");
        scn.MoveCardsToLocation(site, scn.GetLSCard(character), scn.GetLSCard("trooper"), scn.GetDSCard("st1"));
        assertEquals(1, scn.game().getModifiersQuerying().getTotalPowerAtLocation(scn.gameState(), site, VirtualTableScenario.DS, false, false), scn.epsilon);
        return (int) scn.game().getModifiersQuerying().getTotalPowerAtLocation(scn.gameState(), site, VirtualTableScenario.LS, false, false);
    }

    @Test
    public void ABraveResistanceAddsThreeToTotalPowerWithResistanceAgent() {
        assertEquals(TotalPower("lando", false) + 3, TotalPower("lando", true));
        assertEquals(TotalPower("luke", false), TotalPower("luke", true));
    }

    @Test
    public void ABraveResistanceCancelsStrikePlanning() {
        //test1: already on table; test2: as it is played
        var scn = Start();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("planning"), scn.GetLSCard("brave"));
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("planning")); //test1
        scn = StartWithEffect();
        scn.MoveCardsToLSHand(scn.GetLSCard("planning"));
        StepTo(scn, VirtualTableScenario.LS, Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("planning"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("planning")); //test2
    }

    @Test
    public void ABraveResistanceIsImmuneToAlter() {
        var scn = StartWithEffect();
        scn.MoveCardsToLocation(scn.GetLSCard("niima"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
    }

    private void Step(VirtualTableScenario scn) {
        String decider = scn.GetDecidingPlayer();
        String prompt = scn.GetAwaitingDecision(decider).getText();
        boolean dark = decider.equals(VirtualTableScenario.DS);
        if (prompt.contains("battle destiny?") || prompt.contains("still want to forfeit")) scn.PlayerChooseYes(decider);
        else if (prompt.startsWith("Choose Activate action") && dark) scn.DSActivateMaxForceAndPass();
        else if (prompt.startsWith("Choose Activate action")) scn.LSActivateMaxForceAndPass();
        else if (prompt.contains("Required responses")) scn.PlayerDecided(decider, "0");
        else if (prompt.startsWith("Choose Force to lose or a card from battle") && dark) scn.DSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose or a card from battle")) scn.LSPayBattleDamageFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose") && dark) scn.DSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose Force to lose")) scn.LSPayForceLossFromReserveDeck();
        else if (prompt.startsWith("Choose a card from battle to forfeit") && !prompt.contains("if desired"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (MustChooseCard(scn, decider)) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionParameters().containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean MustChooseCard(VirtualTableScenario scn, String decider) {
        var parameters = scn.GetAwaitingDecision(decider).getDecisionParameters();
        return parameters.containsKey("cardId") && parameters.containsKey("min") && !parameters.get("min")[0].equals("0");
    }
}
