package com.gempukku.swccgo.cards.set1109.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wonder", "1109_11");
                    put("han", "1_11");
                    put("backdoor", "8_69");
                    put("bunker", "8_70");
                    put("leia", "1_17");
                    put("obi", "1_21");
                    put("gunner", "108_2");
                    put("bothan", "7_5");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("rifle", "1_317");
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
    public void IWonderWhoTheyFoundStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wonder").getBlueprint();
        assertEquals("I Wonder Who They Found", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void IWonderWhoTheyFoundDeploysOnHanOrBackDoorForTwoForceAndDrawsTopCardOfUsedPile() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("wonder");
        var han = scn.GetLSCard("han");
        var backdoor = scn.GetLSCard("backdoor");
        scn.StartGame();
        scn.MoveLocationToTable(backdoor);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han, scn.GetLSCard("leia"));
        scn.MoveCardsToLSHand(effect);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        int force = scn.GetLSForcePileCount();
        int hand = scn.GetLSHandCount();
        scn.LSDeployCard(effect);
        assertTrue(scn.LSHasCardChoiceAvailable(han));
        assertTrue(scn.LSHasCardChoiceAvailable(backdoor));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("leia")));
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(han, effect));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        // the Effect left the hand and one of the two used Force came into it
        assertEquals(hand, scn.GetLSHandCount());
        assertEquals(1, scn.GetLSUsedPileCount());
    }

    @Test
    public void IWonderWhoTheyFoundProtectsNonJediRebelsWithoutAPermanentWeapon() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var obi = scn.GetLSCard("obi");
        var gunner = scn.GetLSCard("gunner");
        var bothan = scn.GetLSCard("bothan");
        var backdoor = scn.GetLSCard("backdoor");
        var querying = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.MoveLocationToTable(backdoor);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, obi, gunner, bothan);
        int bothanDefense = scn.GetDefense(bothan);
        scn.AttachCardsTo(backdoor, scn.GetLSCard("wonder"));
        scn.SkipToLSTurn();
        assertEquals(4 + 2, scn.GetDefense(luke));
        assertEquals(6, scn.GetDefense(obi));
        assertEquals(4, scn.GetDefense(gunner));
        assertEquals(bothanDefense, scn.GetDefense(bothan));
        var rebel = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), rebel);
        assertEquals(3, scn.GetDefense(rebel));
        assertEquals(3, querying.getImmunityToAttritionLessThan(scn.gameState(), rebel), scn.epsilon);
        assertEquals(0, querying.getImmunityToAttritionLessThan(scn.gameState(), bothan), scn.epsilon);
    }

    /** Vader fires a blaster at Han at one site; the Effect is on Back Door. */
    private void vaderFiresAtHan(VirtualTableScenario scn, boolean related) {
        var bunker = scn.GetLSCard("bunker");
        var site = related ? bunker : scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("backdoor"));
        scn.MoveLocationToTable(bunker);
        scn.AttachCardsTo(scn.GetLSCard("backdoor"), scn.GetLSCard("wonder"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("rifle"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(2);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(scn.GetDSCard("rifle"));
        scn.DSChooseCard(scn.GetLSCard("han"));
    }

    @Test
    public void IWonderWhoTheyFoundMayBePlacedOutOfPlayToCancelWeaponTargeting() {
        var scn = GetScenario();
        var effect = scn.GetLSCard("wonder");
        vaderFiresAtHan(scn, true);
        assertTrue(offered(scn, scn.LS, effect, "out of play"));
        scn.LSUseCardAction(effect, "out of play");
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, effect);
        assertFalse(scn.GetLSCard("han").isHit());
    }

    @Test
    public void IWonderWhoTheyFoundMayBeKeptAndTheWeaponHits() {
        var scn = GetScenario();
        vaderFiresAtHan(scn, true);
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("han").isHit());
        assertInZone(Zone.ATTACHED, scn.GetLSCard("wonder"));
    }

    @Test
    public void IWonderWhoTheyFoundDoesNotCancelWeaponTargetingAtAnUnrelatedSite() {
        var scn = GetScenario();
        vaderFiresAtHan(scn, false);
        assertFalse(offered(scn, scn.LS, scn.GetLSCard("wonder"), ""));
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
}
