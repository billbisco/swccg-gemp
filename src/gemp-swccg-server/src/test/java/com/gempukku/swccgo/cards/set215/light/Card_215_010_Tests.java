package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_215_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("republic", "215_10");
                    put("cylinders", "211_53"); // Cloning Cylinders
                    put("cody", "200_6"); // Commander Cody (clone)
                    put("kenobi", "209_6"); // General Kenobi (Jedi)
                    put("luke", "1_19");
                    put("fives", "203_2"); // CT-5555 (clone)
                    put("tibrin", "6_87");
                    put("oddball", "208_3"); // CC-2237 (clone pilot)
                    put("torrent", "215_1"); // Odd Ball's Torrent Starfighter
                }},
                new HashMap<>() {{
                    put("st1", "1_194");
                    put("vader", "1_168");
                    put("tie", "1_304");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ForTheRepublicStatsAreCorrect() {
        /**
         * Title: For The Republic!
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Episode I, Virtual Set 15
         * Set: Virtual Set 15
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("republic").getBlueprint();

        assertEquals("For The Republic!", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_15);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("republic"));
        return scn;
    }

    private void DeployCylinders(boolean fromHand) {
        var scn = Start();
        var republic = scn.GetLSCard("republic");
        if (fromHand) scn.MoveCardsToLSHand(scn.GetLSCard("cylinders"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(republic));
        scn.SkipToPhase(Phase.DEPLOY);
        if (!fromHand) scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("cylinders"));
        int pile = scn.GetLSForcePileCount();
        assertEquals(fromHand, scn.LSCardPlayAvailable(republic, "from hand"));
        scn.LSPlayCard(republic, fromHand ? "from hand" : "from Reserve Deck");
        for (int i = 0; i < 10 && scn.GetLSCard("cylinders").getZone() != Zone.SIDE_OF_TABLE; i++) {
            if (mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("cylinders"))) scn.LSChooseCard(scn.GetLSCard("cylinders"));
            else Step(scn);
        }
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("cylinders"));
        assertEquals(pile, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, republic);
    }

    @Test
    public void ForTheRepublicDeploysCloningCylindersFreeFromHand() {
        DeployCylinders(true);
    }

    @Test
    public void ForTheRepublicDeploysCloningCylindersFreeFromReserveDeck() {
        DeployCylinders(false);
    }

    private VirtualTableScenario Battle(boolean jedi) {
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("cody"), scn.GetLSCard("fives"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        if (jedi) scn.MoveCardsToLocation(site, scn.GetLSCard("kenobi"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("republic"), "Add power");
        return scn;
    }

    private void CheckPower(boolean jedi) {
        //test1: each clone; test2: not other characters; test3: immunity only with a Jedi; test4: ends with the turn; test5: Lost Interrupt
        var scn = Battle(jedi);
        int cody = scn.GetPower(scn.GetLSCard("cody"));
        int fives = scn.GetPower(scn.GetLSCard("fives"));
        int luke = scn.GetPower(scn.GetLSCard("luke"));
        scn.LSPlayCard(scn.GetLSCard("republic"), "Add power");
        scn.PassAllResponses();
        int bonus = jedi ? 2 : 1;
        assertEquals(cody + bonus, scn.GetPower(scn.GetLSCard("cody"))); //test1
        assertEquals(fives + bonus, scn.GetPower(scn.GetLSCard("fives")));
        assertEquals(luke, scn.GetPower(scn.GetLSCard("luke"))); //test2
        assertEquals(jedi, FullyImmune(scn, scn.GetLSCard("cody"))); //test3
        assertEquals(jedi, FullyImmune(scn, scn.GetLSCard("fives")));
        assertFalse(FullyImmune(scn, scn.GetLSCard("luke")));
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("republic"))); //test5
    }

    @Test
    public void ForTheRepublicMakesYourClonesPowerPlusOneWithoutJedi() {
        CheckPower(false);
    }

    @Test
    public void ForTheRepublicMakesYourClonesPowerPlusTwoAndImmuneWithJedi() {
        CheckPower(true);
    }

    private boolean MayAddPower(String fighter, boolean atSystem) {
        var scn = Start();
        var location = atSystem ? scn.GetLSCard("tibrin") : scn.GetDSStartingLocation();
        if (atSystem) {
            scn.MoveLocationToTable(location);
            scn.MoveCardsToLocation(location, scn.GetLSCard("torrent"), scn.GetDSCard("tie"));
            scn.BoardAsPilot(scn.GetLSCard("torrent"), scn.GetLSCard(fighter));
        } else scn.MoveCardsToLocation(location, scn.GetLSCard(fighter), scn.GetDSCard("st1"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(location);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("republic"), "Add power",
                () -> scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void ForTheRepublicNeedsYourCloneInBattleAtSite() {
        assertTrue(MayAddPower("cody", false));
        assertFalse(MayAddPower("luke", false));
        assertFalse(MayAddPower("oddball", true));
    }

    private boolean FullyImmune(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card) == Float.MAX_VALUE;
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && !Offered(scn, player, card, text); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, player, card, text));
    }
}
