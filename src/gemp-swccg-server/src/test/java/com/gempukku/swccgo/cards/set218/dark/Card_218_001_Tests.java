package com.gempukku.swccgo.cards.set218.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_218_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("lshoth", "3_55"); // Hoth (Light Side)
                }},
                new HashMap<>() {{
                    put("command", "218_1");
                    put("piett", "9_98"); // Admiral Piett
                    put("tagge", "1_178"); // General Tagge
                    put("moff", "9_117"); // Moff Jerjerrod
                    put("veers", "3_87"); // General Veers
                    put("vader", "1_168");
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("naboo", "12_169"); // Naboo
                    put("hoth", "3_143"); // Hoth (Dark Side)
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void ImperialCommandInRangeStatsAreCorrect() {
        /**
         * Title: Imperial Command & In Range
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Virtual Set 18
         * Set: Virtual Set 18
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("command").getBlueprint();

        assertEquals("Imperial Command & In Range", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_18);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void ImperialCommandTakesAdmiralOrGeneralIntoHand() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("command"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("command"), "Take card");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "piett"));
        assertTrue(DSMayChoose(scn, "tagge"));
        assertTrue(DSOnlySees(scn, "moff"));
        assertTrue(DSOnlySees(scn, "vader"));
        scn.DSChooseCard(scn.GetDSCard("piett"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("piett"));
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSCard("command").getZone());
    }

    private VirtualTableScenario Battle(boolean system, String... darkCharacters) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        var location = system ? scn.GetDSCard("naboo") : scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(location, scn.GetLSCard(system ? "xwing" : "luke"));
        if (system) scn.MoveCardsToLocation(location, scn.GetDSCard("destroyer"));
        for (String character : darkCharacters) {
            if (system) scn.BoardAsPilot(scn.GetDSCard("destroyer"), scn.GetDSCard(character));
            else scn.MoveCardsToLocation(location, scn.GetDSCard(character));
        }
        scn.MoveCardsToDSHand(scn.GetDSCard("command"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(location);
        return scn;
    }

    @Test
    public void ImperialCommandLimitsOpponentToOneBattleDestinyWithAdmiralAtSystemOrGeneralAtSite() {
        //test1: admiral at a system; test2: general at a site; test3: general at a system or admiral at a site do not work
        for (boolean system : new boolean[]{true, false}) {
            var scn = Battle(system, system ? "piett" : "tagge");
            assertTrue(scn.GetLSBattleDestinyLimit() > 1);
            scn.DSPlayCard(scn.GetDSCard("command"), "Limit");
            scn.PassAllResponses();
            assertEquals(1, scn.GetLSBattleDestinyLimit()); //test1 test2
            scn = Battle(system, system ? "veers" : "piett");
            assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("command"), "Limit")); //test3
        }
    }

    private int DarkTotalBattleDestiny(boolean play, String companion) {
        var scn = Battle(false, "tagge", companion);
        if (play) {
            scn.DSPlayCard(scn.GetDSCard("command"), "Limit");
            scn.PassAllResponses();
        }
        scn.PrepareDSDestiny(3);
        for (int i = 0; i < 80 && scn.IsActiveBattle() && !scn.IsReachedDamageSegment(); i++) Step(scn);
        assertTrue(scn.IsReachedDamageSegment());
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void ImperialCommandAddsOneToYourTotalBattleDestinyWithMoffInBattle() {
        assertEquals(DarkTotalBattleDestiny(false, "moff") + 1, DarkTotalBattleDestiny(true, "moff"));
        assertEquals(DarkTotalBattleDestiny(false, "vader"), DarkTotalBattleDestiny(true, "vader"));
    }

    @Test
    public void ImperialCommandRaisesYourConvertedLocationAsUsedInterrupt() {
        //test1: your location is on top again; test2: Used Interrupt
        var scn = Start();
        scn.MoveCardsToHand(scn.GetDSCard("hoth"), scn.GetLSCard("lshoth"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployLocation(scn.GetDSCard("hoth"));
        scn.PassAllResponses();
        scn.MoveCardsToDSHand(scn.GetDSCard("command"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DSActivateForceCheat(1);
        scn.LSDeployLocation(scn.GetLSCard("lshoth"));
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, scn.GetLSCard("lshoth").getZone());
        assertEquals(Zone.CONVERTED_LOCATIONS, scn.GetDSCard("hoth").getZone());
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("command"), "Raise");
        scn.DSChooseCard(scn.GetLSCard("lshoth"));
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, scn.GetDSCard("hoth").getZone()); //test1
        assertEquals(Zone.TOP_OF_USED_PILE, scn.GetDSCard("command").getZone()); //test2
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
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
