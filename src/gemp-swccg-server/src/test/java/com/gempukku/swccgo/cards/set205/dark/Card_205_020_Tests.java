package com.gempukku.swccgo.cards.set205.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_205_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ben", "15_9");
                    put("han", "1_11"); // Han Solo (a smuggler)
                    put("dash", "10_6"); // Dash Rendar (a smuggler)
                    put("eyes", "5_56"); // Keep Your Eyes Open
                }},
                new HashMap<>() {{
                    put("man", "205_20");
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "9_113"); // Lord Vader (a leader)
                    put("xizor", "10_53"); // Vigo (not a leader)
                    put("farm", "1_291"); // Tatooine: Docking Bay 94
                    put("card", "1_314");
                    put("other", "1_241");
                    put("top", "1_304");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PointManStatsAreCorrect() {
        /**
         * Title: Point Man
         * Side: Dark
         * Type: Interrupt
         * Subtype: USED_OR_LOST
         * Uniqueness: UNRESTRICTED
         * Destiny: 5
         * Icons: Interrupt, Cloud City, Virtual Set 5
         * Set: Virtual Set 5
         * Lore: In a military situation, on a regional or galactic scale, commands sometimes get misinterpreted. A local commander giving orders is far more reliable.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("man").getBlueprint();

        assertEquals("Point Man", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("In a military situation, on a regional or galactic scale, commands sometimes get misinterpreted. A local commander giving orders is far more reliable.", card.getLore());
        assertEquals(ExpansionSet.SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario LightBattle(String dark) {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("farm"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(dark), scn.GetLSCard("ben"));
        scn.MoveCardsToLocation(scn.GetDSCard("farm"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("man"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        for (int i = 0; i < 12 && !Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("man"), "trooper") && !scn.LSDecisionAvailable("weapons segment action"); i++) {
            Step(scn);
        }
        return scn;
    }

    @Test
    public void PointManMovesTrooperAsReactToBattleWhereYouHaveLeader() {
        var scn = LightBattle("vader");
        assertTrue(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("man"), "trooper"));
        scn.DSPlayCard(scn.GetDSCard("man"), "trooper");
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("weapons segment action"); i++) Step(scn);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("trooper")));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("man"));
        scn = LightBattle("xizor");
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("man"), "trooper"));
    }

    @Test
    public void PointManDuringDrawPhaseExchangesCardFromHandForCardFromForcePile() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("man"), scn.GetDSCard("card"), scn.GetDSCard("other"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("top"));
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("man"), "Used Pile"));
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPlayCard(scn.GetDSCard("man"), "Used Pile");
        scn.DSChooseCard(scn.GetDSCard("card"));
        for (int i = 0; i < 12 && scn.GetDSCard("top").getZone() != Zone.HAND; i++) {
            if (DSMayChoose(scn, "top")) scn.DSChooseCard(scn.GetDSCard("top"));
            else Step(scn);
        }
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("top"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"), scn.GetDSCard("man"));
        assertEquals(scn.GetDSCard("man"), scn.GetTopOfDSUsedPile());
    }

    @Test
    public void PointManMayBePlayedInOpponentsDrawPhaseToo() {
        var scn = Start();
        scn.MoveCardsToDSHand(scn.GetDSCard("man"), scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DRAW);
        scn.LSPass();
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("man"), "Used Pile"));
    }

    @Test
    public void PointManCancelsKeepYourEyesOpenDuringBattleAtSite() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("farm"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("han"), scn.GetLSCard("dash"));
        scn.MoveCardsToDSHand(scn.GetDSCard("man"));
        scn.MoveCardsToLSHand(scn.GetLSCard("eyes"));
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("eyes"), "Move");
        scn.LSPlayCard(scn.GetLSCard("eyes"), "Move");
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("man"), "Cancel");
        scn.DSPlayCard(scn.GetDSCard("man"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("man"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("eyes"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"), scn.GetLSCard("dash"));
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
        else if (prompt.startsWith("Choose card to put on Lost Pile") || prompt.startsWith("Choose card to be lost")) scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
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
