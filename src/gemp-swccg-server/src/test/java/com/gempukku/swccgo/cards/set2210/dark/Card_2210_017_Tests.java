package com.gempukku.swccgo.cards.set2210.dark;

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
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1210_17 (Anything Goes only). */
public class Card_2210_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("top", "1_17");
                }},
                new HashMap<>() {{
                    put("prophetess", "2210_17");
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
    public void ProphetessStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("prophetess").getBlueprint();

        assertEquals("Prophetess", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ProphetessDeploysMinusOneAtASite() {
        var scn = GetScenario();
        var prophetess = scn.GetDSCard("prophetess");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(prophetess);
        float costToSite = scn.game().getModifiersQuerying().getDeployCost(
                scn.gameState(), prophetess, prophetess, site, false, null, false, 0, null, false);
        assertEquals(2, costToSite, scn.epsilon);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        assertTrue(scn.DSDeployAvailable(prophetess));
        scn.DSDeployCard(prophetess);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertEquals(site, prophetess.getAtLocation());
    }

    @Test
    public void ProphetessIsForfeitPlusThreeAtASite() {
        var scn = GetScenario();
        var prophetess = scn.GetDSCard("prophetess");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, prophetess);
        assertEquals(5, scn.GetForfeit(prophetess));
    }

    @Test
    public void ProphetessPeeksAtTopCardOfOpponentsReserveDeckAndMayShuffle() {
        var scn = GetScenario();
        var prophetess = scn.GetDSCard("prophetess");
        var top = scn.GetLSCard("top");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, prophetess);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(top);
        assertTrue(scn.DSCardActionAvailable(prophetess, "Peek at top card of a pile"));
        scn.DSUseCardAction(prophetess, "Peek at top card of a pile");
        scn.PassAllResponses();
        scn.DSChooseCard(top);
        scn.PassAllResponses();
        assertTrue(scn.DSDecisionAvailable("shuffle") || scn.DSDecisionAvailable("Shuffle"));
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertTrue(top.getZone() == Zone.RESERVE_DECK || top.getZone() == Zone.TOP_OF_RESERVE_DECK);
    }

    @Test
    public void ProphetessIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        var prophetess = scn.GetDSCard("prophetess");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, prophetess);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), prophetess), scn.epsilon);
    }

    @Test
    public void ProphetessMayPeekAtTopCardOfOpponentsUsedPileAndDeclineToShuffleItOncePerTurn() {
        var scn = GetScenario();
        var prophetess = scn.GetDSCard("prophetess");
        var top = scn.GetLSCard("top");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), prophetess);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), top);
        scn.DSUseCardAction(prophetess, "Peek at top card of a pile");
        scn.PassAllResponses();
        scn.DSChooseCard(top);
        scn.DSExpectDecision("Used Pile");
        scn.DSPass();
        scn.PassAllResponses();
        scn.DSExpectDecision("shuffle");
        scn.DSChooseNo();
        scn.PassAllResponses();

        assertEquals(top, scn.GetTopOfLSUsedPile());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(prophetess, "Peek at top card of a pile"));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2210_17");
                    put("current", "1210_17");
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
    public void ProphetessVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetDSCard("version").getBlueprint();
        var current = scn.GetDSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Deploys -1 and forfeit +3 at a site. Once per turn, may peek at top card of opponent's Reserve Deck or Used Pile; may then shuffle that Reserve Deck or Used Pile. Immune to attrition < 3.",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1210_17", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }

    @Test
    public void ProphetessVersionIsTheSameUniqueCardAsTheCurrentPrinting() {
        for (boolean currentOnTable : java.util.List.of(true, false)) {
            for (boolean otherOut : java.util.List.of(false, true)) {
                var scn = GetVersionScenario();
                var onTable = scn.GetDSCard(currentOnTable ? "current" : "version");
                var inHand = scn.GetDSCard(currentOnTable ? "version" : "current");
                scn.StartGame();

                if (otherOut)
                    scn.MoveCardsToLocation(scn.GetDSStartingLocation(), onTable);
                scn.MoveCardsToDSHand(inHand);
                scn.SkipToDSTurn(Phase.DEPLOY);
                scn.EnsureDSForcePile(8);
                assertEquals(!otherOut, scn.DSCardPlayAvailable(inHand));
            }
        }
    }
}
