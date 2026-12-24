package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1106_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("lsCombat", "1_28");
                    put("senator", "12_8");
                    put("other", "1_20");
                }},
                new HashMap<>() {{
                    put("ability", "1106_27");
                    put("barrier", "1_249");
                    put("mara", "200_86");
                    put("fett", "13_59");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("taa", "12_113");
                    put("combat", "1_196");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AbilityAbilityAbilityStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ability").getBlueprint();

        assertEquals("Ability, Ability, Ability", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AbilityAbilityAbilityDeploysOnTable() {
        var scn = GetScenario();
        var ability = scn.GetDSCard("ability");

        scn.StartGame();
        scn.MoveCardsToDSHand(ability);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(ability));
        scn.DSDeployCard(ability);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, ability);
    }

    @Test
    public void AbilityAbilityAbilityPreventsPlayingImperialBarrier() {
        var scn = GetScenario();
        var ability = scn.GetDSCard("ability");
        var barrier = scn.GetDSCard("barrier");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(ability);
        scn.MoveCardsToDSHand(barrier);
        scn.MoveCardsToLSHand(luke);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(luke));
        scn.LSPlayCard(luke);
        scn.LSChooseCard(site);
        scn.PassAllResponses();
        assertFalse(scn.DSPlayUsedInterruptAvailable(barrier));
    }

    @Test
    public void AbilityAbilityAbilityMakesSenatorsOfBothSidesDeployPlusTwo() {
        var scn = GetScenario();
        var ability = scn.GetDSCard("ability");
        var taa = scn.GetDSCard("taa");
        var senator = scn.GetLSCard("senator");
        var other = scn.GetLSCard("other");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        float taaCost = costAt(scn, taa, site);
        float senatorCost = costAt(scn, senator, site);
        float otherCost = costAt(scn, other, site);
        scn.MoveCardsToDSSideOfTable(ability);
        assertEquals(taaCost + 2, costAt(scn, taa, site), scn.epsilon);
        assertEquals(senatorCost + 2, costAt(scn, senator, site), scn.epsilon);
        assertEquals(otherCost, costAt(scn, other, site), scn.epsilon);
    }

    private float costAt(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card, card, site,
                false, null, false, 0, null, false);
    }

    @Test
    public void AbilityAbilityAbilityRetrievesTopmostCharacterWithoutPermanentWeaponOrMaintenance() {
        for (boolean take : List.of(true, false)) {
            var scn = GetScenario();
            var ability = scn.GetDSCard("ability");
            var trooper = scn.GetDSCard("trooper");
            var barrier = scn.GetDSCard("barrier");
            var mara = scn.GetDSCard("mara");
            var fett = scn.GetDSCard("fett");
            var deeper = scn.GetDSFiller(1);
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(ability);
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
            for (var card : List.of(deeper, trooper, fett, mara, barrier))
                scn.MoveCardsToTopOfDSLostPile(card);
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSUseCardAction(site, "Initiate battle");
            scn.PassForceUseResponses();
            while (scn.DSGetDecision() == null)
                scn.LSPass();
            assertTrue(scn.DSCardActionAvailable(ability, "Retrieve topmost character"));
            if (take)
                scn.DSUseCardAction(ability, "Retrieve topmost character");
            scn.PassAllResponses();
            if (take && scn.DSHasCardChoiceAvailable(trooper))
                scn.DSChooseCard(trooper);
            scn.PassAllResponses();
            assertEquals(!take, scn.GetDSLostPile().contains(trooper));
            for (var card : List.of(deeper, fett, mara, barrier))
                assertTrue(scn.GetDSLostPile().contains(card));
        }
    }

    @Test
    public void AbilityAbilityAbilityDoesNotRetrieveWhenOpponentInitiatesTheBattle() {
        var scn = GetScenario();
        var ability = scn.GetDSCard("ability");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(ability);
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfDSLostPile(trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 6; i++) {
            assertFalse(scn.DSGetDecision() != null && scn.DSCardActionAvailable(ability, "Retrieve"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.GetDSLostPile().contains(trooper));
    }

    @Test
    public void AbilityAbilityAbilityTradesTopReserveCardForAnyCombatCard() {
        for (boolean own : List.of(true, false)) {
            var scn = GetScenario();
            var ability = scn.GetDSCard("ability");
            var vader = scn.GetDSCard("vader");
            var luke = scn.GetLSCard("luke");
            var combat = scn.GetDSCard("combat");
            var lsCombat = scn.GetLSCard("lsCombat");
            var chosen = own ? combat : lsCombat;
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(ability);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, luke);
            scn.SkipToDSTurn(Phase.CONTROL);
            assertFalse(scn.DSCardActionAvailable(ability, "Place a combat card"));
            stackCombatCard(scn, vader, combat);
            stackCombatCard(scn, luke, lsCombat);
            scn.SkipToPhase(Phase.DEPLOY);
            var top = scn.GetTopOfDSReserveDeck();
            scn.DSUseCardAction(ability, "Place a combat card");
            scn.PassAllResponses();
            assertTrue(scn.DSHasCardChoiceAvailable(combat));
            assertTrue(scn.DSHasCardChoiceAvailable(lsCombat));
            scn.DSChooseCard(chosen);
            scn.PassAllResponses();
            assertTrue(scn.GetDSLostPile().contains(top));
            assertTrue((own ? scn.GetDSLostPile() : scn.GetLSLostPile()).contains(chosen));
            assertEquals(own ? luke : vader, (own ? lsCombat : combat).getStackedOn());
        }
    }

    private void stackCombatCard(VirtualTableScenario scn, PhysicalCardImpl on, PhysicalCardImpl card) {
        scn.RemoveCardZone(card);
        scn.gameState().stackCard(card, on, true, false, false);
        card.setCombatCard(true);
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooperL", "1_28");
                    put("combat", "1_105");
                    put("senator", "12_28");
                }},
                new HashMap<>() {{
                    put("ability", "1106_27");
                    put("barrier", "1_249");
                    put("plain", "1_168");
                    put("maintenance", "13_87");
                    put("armed", "108_6");
                    put("trooperD", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private VirtualTableScenario YourBattle(String initiator) {
        var scn = GetScenarioWithOtherCards();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ability"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooperD"), scn.GetLSCard("trooperL"));
        scn.SkipToTurn(initiator, 1);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("plain"), scn.GetDSCard("maintenance"), scn.GetDSCard("armed"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.InitiateBattle(initiator, site);
        return scn;
    }

    private boolean RetrievalOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 10 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("ability"), "Retrieve topmost character"))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void AbilityAbilityAbilityRetrievalMayBeDeclined() {
        var scn = YourBattle(VirtualTableScenario.DS);
        assertTrue(RetrievalOffered(scn));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("plain"));
    }
}
