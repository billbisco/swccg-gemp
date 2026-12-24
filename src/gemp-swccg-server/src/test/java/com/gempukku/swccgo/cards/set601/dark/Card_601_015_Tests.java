package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("camp", "601_15"); // Kashyyyk: Slaving Camp Headquarters
                    put("slaving", "601_16"); // Kashyyyk: Wookiee Slaving Camp (battleground site)
                    put("hunting", "213_15"); // There Are Many Hunting You Now
                    put("vader", "1_168");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void KashyyykSlavingCampHeadquartersStatsAreCorrect() {
        /**
         * Title: Kashyyyk: Slaving Camp Headquarters
         * Side: Dark
         * Type: Location
         * Subtype: SITE
         * Uniqueness: UNIQUE
         * Destiny: 0
         * Icons: Dark Force, Dark Force, Endor, Exterior Site, Interior Site, Planet, Scomp Link, Legacy Block 7
         * Set: Virtual Block 7
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("camp").getBlueprint();

        assertEquals("Kashyyyk: Slaving Camp Headquarters", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.ENDOR);
            add(Icon.EXTERIOR_SITE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Search(int choice) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("slaving"), scn.GetDSCard("vader"), scn.GetDSCard("hunting"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("camp"), "Deploy card");
        for (int i = 0; i < 6 && !scn.DSDecisionAvailable("Choose what to deploy"); i++) scn.PassAllResponses();
        scn.DSDecided(choice);
        return scn;
    }
    @Test
    public void SlavingCampHeadquartersDeploysBattlegroundSiteAndHuntingCard() {
        var scn = Search(0);
        assertTrue(DSMayChoose(scn, "slaving"));
        assertTrue(DSOnlySees(scn, "vader"));
        assertTrue(DSOnlySees(scn, "hunting"));
        scn.DSChooseCard(scn.GetDSCard("slaving"));
        for (int i = 0; i < 30 && !DSMayChoose(scn, "hunting"); i++) Step(scn);
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("slaving"));
        assertTrue(DSMayChoose(scn, "hunting"));
        assertTrue(DSOnlySees(scn, "vader"));
        scn.DSChooseCard(scn.GetDSCard("hunting"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("hunting"));
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("camp"), "Deploy card"));
    }
    @Test
    public void SlavingCampHeadquartersMayDeployOnlyHuntingCard() {
        var scn = Search(2);
        assertTrue(DSOnlySees(scn, "slaving"));
        assertTrue(DSMayChoose(scn, "hunting"));
        scn.DSChooseCard(scn.GetDSCard("hunting"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("hunting"));
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("slaving"));
    }
    @Test
    public void SlavingCampHeadquartersMayDeployOnlyBattlegroundSite() {
        var scn = Search(1);
        assertTrue(DSOnlySees(scn, "hunting"));
        scn.DSChooseCard(scn.GetDSCard("slaving"));
        StepTo(scn, VirtualTableScenario.DS, Phase.DEPLOY);
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("slaving"));
        assertInZone(Zone.RESERVE_DECK, scn.GetDSCard("hunting"));
    }
    @Test
    public void SlavingCampHeadquartersNeedsOneForce() {
        for (int force : new int[]{0, 1}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetDSCard("camp"));
            scn.SkipToPhase(Phase.CONTROL);
            scn.DrainDSForcePileTo(force);
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(force, scn.GetDSForcePileCount());
            assertEquals(force == 1, Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("camp"), "Deploy card"));
        }
    }

    private boolean DSOnlySees(VirtualTableScenario scn, String card) {
        return !mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card))
                && scn.GetADParamAsList(VirtualTableScenario.DS, "blueprintId").contains(scn.GetDSCard(card).getBlueprintId(true));
    }

    private boolean DSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard(card));
    }

    private void StepTo(VirtualTableScenario scn, String player, Phase phase) {
        for (int i = 0; i < 300 && !(scn.GetCurrentPlayer().equals(player) && scn.GetCurrentPhase() == phase
                && player.equals(scn.GetDecidingPlayer()) && scn.DecisionAvailable(player, " action or Pass")); i++) Step(scn);
        assertEquals(player, scn.GetCurrentPlayer());
        assertEquals(phase, scn.GetCurrentPhase());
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
        else if (prompt.startsWith("Choose card to p")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecisionParams(decider).containsKey("results")) scn.PlayerDecided(decider, "0");
        else scn.PlayerPass(decider);
    }

    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        var decision = scn.GetAwaitingDecision(player);
        return decision != null && decision.getDecisionParameters().containsKey("actionId") && scn.ActionAvailable(player, card, text);
    }
}
