package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.BreakCoverEffect;
import com.gempukku.swccgo.logic.effects.LoseCardFromTableEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_231_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("r3po", "601_231");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("garindan", "1_177"); // Garindan
                    put("vader", "1_168");
                    put("tagge", "1_178"); // General Tagge
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void R3POArThreepioStatsAreCorrect() {
        /**
         * Title: R-3PO (Ar-Threepio)
         * Side: Light
         * Type: Droid
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Deploy: 2
         * Power: 1
         * Forfeit: 3
         * Icons: Droid, Hoth, Legacy Block 8
         * Set: Virtual Block 8
         * Lore: Designed as a response to the threat of Imperial espionage droids. Joins a droid pool and uncovers spies. Has tattoo reading 'Thank The Maker' on left posterior plating.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("r3po").getBlueprint();

        assertEquals("R-3PO (Ar-Threepio)", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Designed as a response to the threat of Imperial espionage droids. Joins a droid pool and uncovers spies. Has tattoo reading 'Thank The Maker' on left posterior plating.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.HOTH);
            add(Icon.LEGACY_BLOCK_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void R3POArThreepioDestinyIsPlusOneForBattleDestiny() {
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("st1"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("r3po"));
        scn.LSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        assertEquals(4, scn.GetLSTotalDestiny());
    }

    @Test
    public void R3POArThreepioDestinyIsPlusOneForWeaponDestinyOnly() {
        //test1: destiny 3 +1 is more than defense value 3; test2: other destinies are not changed
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetDSCard("tagge"));
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("blaster"), "Fire");
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("r3po"));
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("tagge"));
        scn.PassAllResponses();
        assertEquals(3, scn.GetDefense(scn.GetDSCard("tagge")));
        assertTrue(scn.GetDSCard("tagge").isHit()); //test1
        assertEquals(3, scn.game().getModifiersQuerying().getDestinyForDestinyDraw(scn.gameState(), scn.GetLSCard("r3po"), scn.GetLSCard("han")), scn.epsilon); //test2
    }

    private VirtualTableScenario WithSpy(boolean undercover, boolean same) {
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("r3po"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(same ? site : scn.GetDSStartingLocation(), scn.GetDSCard("garindan"));
        if (undercover) scn.MakeCardGoUndercover(scn.GetDSCard("garindan"));
        StepTo(scn, VirtualTableScenario.LS, Phase.CONTROL);
        return scn;
    }

    @Test
    public void R3POArThreepioMakesOpponentLoseTwoForceWithUndercoverSpy() {
        var scn = WithSpy(true, true);
        int before = scn.GetDSLifeForceRemaining();
        scn.LSUseCardAction(scn.GetLSCard("r3po"), "Make opponent lose 2 Force");
        scn.PassAllResponses();
        while (scn.AwaitingDSForceLossPayment()) {
            scn.DSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
        }
        assertEquals(before - 2, scn.GetDSLifeForceRemaining());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("r3po"), "lose 2 Force"));
    }

    @Test
    public void R3POArThreepioNeedsUndercoverSpyHere() {
        for (var scn : List.of(WithSpy(false, true), WithSpy(true, false)))
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("r3po")));
    }

    private boolean MayPlaceInUsedPileWhenLost(String lost, boolean same) {
        var scn = Start();
        var site = scn.GetLSStartingLocation();
        var other = scn.GetDSStartingLocation();
        boolean dark = !lost.startsWith("trooper");
        var card = dark ? scn.GetDSCard(lost) : scn.GetLSCard(lost);
        scn.MoveCardsToLocation(site, scn.GetLSCard("r3po"));
        scn.MoveCardsToLocation(same ? site : other, card);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(scn.GetDSCard("vader"), new LoseCardFromTableEffect(new TopLevelGameTextAction(scn.GetDSCard("vader"), 1), card));
        boolean offered = false;
        for (int i = 0; i < 6 && !scn.AwaitingLSControlPhaseActions(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("r3po"), "Used Pile")) {
                offered = true;
                scn.LSUseCardAction(scn.GetLSCard("r3po"), "Used Pile");
                scn.PassAllResponses();
                assertInZone(Zone.USED_PILE, scn.GetLSCard("r3po"));
                break;
            }
            Step(scn);
        }
        assertInZone(Zone.LOST_PILE, card);
        return offered;
    }

    @Test
    public void R3POArThreepioMayBePlacedInUsedPileWhenSpyHereIsLost() {
        //test1: a spy at the same site; test2: not a spy at another site; test3: not another character
        assertTrue(MayPlaceInUsedPileWhenLost("garindan", true)); //test1
        assertFalse(MayPlaceInUsedPileWhenLost("garindan", false)); //test2
        assertFalse(MayPlaceInUsedPileWhenLost("st1", true)); //test3
    }

    private boolean MayPlaceInUsedPileWhenCoverBroken(boolean same) {
        var scn = WithSpy(true, same);
        scn.LSExecuteAdHocEffect(scn.GetLSCard("luke"), new BreakCoverEffect(new TopLevelGameTextAction(scn.GetLSCard("luke"), 1), scn.GetDSCard("garindan")));
        for (int i = 0; i < 6 && !scn.AwaitingDSControlPhaseActions(); i++) {
            if (Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("r3po"), "Used Pile")) return true;
            Step(scn);
        }
        assertFalse(scn.GetDSCard("garindan").isUndercover());
        return false;
    }

    @Test
    public void R3POArThreepioMayBePlacedInUsedPileWhenSpyHereBreaksCover() {
        assertTrue(MayPlaceInUsedPileWhenCoverBroken(true));
        assertFalse(MayPlaceInUsedPileWhenCoverBroken(false));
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
