package com.gempukku.swccgo.cards.set203.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_203_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leadership", "203_17");
                    put("ackbar", "9_6"); // Admiral Ackbar
                    put("dodonna", "1_10"); // General Dodonna
                    put("luke", "1_19");
                    put("liberty", "9_76"); // Liberty
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("devastator", "1_301");
                    put("tagge", "1_178"); // General Tagge
                    put("piett", "9_98"); // Admiral Piett
                }},
                30, 30, StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void RebelLeadershipStatsAreCorrect() {
        /**
         * Title: Rebel Leadership
         * Side: Light
         * Type: Interrupt
         * Destiny: 4
         * Uniqueness: UNIQUE
         * Icons: Interrupt, Death Star Ii, Virtual Set 3
         * Keywords: none
         * Set: Virtual Set 3
         * Lore: In times of greatest need, the Rebellion relies on the brilliant leadership provided by commanders fighting for freedom.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("leadership").getBlueprint();

        assertEquals("Rebel Leadership", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals("In times of greatest need, the Rebellion relies on the brilliant leadership provided by commanders fighting for freedom.", card.getLore());
        assertEquals(ExpansionSet.SET_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.INTERRUPT)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.INTERRUPT, Icon.DEATH_STAR_II, Icon.VIRTUAL_SET_3)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void RebelLeadershipTakesAdmiralOrGeneralIntoHandFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("leadership"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("ackbar"), scn.GetLSCard("dodonna"), scn.GetLSCard("luke"));
        scn.LSPlayCard(scn.GetLSCard("leadership"), "Reserve Deck");
        StepUntil(scn, () -> mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("ackbar")));
        assertTrue(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("dodonna")));
        assertFalse(mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard("luke")));
        scn.LSChooseCard(scn.GetLSCard("ackbar"));
        Settle(scn);
        assertInHand(scn.GetLSCard("ackbar"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("leadership"));
    }

    private VirtualTableScenario Battle(boolean space, String leader) {
        var scn = GetScenario();
        scn.StartGame();
        var location = space ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        if (space) {
            scn.MoveCardsToLocation(location, scn.GetLSCard("liberty"), scn.GetDSCard("devastator"));
            if (leader != null) {
                if (leader.equals("piett")) scn.BoardAsPilot(scn.GetDSCard("devastator"), scn.GetDSCard(leader));
                else scn.BoardAsPilot(scn.GetLSCard("liberty"), scn.GetLSCard(leader));
            }
        } else {
            scn.MoveCardsToLocation(location, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            if (leader != null) scn.MoveCardsToLocation(location, leader.equals("tagge") ? scn.GetDSCard(leader) : scn.GetLSCard(leader));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("leadership"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(location);
        return scn;
    }

    private boolean Offers(boolean space, String leader, String text) {
        var scn = Battle(space, leader);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("leadership"), text, scn::IsReachedPowerSegment);
    }

    @Test
    public void RebelLeadershipNeedsYourAdmiralInBattleAtSystemOrYourGeneralInBattleAtSite() {
        //test1: an admiral at a system, a general at a site; test2: the other way round; test3: neither; test4: opponent's
        for (String text : List.of("Add one battle destiny", "Limit opponent")) {
            assertTrue(Offers(true, "ackbar", text)); //test1
            assertTrue(Offers(false, "dodonna", text));
            assertFalse(Offers(false, "ackbar", text)); //test2
            assertFalse(Offers(false, null, text)); //test3
            assertFalse(Offers(true, null, text));
            assertFalse(Offers(false, "tagge", text)); //test4
            assertFalse(Offers(true, "piett", text));
        }
    }

    private VirtualTableScenario Play(String text) {
        var scn = Battle(false, "dodonna");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("leadership"), text);
        scn.LSPlayCard(scn.GetLSCard("leadership"), text);
        StepUntil(scn, () -> scn.GetLSCard("leadership").getZone() == Zone.TOP_OF_USED_PILE);
        return scn;
    }

    @Test
    public void RebelLeadershipAddsOneBattleDestinyOrLimitsOpponentToOne() {
        //test1: added, opponent not limited; test2: opponent limited, none added
        var scn = Play("Add one battle destiny");
        assertEquals(1 + 1, scn.GetLSBattleDestinyCount()); //test1
        assertTrue(scn.GetDSBattleDestinyLimit() > 1);
        scn = Play("Limit opponent");
        assertEquals(1, scn.GetDSBattleDestinyLimit()); //test2
        assertEquals(1, scn.GetLSBattleDestinyCount());
        assertTrue(scn.GetLSBattleDestinyLimit() > 1);
    }

    private void Settle(VirtualTableScenario scn) {
        for (int i = 0; i < 60 && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("ction or Pass")
                && !scn.GetAwaitingDecision(scn.GetDecidingPlayer()).getText().contains("segment action"); i++) Step(scn);
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 100 && !end.getAsBoolean(); i++) {
            if (Offered(scn, player, card, text)) return true;
            Step(scn);
        }
        assertTrue(end.getAsBoolean());
        return false;
    }

    private void PassUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 100 && !Offered(scn, player, card, text); i++) Step(scn);
        assertTrue(Offered(scn, player, card, text));
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }

    private void StepUntil(VirtualTableScenario scn, BooleanSupplier reached) {
        for (int i = 0; i < 300 && !reached.getAsBoolean(); i++) Step(scn);
        assertTrue(reached.getAsBoolean());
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
}
