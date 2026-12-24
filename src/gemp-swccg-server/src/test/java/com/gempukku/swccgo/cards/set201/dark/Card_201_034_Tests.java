package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BooleanSupplier;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_201_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("filler", "1_28");
                }},
                new HashMap<>() {{
                    put("design", "201_34");
                    put("emperor", "9_109"); // Emperor Palpatine
                    put("vader", "1_168");
                    put("decree", "5_120"); // Imperial Decree
                    put("bargain", "7_233"); // No Bargain
                    put("abyss", "5_111");
                    put("crossfire", "8_121");
                    put("shield", "9_124"); // Endor Shield, immune to Alter but deploys on a site
                    put("location", "4_126"); // Location, Location, Location, not immune to Alter
                    put("deathstar", "2_143"); // Death Star
                    put("bay", "7_282"); // Executor: Docking Bay
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AccordingToMyDesignStatsAreCorrect() {
        /**
         * Title: According To My Design
         * Side: Dark
         * Type: Interrupt
         * Destiny: 4
         * Uniqueness: UNIQUE
         * Icons: Interrupt, Virtual Set 1
         * Keywords: none
         * Set: Virtual Set 1
         * Lore: 'Your fleet is lost. And your friends on the Endor moon will not survive. There is no escape, my young apprentice.'
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("design").getBlueprint();

        assertEquals("According To My Design", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        assertEquals("'Your fleet is lost. And your friends on the Endor moon will not survive. There is no escape, my young apprentice.'", card.getLore());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>(List.of(CardType.INTERRUPT)));
        scn.BlueprintIconCheck(card, new ArrayList<>(List.of(Icon.INTERRUPT, Icon.VIRTUAL_SET_1)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Played() {
        var scn = GetScenario();
        scn.StartGame();
        scn.DSExpectDecision("Choose starting interrupt");
        scn.DSChooseCard(scn.GetDSCard("design"));
        return scn;
    }

    private boolean Seen(VirtualTableScenario scn, String key) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(key));
    }

    @Test
    public void AccordingToMyDesignDeploysEmperorAndUpToThreeEffectsThenLightSideGoesFirst() {
        //test1: Emperor, no other character; test2: Effects that qualify; test3: three at most; test4: Light Side first, Interrupt lost
        var scn = Played();
        StepUntil(scn, () -> Seen(scn, "decree"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor")); //test1
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("vader"));
        assertTrue(Seen(scn, "bargain")); //test2
        assertTrue(Seen(scn, "abyss"));
        assertTrue(Seen(scn, "crossfire"));
        assertFalse(Seen(scn, "shield"));
        assertFalse(Seen(scn, "location"));
        for (String effect : new String[]{"decree", "bargain", "abyss"}) {
            StepUntil(scn, () -> Seen(scn, effect));
            scn.DSChooseCard(scn.GetDSCard(effect));
        }
        StepUntil(scn, () -> scn.GetCurrentPhase() == Phase.ACTIVATE);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("decree"), scn.GetDSCard("bargain"), scn.GetDSCard("abyss")); //test3
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("crossfire"));
        assertEquals(VirtualTableScenario.LS, scn.GetCurrentPlayer()); //test4
        assertEquals(1, scn.GetDSLostPileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("design"));
    }

    @Test
    public void AccordingToMyDesignMayDeployNoEffects() {
        var scn = Played();
        StepUntil(scn, () -> Seen(scn, "decree"));
        assertEquals(0, scn.DSGetChoiceMin());
        scn.DSDecline();
        StepUntil(scn, () -> scn.GetCurrentPhase() == Phase.ACTIVATE);
        for (String effect : new String[]{"decree", "bargain", "abyss", "crossfire"})
            assertFalse(scn.GetDSCard(effect).getZone() == Zone.SIDE_OF_TABLE);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("emperor"));
    }

    @Test
    public void AccordingToMyDesignMayNotBePlayedWithYourStarshipSiteOrDeathStarOnTable() {
        for (String location : new String[]{"deathstar", "bay"}) {
            var scn = GetScenario();
            scn.MoveLocationToTable(scn.GetDSCard(location));
            scn.StartGame();
            assertFalse(scn.DSDecisionAvailable("Choose starting interrupt"));
        }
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
