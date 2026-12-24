package com.gempukku.swccgo.cards.set226.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("gun", "1_152"); // Blaster
                    put("leia", "1_17"); // Leia Organa (spy)
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("garindan", "226_4");
                    put("storm", "1_194"); // Stormtrooper (Imperial)
                    put("fett", "105_4"); // Boba Fett (no Imperial)
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("own", "1_195"); // Tonnika Sisters (spy)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void GarindanImperialSpyStatsAreCorrect() {
        /**
         * Title: Garindan, Imperial Spy
         * Side: Dark
         * Type: Alien, Imperial
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Deploy: 2
         * Power: 1
         * Ability: 1
         * Forfeit: 3
         * Icons: Alien, Imperial, Virtual Set 26
         * Keywords: Spy
         * Species: Kubaz
         * Persona: Garindan
         * Set: Virtual Set 26
         * Lore: Long-nosed, male Kubaz from Kubindi. Spy. Squealed on Obi-Wan and Luke outside Docking Bay 94. Works for Jabba the Hutt or the highest bidder. Not particularly brave.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("garindan").getBlueprint();

        assertEquals("Garindan, Imperial Spy", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals("Long-nosed, male Kubaz from Kubindi. Spy. Squealed on Obi-Wan and Luke outside Docking Bay 94. Works for Jabba the Hutt or the highest bidder. Not particularly brave.", card.getLore());
        assertEquals(Species.KUBAZ, card.getSpecies());
        assertTrue(card.hasPersona(Persona.GARINDAN));
        assertEquals(ExpansionSet.SET_26, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.IMPERIAL);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private int ForceToMove(String character, boolean garindanThere) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard(character));
        scn.MoveCardsToLocation(garindanThere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("garindan"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSMoveCard(scn.GetDSCard(character), scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void GarindanImperialSpyLetsImperialsMoveToHereForFree() {
        assertEquals(0, ForceToMove("storm", true));
        assertEquals(1, ForceToMove("storm", false));
        assertEquals(1, ForceToMove("fett", true));
    }

    private VirtualTableScenario LukeFires(boolean garindanHere, String target) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetDSCard("fett"), scn.GetLSCard("luke"), scn.GetLSCard("han"));
        scn.MoveCardsToLocation(garindanHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("garindan"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("gun"));
        scn.EnsureDSForcePile(2);
        scn.EnsureLSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("gun"), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        for (int i = 0; i < 12 && !scn.DecisionAvailable(VirtualTableScenario.DS, "Just drew") && !scn.DecisionAvailable(VirtualTableScenario.DS, "DESTINY_DRAWN"); i++) Step(scn);
        assertTrue(scn.DecisionAvailable(VirtualTableScenario.DS, "Just drew") || scn.DecisionAvailable(VirtualTableScenario.DS, "DESTINY_DRAWN"));
        return scn;
    }

    @Test
    public void GarindanImperialSpyIsPlacedInUsedPileToCancelWeaponDestinyTargetingYourOtherCharacterHere() {
        var scn = LukeFires(true, "fett");
        scn.DSUseCardAction(scn.GetDSCard("garindan"), "Cancel weapon destiny");
        for (int i = 0; i < 14 && !scn.AwaitingDSWeaponsSegmentActions(); i++) Step(scn);
        assertInZone(Zone.USED_PILE, scn.GetDSCard("garindan"));
        assertFalse(scn.GetDSCard("fett").isHit());
    }

    @Test
    public void GarindanImperialSpyDoesNotCancelWeaponDestinyTargetingHimselfOrFromElsewhere() {
        for (var scn : List.of(LukeFires(true, "garindan"), LukeFires(false, "fett"))) {
            assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("garindan"), "Cancel weapon destiny"));
        }
    }

    private VirtualTableScenario Undercover(boolean light, boolean garindanHere) {
        var scn = Start();
        var spy = light ? scn.GetLSCard("leia") : scn.GetDSCard("own");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), spy);
        scn.MakeCardGoUndercover(spy);
        scn.MoveCardsToLocation(garindanHere ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("garindan"));
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void GarindanImperialSpyIsPlacedInUsedPileToMakeUndercoverSpyHereLost() {
        //an Undercover spy of either player
        for (boolean light : new boolean[]{true, false}) {
            var scn = Undercover(light, true);
            var spy = light ? scn.GetLSCard("leia") : scn.GetDSCard("own");
            scn.DSUseCardAction(scn.GetDSCard("garindan"), "Undercover");
            if (scn.DSDecisionAvailable("Choose Undercover spy")) scn.DSChooseCard(spy);
            scn.PassAllResponses();
            assertInZone(Zone.LOST_PILE, spy);
            assertInZone(Zone.USED_PILE, scn.GetDSCard("garindan"));
        }
    }

    @Test
    public void GarindanImperialSpyNeedsUndercoverSpyHere() {
        var scn = Undercover(true, false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("garindan")));
        scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("garindan"), scn.GetLSCard("leia"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("garindan")));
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
}
