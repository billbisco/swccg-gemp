package com.gempukku.swccgo.cards.set1108.dark;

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

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("herd", "1108_27");
                    put("tusken", "1_196");
                    put("tusken2", "1_196");
                    put("bantha", "1_307");
                    put("trooper", "1_194");
                    put("camp", "1_292");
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
    public void BanthaHerdStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("herd").getBlueprint();
        assertEquals("Bantha Herd", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BanthaHerdDeploysOnATatooineSiteOnly() {
        var scn = GetScenario();
        var herd = scn.GetDSCard("herd");
        scn.StartGame();
        scn.MoveCardsToDSHand(herd);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(herd);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), herd));
    }

    @Test
    public void BanthaHerdStacksUpToThreeCardsFaceDownOncePerTurn() {
        var scn = GetScenario();
        var herd = scn.GetDSCard("herd");
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), herd);
        scn.MoveCardsToDSHand(scn.GetDSCard("tusken"), scn.GetDSCard("bantha"), scn.GetDSCard("trooper"), scn.GetDSCard("tusken2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(herd, "Stack");
        for (String card : List.of("tusken", "bantha", "trooper")) {
            scn.DSChooseCard(scn.GetDSCard(card));
            scn.PassAllResponses();
        }
        scn.PassAllResponses();
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetDSCard("tusken"), scn.GetDSCard("bantha"), scn.GetDSCard("trooper"));
        assertTrue(scn.IsStackedOn(herd, scn.GetDSCard("tusken")));
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(herd, "Stack"));
        // the cards here may only be deployed as a 'react'
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("tusken")));
    }

    /** Light Side initiates a battle; Bantha Herd at the Dark Side's Tatooine site has a Tusken Raider, a Bantha and a stormtrooper stacked. */
    private VirtualTableScenario Battle(boolean atHerd, boolean lone) {
        var scn = GetScenario();
        var herd = scn.GetDSCard("herd");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("camp"));
        var site = atHerd ? scn.GetDSStartingLocation() : scn.GetDSCard("camp");
        scn.AttachCardsTo(scn.GetDSStartingLocation(), herd);
        scn.StackCardsFaceDownOn(herd, scn.GetDSCard("tusken2"), scn.GetDSCard("bantha"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("tusken"), scn.GetLSCard("luke"));
        if (!lone) {
            scn.MoveCardsToLocation(site, scn.GetDSFiller(1));
        }
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        return scn;
    }

    private void CheckReact() {
        var scn = Battle(true, true);
        var site = scn.GetDSStartingLocation();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("herd"), "React");
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCards(scn.GetDSCard("tusken2"), scn.GetDSCard("bantha"));
        scn.PassAllResponses();
        assertAtLocation(site, scn.GetDSCard("tusken2"), scn.GetDSCard("bantha"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("tusken2"), scn.GetDSCard("bantha")));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void BanthaHerdDeploysTuskenRaidersAndBanthasFreeAsAReactToBattleAgainstYourLoneTuskenRaider() {
        CheckReact();
    }

    @Test
    public void BanthaHerdDoesNotReactToBattleAtAnotherSite() {
        var scn = Battle(false, true);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("herd"), "React"));
    }

    @Test
    public void BanthaHerdDoesNotReactWhenTheTuskenRaiderIsNotAlone() {
        var scn = Battle(true, false);
        int windows = 0;
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")) {
            if (scn.GetDecidingPlayer().equals(scn.DS)) {
                windows++;
                assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("herd"), "React"));
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(windows > 0);
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("herd", "1108_27");
                    put("tusken", "1_196");
                    put("tusken2", "1_196");
                    put("bantha", "1_307");
                    put("vader", "1_168");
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

    private VirtualTableScenario WithHerd(String... stacked) {
        var scn = GetScenarioWithOtherCards();
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("herd"));
        for (String card : stacked)
            scn.StackCardsFaceDownOn(scn.GetDSCard("herd"), scn.GetDSCard(card));
        return scn;
    }

    @Test
    public void BanthaHerdDoesNotLetCardsHereDeployInDeployPhase() {
        var scn = WithHerd("tusken", "bantha");
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("tusken")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("bantha")));
    }

    private VirtualTableScenario BattleInOtherSetup(String initiator, boolean lone) {
        var scn = WithHerd("tusken2", "bantha", "vader");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("tusken"), scn.GetLSCard("trooper"));
        if (!lone)
            scn.MoveCardsToLocation(site, scn.GetDSFiller(1));
        scn.SkipToTurn(initiator, 1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainDSForcePileTo(initiator.equals(scn.DS) ? 1 : 0);
        scn.InitiateBattle(initiator, site);
        return scn;
    }

    private boolean Offered(VirtualTableScenario scn) {
        for (int i = 0; i < 6 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("herd"), "React"))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void BanthaHerdReactMayBeDeclined() {
        var scn = BattleInOtherSetup(VirtualTableScenario.LS, true);
        assertTrue(Offered(scn));
        scn.PassAllResponses();
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetDSCard("tusken2"), scn.GetDSCard("bantha"));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void BanthaHerdDoesNotReactToYourOwnBattle() {
        assertFalse(Offered(BattleInOtherSetup(VirtualTableScenario.DS, true)));
    }
}
