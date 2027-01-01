package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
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

public class Card_1106_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("disorder", "1106_6");
                    put("barrier", "1_105");
                    put("palpatine", "12_28");
                    put("luke", "1_19");
                    put("mara", "200_10");
                    put("fett", "13_9");
                    put("trooper", "1_28");
                    put("combat", "1_4");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("dsCombat", "1_194");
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
    public void CivilDisorderStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("disorder").getBlueprint();

        assertEquals("Civil Disorder", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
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
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CivilDisorderPreventsPlayingRebelBarrier() {
        var scn = GetScenario();
        var disorder = scn.GetLSCard("disorder");
        var barrier = scn.GetLSCard("barrier");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(disorder);
        scn.MoveCardsToLSHand(barrier);
        scn.MoveCardsToDSHand(vader);
        scn.EnsureDSForcePile(6);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(vader));
        scn.DSPlayCard(vader);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertFalse(scn.LSPlayUsedInterruptAvailable(barrier));
    }

    @Test
    public void CivilDisorderMakesSenatorsDeployPlusTwo() {
        var scn = GetScenario();
        var disorder = scn.GetLSCard("disorder");
        var palpatine = scn.GetLSCard("palpatine");

        scn.StartGame();
        float printed = palpatine.getBlueprint().getDeployCost();
        scn.MoveCardsToLSSideOfTable(disorder);
        assertEquals(printed + 2, scn.GetDeployCost(palpatine), scn.epsilon);
    }

    @Test
    public void CivilDisorderRetrievesTopmostCharacterWhenYouInitiateBattle() {
        var scn = GetScenario();
        var disorder = scn.GetLSCard("disorder");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(disorder);
        scn.MoveCardsToTopOfLSLostPile(luke);
        scn.MoveCardsToLocation(site, scn.GetLSFiller(1), vader);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        while (scn.LSGetDecision() == null)
            scn.DSPass();
        scn.LSUseCardAction(disorder, "Retrieve topmost character");
        scn.PassAllResponses();
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, luke);
    }

    private float deployCostTo(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl target) {
        return scn.game().getModifiersQuerying().getDeployCost(
                scn.gameState(), card, card, target, false, null, false, 0, null, false);
    }

    @Test
    public void CivilDisorderRetrievesTopmostCharacterWithoutPermanentWeaponOrMaintenance() {
        for (boolean take : List.of(true, false)) {
            var scn = GetScenario();
            var disorder = scn.GetLSCard("disorder");
            var trooper = scn.GetLSCard("trooper");
            var barrier = scn.GetLSCard("barrier");
            var mara = scn.GetLSCard("mara");
            var fett = scn.GetLSCard("fett");
            var deeper = scn.GetLSFiller(1);
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(disorder);
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            for (var card : List.of(deeper, trooper, fett, mara, barrier))
                scn.MoveCardsToTopOfLSLostPile(card);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSUseCardAction(site, "Initiate battle");
            scn.PassForceUseResponses();
            while (scn.LSGetDecision() == null)
                scn.DSPass();
            assertTrue(scn.LSCardActionAvailable(disorder, "Retrieve topmost character"));
            if (take)
                scn.LSUseCardAction(disorder, "Retrieve topmost character");
            scn.PassAllResponses();
            if (take && scn.LSHasCardChoiceAvailable(trooper))
                scn.LSChooseCard(trooper);
            scn.PassAllResponses();
            assertEquals(!take, scn.GetLSLostPile().contains(trooper));
            for (var card : List.of(deeper, fett, mara, barrier))
                assertTrue(scn.GetLSLostPile().contains(card));
        }
    }

    @Test
    public void CivilDisorderDoesNotRetrieveWhenOpponentInitiatesTheBattle() {
        var scn = GetScenario();
        var disorder = scn.GetLSCard("disorder");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(disorder);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToTopOfLSLostPile(trooper);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 6; i++) {
            assertFalse(scn.LSGetDecision() != null && scn.LSCardActionAvailable(disorder, "Retrieve"));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.GetLSLostPile().contains(trooper));
    }

    @Test
    public void CivilDisorderTradesTopReserveCardForAnyCombatCard() {
        for (boolean own : List.of(true, false)) {
            var scn = GetScenario();
            var disorder = scn.GetLSCard("disorder");
            var luke = scn.GetLSCard("luke");
            var vader = scn.GetDSCard("vader");
            var combat = scn.GetLSCard("combat");
            var dsCombat = scn.GetDSCard("dsCombat");
            var chosen = own ? combat : dsCombat;
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(disorder);
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke, vader);
            scn.SkipToLSTurn(Phase.CONTROL);
            assertFalse(scn.LSCardActionAvailable(disorder, "Place a combat card"));
            stackCombatCard(scn, luke, combat);
            stackCombatCard(scn, vader, dsCombat);
            scn.SkipToPhase(Phase.DEPLOY);
            var top = scn.GetTopOfLSReserveDeck();
            scn.LSUseCardAction(disorder, "Place a combat card");
            scn.PassAllResponses();
            assertTrue(scn.LSHasCardChoiceAvailable(combat));
            assertTrue(scn.LSHasCardChoiceAvailable(dsCombat));
            scn.LSChooseCard(chosen);
            scn.PassAllResponses();
            assertTrue(scn.GetLSLostPile().contains(top));
            assertTrue((own ? scn.GetLSLostPile() : scn.GetDSLostPile()).contains(chosen));
            assertEquals(own ? vader : luke, (own ? dsCombat : combat).getStackedOn());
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
                    put("disorder", "1106_6");
                    put("barrier", "1_105");
                    put("palpatine", "12_28");
                    put("luke", "1_19");
                    put("maintenance", "13_9");
                    put("armed", "108_2");
                    put("trooperL", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("trooperD", "1_194");
                    put("combat", "1_207");
                    put("senator", "12_116");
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
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("disorder"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("trooperL"), scn.GetDSCard("trooperD"));
        scn.SkipToTurn(initiator, 1);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"), scn.GetLSCard("maintenance"), scn.GetLSCard("armed"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.InitiateBattle(initiator, site);
        return scn;
    }

    private boolean RetrievalOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 10 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(scn.GetLSCard("disorder"), "Retrieve topmost character"))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void CivilDisorderRetrievalMayBeDeclined() {
        var scn = YourBattle(VirtualTableScenario.LS);
        assertTrue(RetrievalOffered(scn));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
    }

    @Test
    public void CivilDisorderMakesOpponentsSenatorsDeployPlusTwoToo() {
        var scn = GetScenarioWithOtherCards();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("disorder"));
        assertEquals(scn.GetDSCard("senator").getBlueprint().getDeployCost() + 2, scn.GetDeployCost(scn.GetDSCard("senator")), scn.epsilon);
        assertEquals(scn.GetDSCard("trooperD").getBlueprint().getDeployCost(), scn.GetDeployCost(scn.GetDSCard("trooperD")), scn.epsilon);
    }
}
