package com.gempukku.swccgo.cards.set1220.dark;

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

public class Card_1220_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("portal", "6_66");
                }},
                new HashMap<>() {{
                    put("bounty", "1220_50");
                    put("slave", "5_177");
                    put("boba", "5_91");
                    put("ref3boba", "13_59");
                    put("vader", "1_168");
                    put("rifle", "1_312");
                    put("trooper", "1_194");
                    put("dock", "1_291");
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
    public void VadersBountyStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bounty").getBlueprint();

        assertEquals("Vader's Bounty", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.BOUNTY)));
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void VadersBountyDeploysOnTable() {
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");

        scn.StartGame();
        scn.MoveCardsToDSHand(bounty);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(bounty));
        scn.DSPlayCard(bounty);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, bounty);
    }

    @Test
    public void VadersBountySlaveIIsDestinyPlusTwoForBattleDestiny() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bounty"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetDSCard("trooper"), scn.GetLSCard("obi"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSInitiateBattle(site);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("slave"));
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSTotalDestiny());
        assertEquals(1, scn.GetDestiny(scn.GetDSCard("slave")));
    }

    private void weaponsSegment(VirtualTableScenario scn, String bobaKey, boolean withVader) {
        var site = scn.GetDSStartingLocation();
        var boba = scn.GetDSCard(bobaKey);
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bounty"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(site, boba, scn.GetLSCard("obi"));
        if (withVader) {
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        }
        scn.AttachCardsTo(boba, scn.GetDSCard("rifle"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
    }

    private void bobaFiresAtObiWan(VirtualTableScenario scn, int destiny) {
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("obi"));
        scn.PassAllResponses();
    }

    @Test
    public void VadersBountyMayBePlacedInLostPileToAddThreeToBobaFettsTotalWeaponDestiny() {
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");
        weaponsSegment(scn, "boba", true);
        assertFalse(scn.DSCardActionAvailable(bounty));
        // 3 + 1 (blaster rifle) + 3 against Obi-Wan's defense value of 6
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("obi"));
        useBountyWhenOffered(scn, bounty);
        assertTrue(scn.GetLSCard("obi").isHit());
    }

    @Test
    public void VadersBountyWithoutItTheSameDestinyMisses() {
        var scn = GetScenario();
        weaponsSegment(scn, "boba", true);
        bobaFiresAtObiWan(scn, 3);
        assertFalse(scn.GetLSCard("obi").isHit());
    }

    @Test
    public void VadersBountySlaveIIsDestinyPlusTwoForWeaponDestiny() {
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");
        weaponsSegment(scn, "boba", true);
        // Slave I: (1 + 2) + 1 + 3 = 7
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("slave"));
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("obi"));
        useBountyWhenOffered(scn, bounty);
        assertTrue(scn.GetLSCard("obi").isHit());
    }

    @Test
    public void VadersBountyNeedsBobaFettWithVader() {
        var scn = GetScenario();
        weaponsSegment(scn, "boba", false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("bounty")));
    }

    @Test
    public void VadersBountyDoesNotHelpReflectionsThreeBobaFett() {
        var scn = GetScenario();
        weaponsSegment(scn, "ref3boba", true);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("bounty")));
    }

    /** Fallen Portal makes characters who initiated a battle at a docking bay lost. */
    private boolean portalMayTarget(VirtualTableScenario scn, boolean withBounty, String targetKey) {
        var dock = scn.GetDSCard("dock");
        var portal = scn.GetLSCard("portal");
        scn.StartGame();
        if (withBounty) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bounty"));
        }
        scn.MoveLocationToTable(dock);
        scn.MoveCardsToLocation(dock, scn.GetDSCard("boba"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"), scn.GetLSCard("obi"));
        scn.MoveCardsToLSHand(portal);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(1);
        scn.DSUseCardAction(dock, "Initiate battle");
        assertTrue(offered(scn, scn.LS, portal, ""));
        scn.LSPlayCard(portal);
        return scn.LSHasCardChoiceAvailable(scn.GetDSCard(targetKey));
    }

    @Test
    public void VadersBountyBobaFettMayNotBeLostBeforeTheDamageSegment() {
        var scn = GetScenario();
        assertFalse(portalMayTarget(scn, true, "boba"));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
    }

    @Test
    public void VadersBountyBobaFettMayBeLostWithoutIt() {
        var scn = GetScenario();
        assertTrue(portalMayTarget(scn, false, "boba"));
    }

    /** Passes optional responses until this response is offered to this player; false if there are none left. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 80; i++) {
            var decision = scn.GetCurrentDecision();
            if (decision == null || !decision.getText().contains("ptional response")) {
                return false;
            }
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, text)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    /** Boba Fett fires; at the end of his weapon destiny draw Dark Side places the Effect in Lost Pile. */
    private void useBountyWhenOffered(VirtualTableScenario scn, PhysicalCardImpl bounty) {
        for (int i = 0; i < 20 && !(scn.DSDecisionAvailable("esponses") && scn.DSCardActionAvailable(bounty, "Lost Pile")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(bounty, "Lost Pile");
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(bounty));
    }
}
