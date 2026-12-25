package com.gempukku.swccgo.cards.set5.light;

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
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dodge", "5_45");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("eisley", "1_133");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("rifle", "1_317");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DodgeStatsAreCorrect() {
        /**
         * Title: Dodge
         * Side: Light
         * Type: Interrupt
         * Subtype: LOST
         * Uniqueness: UNIQUE
         * Destiny: 3
         * Icons: Interrupt, Cloud City
         * Set: Cloud City
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("dodge").getBlueprint();

        assertEquals("Dodge", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Battle(String... defenders) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        for (String defender : defenders) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(defender));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("rifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("dodge"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.BATTLE);
        return scn;
    }

    private boolean HitWithDestinySix(String target, boolean play) {
        var scn = Battle("luke", "trooper");
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 10 && !(scn.AwaitingDSWeaponsSegmentActions()); i++) Step(scn);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        Pick(scn, VirtualTableScenario.DS, scn.GetLSCard(target));
        if (play) {
            PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("dodge"), "Subtract 3");
            scn.LSPlayCard(scn.GetLSCard("dodge"), "Subtract 3");
        } else assertFalse(scn.LSAnyDecisionsAvailable() && Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("dodge"), "Subtract 3"));
        Settle(scn);
        return scn.GetLSCard(target).isHit();
    }

    @Test
    public void DodgeSubtractsThreeFromWeaponDestiny() {
        //test1: 6 - 3 does not hit Luke; test2: a character of ability 1 may not be saved, and is hit
        assertFalse(HitWithDestinySix("luke", true)); //test1
        assertTrue(HitWithDestinySix("trooper", false)); //test2
    }

    @Test
    public void DodgeMovesLoneCharacterAwayFromBattleForFree() {
        var scn = Battle("luke");
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        int force = scn.GetLSForcePileCount();
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("dodge"), "Move character away");
        scn.LSPlayCard(scn.GetLSCard("dodge"), "Move character away");
        for (int i = 0; i < 12 && !scn.CardsAtLocation(scn.GetLSCard("eisley"), scn.GetLSCard("luke")); i++) {
            if (LSMayChoose(scn, "luke")) scn.LSChooseCard(scn.GetLSCard("luke"));
            else if (LSMayChoose(scn, "eisley")) scn.LSChooseCard(scn.GetLSCard("eisley"));
            else Step(scn);
        }
        assertAtLocation(scn.GetLSCard("eisley"), scn.GetLSCard("luke"));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void DodgeDoesNotMoveCharacterWhoIsNotAlone() {
        var scn = Battle("luke", "trooper");
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        assertFalse(OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("dodge"), "Move character away", scn::AwaitingDSWeaponsSegmentActions));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
