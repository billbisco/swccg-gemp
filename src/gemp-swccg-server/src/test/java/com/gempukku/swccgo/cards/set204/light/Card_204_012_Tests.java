package com.gempukku.swccgo.cards.set204.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_204_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("theron", "204_12");
                    put("red10", "7_145"); // Red 10
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19");
                    put("tibrin", "6_87");
                }},
                new HashMap<>() {{
                    put("infiltrator", "12_182"); // Maul's Sith Infiltrator
                    put("maul", "11_55"); // Darth Maul
                    put("destroyer", "1_302");
                    put("cannon", "1_323"); // Turbolaser Battery
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void TheronNettStatsAreCorrect() {
        /**
         * Title: Theron Nett
         * Side: Light
         * Type: Rebel
         * Uniqueness: UNIQUE
         * Destiny: 2
         * Deploy: 2
         * Power: 2
         * Ability: 2
         * Forfeit: 4
         * Icons: Rebel, Pilot, Special Edition, Virtual Set 4
         * Keywords: Red Squadron, Smuggler
         * Set: Virtual Set 4
         * Lore: Experienced smuggler from Ord Mantell. Piloted Red 10 at the Battle of Yavin. Long-time wingman of Garven Dreis.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("theron").getBlueprint();

        assertEquals("Theron Nett", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Experienced smuggler from Ord Mantell. Piloted Red 10 at the Battle of Yavin. Long-time wingman of Garven Dreis.", card.getLore());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
            add(Keyword.SMUGGLER);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void TheronNettAddsTwoToPowerOfAnythingHePilots() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveCardsToLocation(scn.GetLSCard("tibrin"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("theron"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("falcon")));
    }

    private boolean MayCloak(String pilot, boolean sameSystem) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("tibrin"));
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("infiltrator"));
        scn.BoardAsPilot(scn.GetDSCard("infiltrator"), scn.GetDSCard("maul"));
        scn.MoveCardsToLocation(sameSystem ? scn.GetDSCard("dantooine") : scn.GetLSCard("tibrin"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard(pilot));
        scn.SkipToPhase(Phase.MOVE);
        return scn.DSCardActionAvailable(scn.GetDSCard("infiltrator"), "loak");
    }

    @Test
    public void TheronNettStopsOpponentsStarshipsFromCloakingWhileAtBattlegroundSystem() {
        //test1: at the same or another battleground system; test2: another pilot
        assertFalse(MayCloak("theron", true)); //test1
        assertFalse(MayCloak("theron", false));
        assertTrue(MayCloak("luke", true)); //test2
    }

    @Test
    public void TheronNettDoesNotStopCloakingWhileAtSite() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("infiltrator"));
        scn.BoardAsPilot(scn.GetDSCard("infiltrator"), scn.GetDSCard("maul"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("theron"));
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("infiltrator"), "loak"));
    }

    private VirtualTableScenario FiredAt(String target, String theronAboard) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("destroyer"), scn.GetLSCard("red10"), scn.GetLSCard("falcon"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("cannon"));
        scn.BoardAsPilot(scn.GetLSCard(theronAboard), scn.GetLSCard("theron"));
        scn.BoardAsPilot(scn.GetLSCard(theronAboard.equals("red10") ? "falcon" : "red10"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("dantooine"));
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("cannon"), "Fire");
        for (int i = 0; i < 4; i++) scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("cannon"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard(target));
        return scn;
    }

    @Test
    public void TheronNettLosesOneForceToCancelWeaponDestinyTargetingStarshipHeIsPiloting() {
        //test1: 1 Force; test2: the shot misses
        var scn = FiredAt("falcon", "falcon");
        int lost = scn.GetLSLostPileCount();
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("theron"), "Cancel weapon destiny");
        scn.LSUseCardAction(scn.GetLSCard("theron"), "Cancel weapon destiny");
        Settle(scn);
        assertEquals(1, scn.GetLSLostPileCount() - lost); //test1
        assertFalse(scn.GetLSCard("falcon").isHit()); //test2
    }

    @Test
    public void TheronNettCancelsWeaponDestinyForFreeIfPilotingRed10() {
        var scn = FiredAt("red10", "red10");
        int lost = scn.GetLSLostPileCount();
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("theron"), "Cancel weapon destiny");
        scn.LSUseCardAction(scn.GetLSCard("theron"), "Cancel weapon destiny");
        Settle(scn);
        assertEquals(0, scn.GetLSLostPileCount() - lost);
        assertFalse(scn.GetLSCard("red10").isHit());
    }

    @Test
    public void TheronNettMayDeclineToCancelWeaponDestiny() {
        var scn = FiredAt("falcon", "falcon");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("theron"), "Cancel weapon destiny");
        Settle(scn);
        assertTrue(scn.GetLSCard("falcon").isHit());
    }

    @Test
    public void TheronNettDoesNotCancelWeaponDestinyTargetingAnotherStarship() {
        var scn = FiredAt("red10", "falcon");
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("theron"), "Cancel weapon destiny", () -> scn.GetLSCard("red10").isHit()));
    }

    private void Pick(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && !mayChoose(scn, player, card); i++) Step(scn);
        if (player.equals(VirtualTableScenario.LS)) scn.LSChooseCard(card);
        else scn.DSChooseCard(card);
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
