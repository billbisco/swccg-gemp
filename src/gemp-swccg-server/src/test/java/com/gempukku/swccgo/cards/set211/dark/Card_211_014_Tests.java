package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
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

public class Card_211_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bwing", "7_140"); // B-wing Attack Fighter
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("onTarget", "7_96"); // On Target
                    put("corvette", "1_140"); // Corellian Corvette
                    put("quad", "1_159"); // Quad Laser Cannon
                    put("calamari", "9_79"); // Mon Calamari Star Cruiser
                }},
                new HashMap<>() {{
                    put("tactics", "211_14");
                    put("devastator", "1_301");
                    put("tie", "1_304");
                    put("support", "200_129"); // Blockade Support Ship
                    put("hand", "211_23"); // Invisible Hand
                    put("bridge", "211_20"); // Invisible Hand: Bridge
                    put("yavin4", "1_296");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TradeFederationTacticsStatsAreCorrect() {
        /**
         * Title: Trade Federation Tactics
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 6
         * Icons: Interrupt, Theed Palace, Episode I, Virtual Set 11
         * Set: Virtual Set 11
         * Lore: Organizations as wealthy as the Trade Federation can afford large amounts of military hardware, all purchased under the guise of protecting their commercial interests.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("tactics").getBlueprint();

        assertEquals("Trade Federation Tactics", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals("Organizations as wealthy as the Trade Federation can afford large amounts of military hardware, all purchased under the guise of protecting their commercial interests.", card.getLore());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("yavin4"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tactics"));
        return scn;
    }

    private VirtualTableScenario TargetWithTorpedoes(String target) {
        var scn = Start();
        var yavin4 = scn.GetDSCard("yavin4");
        scn.MoveCardsToLocation(yavin4, scn.GetLSCard("bwing"), scn.GetDSCard("devastator"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetLSCard("bwing"), scn.GetLSCard("torpedoes"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(yavin4);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("torpedoes"), "Fire");
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("torpedoes"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        return scn;
    }

    @Test
    public void TradeFederationTacticsCancelsWeaponTargetingYourCapitalStarship() {
        var scn = TargetWithTorpedoes("devastator");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("tactics"), "Cancel weapon targeting");
        scn.DSPlayCard(scn.GetDSCard("tactics"), "Cancel weapon targeting");
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("devastator").isHit());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("tactics"));
    }

    @Test
    public void TradeFederationTacticsDoesNotProtectStarfighter() {
        var scn = TargetWithTorpedoes("tie");
        for (int i = 0; i < 20 && !scn.AwaitingDSWeaponsSegmentActions(); i++) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("tactics"), "Cancel weapon targeting"));
            Step(scn);
        }
        assertTrue(scn.GetDSCard("tie").isHit());
    }

    private VirtualTableScenario PlayOnTarget() {
        var scn = Start();
        var yavin4 = scn.GetDSCard("yavin4");
        scn.MoveCardsToLocation(yavin4, scn.GetLSCard("corvette"), scn.GetLSCard("calamari"), scn.GetDSCard("devastator"));
        scn.AttachCardsTo(scn.GetLSCard("corvette"), scn.GetLSCard("quad"));
        scn.MoveCardsToLSHand(scn.GetLSCard("onTarget"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("onTarget"));
        scn.LSChooseCard(scn.GetDSCard("devastator"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("tactics"), "Re-target");
        return scn;
    }

    private boolean MayMove(VirtualTableScenario scn, PhysicalCardImpl card) {
        return !scn.game().getModifiersQuerying().mayNotMove(scn.gameState(), card);
    }

    @Test
    public void TradeFederationTacticsRetargetsOnTargetToOpponentsArmedCapitalStarship() {
        //test1: only the armed one may be chosen; test2: it cannot move, your starship can; test3: Lost Interrupt
        var scn = PlayOnTarget();
        scn.DSPlayCard(scn.GetDSCard("tactics"), "Re-target");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("calamari"))); //test1
        scn.DSChooseCard(scn.GetLSCard("corvette"));
        scn.PassAllResponses();
        assertFalse(MayMove(scn, scn.GetLSCard("corvette"))); //test2
        assertTrue(MayMove(scn, scn.GetDSCard("devastator")));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("tactics")); //test3
    }

    @Test
    public void TradeFederationTacticsMayBeDeclinedAgainstOnTarget() {
        var scn = PlayOnTarget();
        scn.PassAllResponses();
        assertTrue(MayMove(scn, scn.GetLSCard("corvette")));
        assertFalse(MayMove(scn, scn.GetDSCard("devastator")));
    }

    @Test
    public void TradeFederationTacticsTakesBlockadeSupportShipOrInvisibleHand() {
        for (String ship : List.of("support", "hand")) {
            var scn = Start();
            scn.SkipToPhase(Phase.CONTROL);
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("support"), scn.GetDSCard("hand"), scn.GetDSCard("bridge"), scn.GetDSCard("devastator"));
            scn.DSPlayCard(scn.GetDSCard("tactics"), "Take card into hand");
            scn.PassAllResponses();
            assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("bridge")));
            assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("devastator")));
            assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(ship)));
            scn.DSChooseCard(scn.GetDSCard(ship));
            scn.PassAllResponses();
            assertInHand(scn.GetDSCard(ship));
            assertInZone(Zone.LOST_PILE, scn.GetDSCard("tactics"));
        }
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
