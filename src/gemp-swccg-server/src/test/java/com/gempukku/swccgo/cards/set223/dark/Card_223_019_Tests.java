package com.gempukku.swccgo.cards.set223.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.decisions.AwaitingDecisionType;
import java.util.function.BooleanSupplier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_223_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kensaric", "8_7"); // Corporal Kensaric
                    put("portal", "6_66"); // Fallen Portal
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                    put("alterLS", "1_71");
                    put("hut", "4_89"); // Dagobah: Yoda's Hut (opponent's non-battleground location)
                    put("warRoom", "1_139"); // Yavin 4: Massassi War Room (opponent's non-battleground location)
                    put("dunes", "1_130"); // Tatooine: Dune Sea (opponent's battleground)
                    put("door", "8_69"); // Endor: Back Door
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                }},
                new HashMap<>() {{
                    put("rumors", "223_19");
                    put("bunker", "8_160"); // Endor: Bunker
                    put("shield", "9_124"); // Endor Shield
                    put("fenson", "8_108"); // Navy Trooper Fenson
                    put("patrol", "8_128"); // Perimeter Patrol
                    put("core", "1_283"); // Death Star: Central Core (your own non-battleground location)
                    put("st1", "1_194");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OminousRumorsStatsAreCorrect() {
        /**
         * Title: Ominous Rumors
         * Side: Dark
         * Type: Effect
         * Subtype: NORMAL
         * Uniqueness: UNIQUE
         * Destiny: 5
         * Icons: Effect, Endor, Virtual Set 23
         * Keywords: Deploys On Location
         * Set: Virtual Set 23
         * Lore: Rumors of a new 'technological terror' filled the galaxy with dread.
         */
        var scn = GetScenario();
        var card = scn.GetDSCard("rumors").getBlueprint();

        assertEquals("Ominous Rumors", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals("Rumors of a new 'technological terror' filled the galaxy with dread.", card.getLore());
        assertEquals(ExpansionSet.SET_23, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
            add(Icon.VIRTUAL_SET_23);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.MoveLocationToTable(scn.GetDSCard("core"));
        return scn;
    }

    private VirtualTableScenario Deploy() {
        var scn = Start();
        for (String name : List.of("hut", "warRoom", "dunes")) scn.MoveLocationToTable(scn.GetLSCard(name));
        scn.MoveCardsToDSHand(scn.GetDSCard("rumors"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("shield"));
        scn.DSDeployCard(scn.GetDSCard("rumors"));
        if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("bunker"))) {
            assertEquals(1, scn.DSGetCardChoiceCount());
            scn.DSChooseCard(scn.GetDSCard("bunker"));
        }
        PassUntil(scn, VirtualTableScenario.DS, scn.GetDSCard("rumors"), "Activate Force");
        return scn;
    }

    @Test
    public void OminousRumorsActivatesForceForEachOpponentsNonBattlegroundLocation() {
        //test1: 2 Force for the two locations; test2: only one of the two choices
        var scn = Deploy();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("bunker"), scn.GetDSCard("rumors")));
        int pile = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("rumors"), "Activate Force");
        boolean again = false;
        for (int i = 0; i < 15 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            again |= Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("rumors"), "Endor Shield");
            Step(scn);
        }
        assertEquals(pile + 2, scn.GetDSForcePileCount()); //test1
        assertFalse(again); //test2
    }

    @Test
    public void OminousRumorsTakesEndorShieldFromForcePileInstead() {
        var scn = Deploy();
        int pile = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("rumors"), "Endor Shield");
        boolean again = false;
        for (int i = 0; i < 15 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            again |= Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("rumors"), "Activate Force");
            if (mayChoose(scn, VirtualTableScenario.DS, scn.GetDSCard("shield"))) scn.DSChooseCard(scn.GetDSCard("shield"));
            else Step(scn);
        }
        assertInHand(scn.GetDSCard("shield"));
        assertEquals(pile - 1, scn.GetDSForcePileCount());
        assertFalse(again);
    }

    @Test
    public void OminousRumorsDeploysOnlyOnBunker() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("rumors"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("rumors")));
    }

    @Test
    public void OminousRumorsCancelsGameTextOfFensonKensaricAndPerimeterPatrol() {
        for (boolean effectOnTable : new boolean[]{true, false}) {
            var scn = Start();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fenson"), scn.GetLSCard("kensaric"), scn.GetDSCard("st1"));
            scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("patrol"));
            if (effectOnTable) scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("rumors"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertEquals(effectOnTable, scn.GetDSCard("fenson").isGameTextCanceled());
            assertEquals(effectOnTable, scn.GetLSCard("kensaric").isGameTextCanceled());
            assertEquals(effectOnTable, scn.GetDSCard("patrol").isGameTextCanceled());
            assertFalse(scn.GetDSCard("st1").isGameTextCanceled());
        }
    }

    private boolean PortalOffered(boolean effectOnTable, String place) {
        var scn = Start();
        var site = scn.GetLSCard(place);
        scn.MoveLocationToTable(site);
        if (effectOnTable) scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("rumors"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("st1"));
        scn.MoveCardsToLSHand(scn.GetLSCard("portal"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        return OfferedUntil(scn, VirtualTableScenario.LS, scn.GetLSCard("portal"), "",
                () -> scn.AwaitingDSWeaponsSegmentActions() || scn.AwaitingLSWeaponsSegmentActions());
    }

    @Test
    public void OminousRumorsStopsFallenPortalAtEndorSites() {
        assertFalse(PortalOffered(true, "door"));
        assertTrue(PortalOffered(false, "door"));
        assertTrue(PortalOffered(true, "bay"));
    }

    @Test
    public void OminousRumorsIsImmuneToAlter() {
        var scn = Start();
        scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("rumors"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obiwan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alterLS"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("alterLS")));
    }

    private boolean OfferedUntil(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text, BooleanSupplier end) {
        for (int i = 0; i < 40 && !end.getAsBoolean(); i++) {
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
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.MULTIPLE_CHOICE) scn.PlayerDecided(decider, "0");
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.CARD_SELECTION && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").getFirst());
        else if (scn.GetAwaitingDecision(decider).getDecisionType() == AwaitingDecisionType.ARBITRARY_CARDS && !scn.GetADParamAsList(decider, "min").getFirst().equals("0"))
            scn.PlayerDecided(decider, scn.GetADParamAsList(decider, "cardId").get(scn.GetADParamAsList(decider, "selectable").indexOf("true")));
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
