package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "13_29"); // Leia, Rebel Princess ([Reflections 3])
                    put("eisley", "1_133"); // Tatooine: Mos Eisley
                    put("momaw", "1_20");
                    put("door", "8_69"); // Endor: Back Door (two Dark Side icons)
                }},
                new HashMap<>() {{
                    put("djas", "201_24");
                    put("trandoshan", "6_126"); // Trandoshan (alien)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void DjasPuhrStatsAreCorrect() {
        /**
         * Title: Djas Puhr
         * Side: Dark
         * Type: Alien
         * Uniqueness: UNIQUE
         * Destiny: 1
         * Deploy: 4
         * Power: 2
         * Ability: 4
         * Forfeit: 4
         * Icons: Alien, Warrior, Virtual Set 1
         * Keywords: Bounty Hunter, Assassin
         * Species: Sakiyan
         * Set: Virtual Set 1
         * Lore: Male Sakiyan, a race often employed as assassins. Bounty hunter. Incredible infrared peripheral vision. Has excellent aural and olfactory senses. Often tracks by scent.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("djas").getBlueprint();

        assertEquals("Djas Puhr", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("Male Sakiyan, a race often employed as assassins. Bounty hunter. Incredible infrared peripheral vision. Has excellent aural and olfactory senses. Often tracks by scent.", card.getLore());
        assertEquals(Species.SAKIYAN, card.getSpecies());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BOUNTY_HUNTER);
            add(Keyword.ASSASSIN);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void DjasPuhrIsPowerDefenseValueAndForfeitPlusOneForEachDarkSideIconHere() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("door"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("djas"));
        assertEquals(2 + 1, scn.GetPower(scn.GetDSCard("djas")));
        assertEquals(4 + 1, scn.GetDefense(scn.GetDSCard("djas")));
        assertEquals(4 + 1, scn.GetForfeit(scn.GetDSCard("djas")));
        scn.MoveCardsToLocation(scn.GetLSCard("door"), scn.GetDSCard("djas"));
        assertEquals(2 + 2, scn.GetPower(scn.GetDSCard("djas")));
        assertEquals(4 + 2, scn.GetDefense(scn.GetDSCard("djas")));
        assertEquals(4 + 2, scn.GetForfeit(scn.GetDSCard("djas")));
    }

    private float TotalAbility(String character) {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character), scn.GetLSCard("leia"));
        return scn.game().getModifiersQuerying().getTotalAbilityAtLocation(scn.gameState(), VirtualTableScenario.DS, scn.GetDSStartingLocation());
    }

    @Test
    public void DjasPuhrKeepsYourTotalAbilityAtSameSiteFromBeingReduced() {
        //Leia, Rebel Princess makes the total ability of aliens at same site 0
        assertEquals(4, TotalAbility("djas"), 0);
        assertEquals(0, TotalAbility("trandoshan"), 0);
    }

    private boolean LeiaMayCancelDrain(String character) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetLSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character));
        scn.MoveCardsToLocation(scn.GetLSCard("eisley"), scn.GetLSCard("leia"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("momaw"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("leia"), "Cancel", scn::AwaitingLSForceLossPayment);
    }

    @Test
    public void DjasPuhrKeepsReflections3LeiaFromCancelingYourForceDrainHere() {
        assertFalse(LeiaMayCancelDrain("djas"));
        assertTrue(LeiaMayCancelDrain("trandoshan"));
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
}
