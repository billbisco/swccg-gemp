package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_200_103_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bikeLS", "8_83"); // Speeder Bike
                    put("cracken", "200_12"); // General Airen Cracken
                    put("alterLS", "1_71");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("aratech", "200_103");
                    put("atst", "8_172"); // Tempest Scout 1 (AT-ST)
                    put("scoutWalker", "8_171"); // Tempest Scout (AT-ST)
                    put("bike", "8_169"); // Speeder Bike
                    put("walker", "3_154"); // Blizzard 1 (AT-AT)
                    put("watts", "8_104"); // Lieutenant Watts (unique, ability 2)
                    put("igar", "8_94"); // Commander Igar (ability 3)
                    put("scout", "8_92"); // Biker Scout Trooper (not unique)
                    put("tanbris", "1_185"); // Lieutenant Tanbris (no [Endor] icon)
                    put("eisley", "1_295");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AratechCorporationStatsAreCorrect() {
        /**
         * Title: Aratech Corporation
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Effect, Endor, Virtual Set 0
         * Set: Virtual Set 0
         * Lore: Aratech Corporation sent support staff to various Imperial outposts and garrisons. Gave advanced briefings and training to biker scout personnel.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("aratech").getBlueprint();

        assertEquals("Aratech Corporation", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Aratech Corporation sent support staff to various Imperial outposts and garrisons. Gave advanced briefings and training to biker scout personnel.", card.getLore());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
            add(Icon.VIRTUAL_SET_0);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("aratech"));
        return scn;
    }

    @Test
    public void AratechCorporationStrengthensAtStsAndSpeederBikes() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSCard("eisley");
        scn.MoveLocationToTable(site);
        scn.MoveCardsToLocation(site, scn.GetDSCard("scoutWalker"), scn.GetDSCard("bike"), scn.GetDSCard("walker"), scn.GetLSCard("bikeLS"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("scout"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("igar"));
        var cards = List.of(scn.GetDSCard("scoutWalker"), scn.GetDSCard("bike"), scn.GetLSCard("bikeLS"), scn.GetDSCard("walker"));
        var power = cards.stream().map(scn::GetPower).toList();
        var forfeit = cards.stream().map(scn::GetForfeit).toList();
        scn.BoardAsPilot(scn.GetLSCard("bikeLS"), scn.GetLSCard("cracken"));
        int opponentsPower = scn.GetPower(scn.GetLSCard("bikeLS"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("aratech"));
        assertEquals(power.get(0) + 1, scn.GetPower(cards.get(0)));
        assertEquals(power.get(1) + 1, scn.GetPower(cards.get(1)));
        assertEquals(opponentsPower + 1, scn.GetPower(cards.get(2)));
        assertEquals((int) power.get(3), scn.GetPower(cards.get(3)));
        for (int i = 0; i < 4; i++) assertEquals(forfeit.get(i) + (i < 3 ? 1 : 0), scn.GetForfeit(cards.get(i)));
    }

    private VirtualTableScenario StartDeploy(String inHand) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToDSHand(scn.GetDSCard(inHand));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("aratech")));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(inHand.equals("watts") ? new PhysicalCardImpl[]{scn.GetDSCard("atst"), scn.GetDSCard("bike"), scn.GetDSCard("walker")}
                : new PhysicalCardImpl[]{scn.GetDSCard("watts"), scn.GetDSCard("igar"), scn.GetDSCard("scout"), scn.GetDSCard("tanbris")});
        return scn;
    }

    private void DeployBoth(VirtualTableScenario scn, String inHand, String fromDeck) {
        var site = scn.GetDSCard("eisley");
        for (int i = 0; i < 12 && !scn.CardsAtLocation(site, scn.GetDSCard(inHand)) && !scn.CardsAtLocation(site, scn.GetDSCard(fromDeck)); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(fromDeck))) scn.DSChooseCard(scn.GetDSCard(fromDeck));
            else if (mayChoose(scn, VirtualTableScenario.DS, site)) scn.DSChooseCard(site);
            else if (scn.DSChoiceAvailable("Pilot")) scn.DSChoose("Pilot");
            else Step(scn);
        }
        scn.PassAllResponses();
    }

    @Test
    public void AratechCorporationRevealsVehicleToDeployItWithPilotFromReserveDeck() {
        //test1: only a unique [Endor] Imperial pilot of ability < 3; test2: both deploy together; test3: once per deploy phase
        var scn = StartDeploy("atst");
        scn.DSUseCardAction(scn.GetDSCard("aratech"), "Reveal");
        for (int i = 0; i < 6 && !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("watts")); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("atst"))) scn.DSChooseCard(scn.GetDSCard("atst"));
            else Step(scn);
        }
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("watts")));
        for (String other : List.of("igar", "scout", "tanbris")) assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(other))); //test1
        DeployBoth(scn, "atst", "watts");
        assertAtLocation(scn.GetDSCard("eisley"), scn.GetDSCard("atst"));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("atst"), scn.GetDSCard("watts"))); //test2
        scn.LSPass();
        scn.MoveCardsToDSHand(scn.GetDSCard("bike"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("aratech"))); //test3
    }

    @Test
    public void AratechCorporationRevealsPilotToDeployItWithVehicleFromReserveDeck() {
        var scn = StartDeploy("watts");
        scn.DSUseCardAction(scn.GetDSCard("aratech"), "Reveal");
        for (int i = 0; i < 6 && !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("bike")); i++) {
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("watts"))) scn.DSChooseCard(scn.GetDSCard("watts"));
            else Step(scn);
        }
        assertTrue(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("atst")));
        assertFalse(mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("walker")));
        DeployBoth(scn, "watts", "bike");
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("watts")));
    }

    @Test
    public void AratechCorporationNeedsEligibleCardInHand() {
        var scn = StartDeploy("igar");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("aratech")));
    }

    @Test
    public void AratechCorporationIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alterLS"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alterLS")));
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
        else scn.PlayerPass(decider);
    }
}
