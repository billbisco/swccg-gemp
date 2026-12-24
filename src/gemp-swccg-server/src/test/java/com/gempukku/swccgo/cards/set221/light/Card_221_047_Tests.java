package com.gempukku.swccgo.cards.set221.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class Card_221_047_Tests {
    private static final StartingSetup LS_START = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "208_25"); // He Is The Chosen One
                put("pyre", "217_34"); // Endor: Anakin's Funeral Pyre
                put("prophecy", "208_14"); // Prophecy Of The Force
                put("village", "8_73"); // Endor: Ewok Village
                put("conflict", "9_34"); // I Feel The Conflict
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChoose("Left");
        }
    };

    private static final StartingSetup LS_STARTING_INTERRUPT = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            if (scn.LSDecisionAvailable("Choose starting interrupt")) scn.LSChooseCard(scn.GetLSCard("destiny"));
        }
    };

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("destiny", "221_47");
                    put("his", "221_66"); // His Destiny
                    put("free1", "200_43");
                    put("free2", "200_42");
                    put("free3", "200_41");
                    put("bacta", "1_43"); // Bacta Tank (not immune to Alter)
                    put("jedi", "9_24"); // Luke Skywalker, Jedi Knight (ability 6)
                    put("luke", "1_19"); // Luke Skywalker (ability 4)
                }},
                new HashMap<>() {{
                    put("vader", "7_175"); // Lord Vader (may 'choke')
                    put("lightning", "9_136"); // Force Lightning
                    put("emperor", "9_109"); // Emperor Palpatine
                }},
                30, 30, LS_START, StartingSetup.DefaultDSGroundLocation,
                LS_STARTING_INTERRUPT, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AnakinsDestinyStatsAreCorrect() {
        /**
         * Title: Anakin's Destiny
         * Side: Light
         * Type: Interrupt
         * Subtype: LOST_OR_STARTING
         * Uniqueness: UNIQUE
         * Destiny: 4
         * Icons: Interrupt, Death Star Ii, Virtual Set 21
         * Set: Virtual Set 21
         * Lore: 'A vergence, you say?'
         */
        var scn = GetScenario();
        var card = scn.GetLSCard("destiny").getBlueprint();

        assertEquals("Anakin's Destiny", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals("'A vergence, you say?'", card.getLore());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }

    @Test
    public void AnakinsDestinyDeploysHisDestinyAndTwoFreeEffectsAlwaysImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("his"));
        assertTrue(LSMayChoose(scn, "free1"));
        assertTrue(scn.LSGetADParamAsList("blueprintId").stream().noneMatch(id -> id.equals("1_43")));
        PassUntilGameStarts(scn);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("free1"), scn.GetLSCard("free2"));
        assertNotEquals(Zone.SIDE_OF_TABLE, scn.GetLSCard("free3").getZone());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("destiny"));
    }

    private void PassUntilGameStarts(VirtualTableScenario scn) {
        while (!scn.AwaitingDSActivatePhaseActions()) {
            if (scn.LSDecisionAvailable("Choose card to deploy")) scn.LSChooseCard(scn.GetLSCard(scn.GetLSCard("free1").getZone().isInPlay() ? "free2" : "free1"));
            else scn.PlayerPass(scn.GetDecidingPlayer());
        }
    }

    private VirtualTableScenario Battle(String target, boolean choke) {
        var scn = Start();
        PassUntilGameStarts(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("emperor"), scn.GetLSCard(target));
        scn.MoveCardsToLSHand(scn.GetLSCard("destiny"));
        scn.MoveCardsToDSHand(scn.GetDSCard("lightning"));
        scn.EnsureDSForcePile(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        if (choke) scn.DSUseCardAction(scn.GetDSCard("vader"));
        else scn.DSPlayLostInterrupt(scn.GetDSCard("lightning"));
        if (!choke) scn.DSChooseCard(scn.GetDSCard("emperor"));
        scn.DSChooseCard(scn.GetLSCard(target));
        return scn;
    }

    @Test
    public void AnakinsDestinyCancelsAttemptToChokeYourCharacterOfAbilityMoreThanFour() {
        var scn = Battle("jedi", true);
        scn.LSPlayCard(scn.GetLSCard("destiny"));
        scn.LSChooseCard(scn.GetLSCard("jedi"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jedi"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("destiny"));
    }

    @Test
    public void AnakinsDestinyCancelsForceLightningTargetingYourCharacterOfAbilityMoreThanFour() {
        var scn = Battle("jedi", false);
        PassUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("destiny"), "Cancel");
        scn.LSPlayCard(scn.GetLSCard("destiny"));
        scn.LSChooseCard(scn.GetLSCard("jedi"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("jedi"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("destiny"), scn.GetDSCard("lightning"));
    }

    @Test
    public void AnakinsDestinyDoesNotProtectCharacterOfAbilityFour() {
        for (boolean choke : new boolean[]{true, false}) {
            var scn = Battle("luke", choke);
            for (int i = 0; i < 20 && scn.GetLSCard("luke").getZone().isInPlay(); i++) {
                assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("destiny"), "Cancel"));
                if (scn.LSDecisionAvailable("weapons segment")) break;
                Step(scn);
            }
        }
    }

    private boolean LSMayChoose(VirtualTableScenario scn, String card) {
        return mayChoose(scn, VirtualTableScenario.LS, scn.GetLSCard(card));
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
