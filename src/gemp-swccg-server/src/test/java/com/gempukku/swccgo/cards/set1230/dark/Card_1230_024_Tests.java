package com.gempukku.swccgo.cards.set1230.dark;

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
import com.gempukku.swccgo.logic.modifiers.querying.Battle;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("herd", "1230_24");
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
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BanthaHerdMayStackCardsFromHandOnATatooineSite() {
        var scn = GetScenario();
        var herd = scn.GetDSCard("herd");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(site, herd);
        scn.MoveCardsToDSHand(scn.GetDSFiller(1));
        scn.SkipToDSTurn();
        assertTrue(scn.DSCardActionAvailable(herd, "Stack"));
    }

    @Test
    public void BanthaHerdDeploysOnlyOnTatooineSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("herd"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("herd"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetDSCard("herd")));
    }

    private VirtualTableScenario WithHerd(String... stacked) {
        var scn = GetScenario();
        scn.StartGame();
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("herd"));
        for (String card : stacked)
            scn.StackCardsFaceDownOn(scn.GetDSCard("herd"), scn.GetDSCard(card));
        return scn;
    }

    @Test
    public void BanthaHerdPlacesUpToThreeCardsFromHandFaceDownOncePerTurn() {
        var scn = WithHerd();
        scn.MoveCardsToDSHand(scn.GetDSCard("tusken"), scn.GetDSCard("bantha"), scn.GetDSCard("vader"), scn.GetDSCard("tusken2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("herd"), "Stack cards from hand face down");
        for (String card : new String[]{"tusken", "bantha", "vader"}) {
            scn.DSChooseCard(scn.GetDSCard(card));
            scn.PassAllResponses();
        }
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetDSCard("tusken"), scn.GetDSCard("bantha"), scn.GetDSCard("vader"));
        // Not a fourth
        assertInHand(scn.GetDSCard("tusken2"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("herd")));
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

    private VirtualTableScenario Battle(String initiator, boolean lone) {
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
    public void BanthaHerdDeploysTuskenRaidersAndBanthasFromHereForFreeAsReact() {
        var scn = Battle(VirtualTableScenario.LS, true);
        assertTrue(Offered(scn));
        scn.DSUseCardAction(scn.GetDSCard("herd"), "React");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("vader")));
        scn.DSChooseCards(scn.GetDSCard("tusken2"), scn.GetDSCard("bantha"));
        for (int i = 0; i < 8 && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            scn.PassAllResponses();
            if (scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()))
                scn.DSChooseCard(scn.GetDSStartingLocation());
        }
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tusken2"), scn.GetDSCard("bantha"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("tusken2")));
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetDSCard("vader"));
        assertEquals(0, scn.GetDSForcePileCount());
    }

    @Test
    public void BanthaHerdReactMayBeDeclined() {
        var scn = Battle(VirtualTableScenario.LS, true);
        assertTrue(Offered(scn));
        scn.PassAllResponses();
        assertInZone(Zone.STACKED_FACE_DOWN, scn.GetDSCard("tusken2"), scn.GetDSCard("bantha"));
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void BanthaHerdDoesNotReactWhenTuskenRaiderIsNotAlone() {
        assertFalse(Offered(Battle(VirtualTableScenario.LS, false)));
    }

    @Test
    public void BanthaHerdDoesNotReactToYourOwnBattle() {
        assertFalse(Offered(Battle(VirtualTableScenario.DS, true)));
    }
}
