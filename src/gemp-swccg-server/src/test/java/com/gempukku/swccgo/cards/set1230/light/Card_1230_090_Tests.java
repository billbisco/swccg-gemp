package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_090_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("optimism", "1230_90");
                    put("dune", "1_130");
                    put("han", "1_11");
                    put("artoo", "2_14");
                    put("speeder", "1_149");
                    put("crawler", "1_150");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("saber", "1_324");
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
    public void LetsKeepALittleOptimismHereStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("optimism").getBlueprint();
        assertEquals("Let's Keep A Little Optimism Here", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void LetsKeepALittleOptimismHereDeploysOnYourNonDroidPresentAtABattlegroundSite() {
        var scn = GetScenario();
        var optimism = scn.GetLSCard("optimism");
        var han = scn.GetLSCard("han");
        var rebel = scn.GetLSCard("rebel");
        var crawler = scn.GetLSCard("crawler");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han, scn.GetLSCard("artoo"), crawler);
        scn.BoardAsPassenger(crawler, rebel);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(optimism);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(optimism);
        assertTrue(scn.LSHasCardChoiceAvailable(han));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("artoo")));
        assertFalse(scn.LSHasCardChoiceAvailable(rebel));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("vader")));
        scn.LSChooseCard(han);
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(han, optimism));
    }

    /** Deployed on Han at Marketplace, targeting Vader (with his lightsaber) at Chasm Walkway. */
    private void deployed(VirtualTableScenario scn, boolean hanInLandspeeder) {
        var optimism = scn.GetLSCard("optimism");
        var han = scn.GetLSCard("han");
        var speeder = scn.GetLSCard("speeder");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dune"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), speeder);
        if (hanInLandspeeder) {
            scn.BoardAsPilot(speeder, han);
        } else {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han);
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(optimism);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(optimism);
        scn.LSChooseCard(han);
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
    }

    @Test
    public void LetsKeepALittleOptimismHereTheCharacterMayNotMove() {
        var scn = GetScenario();
        deployed(scn, false);
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureLSForcePile(2);
        assertFalse(scn.LSMoveAvailable(scn.GetLSCard("han")));
    }

    @Test
    public void LetsKeepALittleOptimismHereTheCharacterMayNotBeCarriedAway() {
        var scn = GetScenario();
        deployed(scn, true);
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("speeder"), "Move"));
    }

    private int forceDrainedByVader(VirtualTableScenario scn, boolean withEffect) {
        var walkway = scn.GetLSStartingLocation();
        if (withEffect) {
            deployed(scn, false);
        } else {
            scn.StartGame();
            scn.MoveCardsToLocation(walkway, scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        }
        scn.SkipToDSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(walkway);
        assertTrue(offered(scn, scn.DS, scn.GetDSCard("saber"), "Add 1 to Force drain"));
        scn.DSUseCardAction(scn.GetDSCard("saber"), "Add 1 to Force drain");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        return scn.GetLSLostPileCount() - lost;
    }

    @Test
    public void LetsKeepALittleOptimismHereYouLoseNoMoreThanOneForceToForceDrainsAtTargetsLocation() {
        var scn = GetScenario();
        assertEquals(1, forceDrainedByVader(scn, true));
    }

    @Test
    public void LetsKeepALittleOptimismHereTheFullForceDrainAppliesWithoutIt() {
        var scn = GetScenario();
        assertEquals(2, forceDrainedByVader(scn, false));
    }

    @Test
    public void LetsKeepALittleOptimismHereIsCanceledWhenReachedByTarget() {
        var scn = GetScenario();
        deployed(scn, false);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("optimism")));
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

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("optimism", "1230_90");
                    put("luke", "1_19");
                    put("droid", "1_5");
                    put("cantina", "1_128");
                    put("swamp", "4_87");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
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
    public void LetsKeepALittleOptimismHereNeedsADarkJediAtASite() {
        var scn = GetScenarioWithOtherCards();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("optimism"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("optimism")));
    }
}
