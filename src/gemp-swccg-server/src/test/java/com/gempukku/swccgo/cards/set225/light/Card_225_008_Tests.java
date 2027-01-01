package com.gempukku.swccgo.cards.set225.light;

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

public class Card_225_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scum", "225_8");
                    put("houjix", "2_50"); // Houjix
                    put("ounee", "112_4"); // Ounee Ta
                    put("techs", "1103_20"); // Scanner Techs
                    put("stew", "1_72"); // Beru Stew
                    put("luke", "1_19");
                    put("wedge", "15_16");
                }},
                new HashMap<>() {{
                    put("slave", "109_8"); // Boba Fett In Slave I
                    put("tie", "1_304");
                    put("dantooine", "1_282"); // Dantooine
                    put("vader", "1_168"); // (Imperial)
                    put("fett", "105_4"); // Boba Fett (bounty hunter)
                    put("xizor", "10_45"); // Prince Xizor (alien, no bounty hunter)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void IDontNeedTheirScumEitherStatsAreCorrect() {
        /**
         * Title: I Don't Need Their Scum, Either
         * Side: Light
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Interrupt, Cloud City, Virtual Set 25
         * Set: Virtual Set 25
         * Lore: Of all the scum and villainy Lando had dealt with (pirates, smugglers, con-artists, thieves, swindlers, politicians and Imperial lackeys), he hated bounty hunters the most.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("scum").getBlueprint();

        assertEquals("I Don't Need Their Scum, Either", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Of all the scum and villainy Lando had dealt with (pirates, smugglers, con-artists, thieves, swindlers, politicians and Imperial lackeys), he hated bounty hunters the most.", card.getLore());
        assertEquals(ExpansionSet.SET_25, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_25);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void IDontNeedTheirScumEitherTakesHoujixOuneeTaOrScannerTechsIntoHand() {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("scum"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("houjix"), scn.GetLSCard("ounee"), scn.GetLSCard("techs"), scn.GetLSCard("stew"));
        scn.LSPlayCard(scn.GetLSCard("scum"), "Take card into hand");
        scn.PassAllResponses();
        assertTrue(LSMayChoose(scn, "houjix"));
        assertTrue(LSMayChoose(scn, "ounee"));
        assertTrue(LSMayChoose(scn, "techs"));
        assertTrue(LSOnlySees(scn, "stew"));
        scn.LSChooseCard(scn.GetLSCard("techs"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("techs"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("scum"));
    }

    private VirtualTableScenario Drain(String... ships) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLSHand(scn.GetLSCard("scum"));
        for (String name : ships) scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(name));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSCard("dantooine"));
        return scn;
    }

    @Test
    public void IDontNeedTheirScumEitherCancelsForceDrainOfLoneSlaveI() {
        var scn = Drain("slave");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("scum"), "Cancel Force drain");
        scn.LSPlayCard(scn.GetLSCard("scum"), "Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("scum"));
    }

    @Test
    public void IDontNeedTheirScumEitherDoesNotCancelOtherForceDrains() {
        for (var ships : List.of(new String[]{"slave", "tie"}, new String[]{"tie"})) {
            var scn = Drain(ships);
            for (int i = 0; i < 10 && !scn.AwaitingLSForceLossPayment(); i++) {
                assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("scum"), "Cancel Force drain"));
                Step(scn);
            }
            assertTrue(scn.AwaitingLSForceLossPayment());
        }
    }

    private VirtualTableScenario Battle(boolean drawDestiny, String... dark) {
        var scn = Start();
        scn.MoveCardsToLSHand(scn.GetLSCard("scum"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("wedge"));
        for (String name : dark) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(name));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToPowerSegment();
        scn.PrepareDSDestiny(5);
        for (int i = 0; i < 40 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("scum"), "Reduce") && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) {
            String decider = scn.GetDecidingPlayer();
            if (!drawDestiny && scn.GetAwaitingDecision(decider).getText().contains("battle destiny?")) scn.PlayerChooseNo(decider);
            else Step(scn);
        }
        return scn;
    }

    private void PlayWithDestinyThree(VirtualTableScenario scn) {
        scn.PrepareLSDestiny(3);
        scn.LSPlayCard(scn.GetLSCard("scum"), "Reduce");
        for (int i = 0; i < 14 && !scn.GetLSCard("scum").getZone().equals(Zone.LOST_PILE); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("scum"));
    }

    @Test
    public void IDontNeedTheirScumEitherSubtractsDestinyFromOpponentsAttritionAndTotalPower() {
        var scn = Battle(true, "vader", "fett");
        int power = scn.GetDSTotalPower();
        int attrition = (int) scn.gameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.LS);
        assertTrue(attrition > 3);
        PlayWithDestinyThree(scn);
        assertEquals(power - 3, scn.GetDSTotalPower());
        assertEquals(attrition - 3, (int) scn.gameState().getBattleState().getAttritionTotal(scn.game(), VirtualTableScenario.LS));
    }

    @Test
    public void IDontNeedTheirScumEitherNeedsAttritionToSubtractFrom() {
        var scn = Battle(false, "vader", "fett");
        assertTrue(scn.IsReachedDamageSegment());
        assertEquals(0, scn.GetDSTotalDestiny());
    }

    @Test
    public void IDontNeedTheirScumEitherNeedsImperialAndBountyHunterInBattleTogether() {
        var scn = Battle(true, "vader", "xizor");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("scum"), "Reduce"));
        scn = Battle(true, "fett", "xizor");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("scum"), "Reduce"));
    }

    private boolean LSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.LS, "blueprintId").contains(scn.GetLSCard(card).getBlueprintId(true));
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
