package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import java.util.stream.Stream;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_191_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lsbike", "8_83"); // Speeder Bike
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("aratech", "601_191");
                    put("bike", "8_169"); // Speeder Bike
                    put("atst", "8_171"); // Tempest Scout (AT-ST)
                    put("atat", "3_155");
                    put("avarik", "8_95"); // Corporal Avarik (unique [Endor] Imperial pilot, ability 1)
                    put("igar", "8_94"); // Commander Igar (ability 3)
                    put("biker", "8_92"); // Biker Scout Trooper (not unique)
                    put("ozzel", "3_82"); // Admiral Ozzel (not [Endor])
                    put("floater", "2_157"); // Mobquet A-1 Deluxe Floater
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
         * Icons: Effect, Endor, Legacy Block 3
         * Set: Virtual Block 3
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
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
            add(Icon.LEGACY_BLOCK_3);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void AratechCorporationMakesAtStsAndSpeederBikesPowerAndForfeitPlusOne() {
        //test1: AT-STs and speeder bikes, also opponent's; test2: no other vehicle
        var scn = Start();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("bike"), scn.GetDSCard("atst"), scn.GetDSCard("floater"), scn.GetLSCard("lsbike"));
        scn.BoardAsPilot(scn.GetDSCard("bike"), scn.GetDSCard("biker"));
        scn.BoardAsPilot(scn.GetLSCard("lsbike"), scn.GetLSCard("luke"));
        PhysicalCardImpl[] vehicles = {scn.GetDSCard("bike"), scn.GetDSCard("atst"), scn.GetLSCard("lsbike"), scn.GetDSCard("floater")};
        int[] power = new int[4];
        int[] forfeit = new int[4];
        for (int i = 0; i < 4; i++) {
            power[i] = scn.GetPower(vehicles[i]);
            forfeit[i] = scn.GetForfeit(vehicles[i]);
        }
        scn.MoveCardsToSideOfTable(scn.GetDSCard("aratech"));
        for (int i = 0; i < 4; i++) {
            assertEquals(power[i] + (i < 3 ? 1 : 0), scn.GetPower(vehicles[i])); //test1 test2
            assertEquals(forfeit[i] + (i < 3 ? 1 : 0), scn.GetForfeit(vehicles[i]));
        }
    }

    private VirtualTableScenario WithInHand(String... cards) {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("aratech"));
        for (String card : cards) scn.MoveCardsToDSHand(scn.GetDSCard(card));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("aratech"), "Reveal"));
        scn.MoveCardsToTopOfDSReserveDeck(Stream.of("bike", "atst", "atat", "avarik", "igar", "biker", "ozzel", "floater")
                .filter(x -> !List.of(cards).contains(x)).map(scn::GetDSCard).toArray(PhysicalCardImpl[]::new));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    private void Reveal(String revealed, String vehicle, String found, String... notFound) {
        var scn = WithInHand(revealed);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("aratech"), "Reveal");
        scn.DSChooseCard(scn.GetDSCard(revealed));
        for (int i = 0; i < 12 && !DSMayChoose(scn, found); i++) Step(scn);
        assertTrue(DSMayChoose(scn, found));
        for (String card : notFound) assertTrue(DSOnlySees(scn, card));
        scn.DSChooseCard(scn.GetDSCard(found));
        for (int i = 0; i < 12 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard(vehicle));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard(vehicle), scn.GetDSCard("avarik")));
        int cost = Math.round(scn.GetDSCard(vehicle).getBlueprint().getDeployCost() + scn.GetDSCard("avarik").getBlueprint().getDeployCost());
        assertEquals(force - cost, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("aratech"), "Reveal"));
    }

    @Test
    public void AratechCorporationRevealedVehicleDeploysWithUniqueEndorPilotOfAbilityLessThanThree() {
        Reveal("bike", "bike", "avarik", "igar", "biker", "ozzel");
    }

    @Test
    public void AratechCorporationRevealedPilotDeploysWithAtStOrSpeederBike() {
        Reveal("avarik", "atst", "atst", "atat", "floater");
    }

    @Test
    public void AratechCorporationNeedsVehicleOrPilotInHand() {
        var scn = WithInHand("igar", "biker", "ozzel", "floater");
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("aratech"), "Reveal"));
    }

    @Test
    public void AratechCorporationIsImmuneToAlter() {
        var scn = Start();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("aratech"));
        assertTrue(ImmuneTo(scn, scn.GetDSCard("aratech"), Title.Alter));
        assertFalse(ImmuneTo(scn, scn.GetDSCard("aratech"), Title.Sense));
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean ImmuneTo(VirtualTableScenario scn, PhysicalCardImpl card, String title) {
        return scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), card, title);
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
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
}
