package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_156_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lightbay", "1_129"); // Tatooine: Docking Bay 94
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("establish", "601_156");
                    put("bay", "12_166"); // Coruscant: Docking Bay
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("corulag", "106_12"); // Corulag
                    put("fondor", "7_283"); // Fondor
                    put("tatooine", "1_289"); // Tatooine
                    put("points", "9_129"); // Mobilization Points
                    put("scarif", "216_17"); // Scarif: Landing Pad Five (Docking Bay), no Light Side Force icon
                    put("storm", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void EstablishControlStatsAreCorrect() {
        /**
         * Title: Establish Control
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNRESTRICTED
         * Destiny: 4
         * Icons: Effect, Coruscant, Episode I, Legacy Block 5
         * Set: Virtual Set 0
         * Lore: Keeping supply routes clear allows rapid distribution of resources to where they are most required.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("establish").getBlueprint();

        assertEquals("Establish Control", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Keeping supply routes clear allows rapid distribution of resources to where they are most required.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.LEGACY_BLOCK_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Table(boolean effect) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveLocationToTable(scn.GetLSCard("lightbay"));
        if (effect) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("establish"));
        return scn;
    }

    private int Generation(boolean effect, String site) {
        var scn = Table(effect);
        if (site != null) scn.MoveCardsToLocation(site.equals("lightbay") ? scn.GetLSCard("lightbay") : scn.GetDSCard(site), scn.GetDSCard("storm"));
        scn.SkipToPhase(Phase.CONTROL);
        return (int) scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), VirtualTableScenario.DS);
    }

    @Test
    public void EstablishControlDeploysOnTable() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("establish"));
        DSReady(scn, 2);
        scn.DSDeployCard(scn.GetDSCard("establish"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("establish"));
    }

    @Test
    public void EstablishControlAddsOneForceGenerationAtDockingBaysYouOccupy() {
        //test1: your docking bay and the opponent's; test2: another site; test3: not occupied
        for (String site : List.of("bay", "lightbay")) assertEquals(Generation(false, site) + 1, Generation(true, site)); //test1
        assertEquals(Generation(false, "cantina"), Generation(true, "cantina")); //test2
        assertEquals(Generation(false, null), Generation(true, null)); //test3
    }

    private boolean Battleground(boolean effect, String site, String who) {
        var scn = Table(effect);
        scn.MoveLocationToTable(scn.GetDSCard("scarif"));
        var location = scn.GetDSCard(site);
        if (who != null) scn.MoveCardsToLocation(location, who.equals("light") ? scn.GetLSCard("luke") : scn.GetDSCard("storm"));
        return Filters.battleground.accepts(scn.game(), location);
    }

    @Test
    public void EstablishControlMakesYourDockingBaysControlledByOpponentBattlegrounds() {
        //test1: your docking bay without a Light Side Force icon, controlled by the opponent; test2: controlled by nobody or by you; test3: without the Effect
        assertTrue(Battleground(true, "scarif", "light")); //test1
        assertFalse(Battleground(true, "scarif", null)); //test2
        assertFalse(Battleground(true, "scarif", "dark"));
        assertFalse(Battleground(false, "scarif", "light")); //test3
    }

    @Test
    public void EstablishControlIsImmuneToAlter() {
        var scn = Table(true);
        assertTrue(ImmuneTo(scn, scn.GetDSCard("establish"), Title.Alter));
    }

    @Test
    public void EstablishControlDeploysCorulagOrFondorFromReserveDeckOncePerGame() {
        //test1: Corulag or Fondor; test2: nothing else; test3: once per game
        var scn = Table(true);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("corulag"), scn.GetDSCard("fondor"), scn.GetDSCard("tatooine"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("establish"), "Corulag or Fondor");
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, "corulag")); //test1
        assertTrue(DSMayChoose(scn, "fondor"));
        assertTrue(DSOnlySees(scn, "tatooine")); //test2
        scn.DSChooseCard(scn.GetDSCard("fondor"));
        for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("fondor"));
        scn.SkipToLSTurn();
        scn.SkipToDSTurn();
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("establish"), "Corulag or Fondor")); //test3
    }

    @Test
    public void EstablishControlIsLostIfMobilizationPointsOnTable() {
        var scn = Table(true);
        scn.MoveCardsToDSHand(scn.GetDSCard("points"));
        DSReady(scn, 3);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("establish"));
        scn.DSDeployCard(scn.GetDSCard("points"));
        for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) Step(scn);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("points"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("establish"));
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

    private void DSReady(VirtualTableScenario scn, int force) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(force);
        scn.SkipToPhase(Phase.DEPLOY);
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
