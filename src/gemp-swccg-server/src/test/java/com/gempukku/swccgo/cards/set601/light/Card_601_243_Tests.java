package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_243_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("down", "601_243");
                    put("luke", "1_19");
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("fett", "105_4"); // Boba Fett
                    put("shot", "6_154"); // Projective Telepathy
                    put("vader", "1_168");
                    put("tie", "1_304"); // TIE/ln
                    put("roll", "1_270"); // Tallon Roll
                    put("dantooine", "1_282"); // Dantooine
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void PutThatDownStatsAreCorrect() {
        /**
         * Title: Put That Down
         * Side: Light
         * Type: Interrupt
         * Subtype: USED
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Cloud City, Legacy Block 2
         * Set: Virtual Block 2
         * Lore: Lord Vader interceded between the trigger happy mercenary and his target.
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("down").getBlueprint();

        assertEquals("Put That Down", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("Lord Vader interceded between the trigger happy mercenary and his target.", card.getLore());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    private VirtualTableScenario Battle() {
        var scn = Start();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fett"), scn.GetDSCard("vader"), scn.GetLSCard("luke"), scn.GetLSCard("ben"));
        scn.MoveCardsToLSHand(scn.GetLSCard("down"));
        scn.MoveCardsToDSHand(scn.GetDSCard("shot"));
        scn.EnsureDSForcePile(6);
        scn.EnsureLSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    /** Dark Side targets Luke: destiny 2 or 3 captures him, 6 or more makes him lost. */
    private VirtualTableScenario LukeAboutToLeave(int destiny, boolean play) {
        var scn = Battle();
        scn.DSPlayCard(scn.GetDSCard("shot"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PrepareDSDestiny(destiny);
        for (int i = 0; i < 20 && !Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("down"), "instead"); i++) {
            Step(scn);
        }
        assertTrue(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("down"), "instead"));
        if (play) {
            scn.LSPlayCard(scn.GetLSCard("down"), "instead");
            for (int i = 0; i < 20 && !scn.LSDecisionAvailable("weapons segment action"); i++) Step(scn);
        }
        else scn.LSPass();
        return scn;
    }

    @Test
    public void PutThatDownMakesCharacterAboutToBeCapturedOrLostHitInstead() {
        for (int destiny : new int[]{3, 6}) {
            var scn = LukeAboutToLeave(destiny, true);
            assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
            assertTrue(scn.GetLSCard("luke").isHit());
            assertFalse(scn.GetLSCard("luke").isCaptive());
            assertInZone(Zone.USED_PILE, scn.GetLSCard("down"));
        }
    }

    @Test
    public void PutThatDownMayBeDeclined() {
        var scn = LukeAboutToLeave(6, false);
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("weapons segment action"); i++) Step(scn);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
        assertInHand(scn.GetLSCard("down"));
    }

    @Test
    public void PutThatDownKeepsCharacterFromBeingLostOnlyUntilDamageSegment() {
        var scn = LukeAboutToLeave(6, true);
        for (var reason : new TargetingReason[]{TargetingReason.TO_BE_CAPTURED, TargetingReason.TO_BE_LOST}) {
            assertFalse(Filters.canBeTargetedBy(scn.GetDSCard("shot"), reason).accepts(scn.game(), scn.GetLSCard("luke")));
        }
        for (int i = 0; i < 60 && scn.IsActiveBattle(); i++) {
            if (!scn.IsReachedDamageSegment()) assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
            Step(scn);
        }
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
    }

    @Test
    public void PutThatDownIsNotOfferedOutsideWeaponsSegment() {
        var scn = Battle();
        scn.SkipToDamageSegment(false);
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("luke"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
        assertInHand(scn.GetLSCard("down"));
    }

    @Test
    public void PutThatDownActivatesTwoForceWhenOpponentPlaysInterruptDuringBattle() {
        var scn = Battle();
        scn.DSPlayCard(scn.GetDSCard("shot"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("down"), "Activate 2 Force");
        int pile = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("down"), "Activate 2 Force");
        for (int i = 0; i < 6 && scn.GetLSForcePileCount() < pile + 2; i++) Step(scn);
        assertEquals(pile + 2, scn.GetLSForcePileCount());
    }

    @Test
    public void PutThatDownMakesStarshipAboutToBeLostHitInstead() {
        var scn = Start();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard("tie"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLSHand(scn.GetLSCard("down"));
        scn.MoveCardsToDSHand(scn.GetDSCard("roll"));
        scn.EnsureDSForcePile(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("dantooine"));
        scn.DSPlayCard(scn.GetDSCard("roll"));
        scn.DSChooseCard(scn.GetDSCard("tie"));
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PrepareDSDestiny(6);
        scn.PrepareLSDestiny(1);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("down"), "instead");
        scn.LSPlayCard(scn.GetLSCard("down"), "instead");
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("weapons segment action"); i++) Step(scn);
        assertAtLocation(scn.GetDSCard("dantooine"), scn.GetLSCard("xwing"));
        assertTrue(scn.GetLSCard("xwing").isHit());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("down"));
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
