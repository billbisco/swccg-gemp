package com.gempukku.swccgo.cards.set2210.light;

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
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1210_160 (Anything Goes only). */
public class Card_2210_160_Tests {

    @Test
    public void RebelReinforcementsStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("reinforcements").getBlueprint();

        assertEquals("Rebel Reinforcements", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("reinforcements", "2210_160");
                    put("reinforcements2", "2210_160");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("xwing", "1_146");
                    put("blaster", "1_152");
                    put("alien", "1_7");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("dsTrooper", "1_194");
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

    private VirtualTableScenario startWithTwoRebelsAndAnXwingInLostPile() {
        var scn = GetScenario();

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("dsTrooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("reinforcements"), scn.GetLSCard("reinforcements2"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("trooper"), scn.GetLSCard("trooper2"), scn.GetLSCard("xwing"), scn.GetLSCard("blaster"), scn.GetLSCard("alien"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void RebelReinforcementsRetrievesUpToDestinyRebelsOrRebelStarshipsAndMayTakeOneIntoHandOncePerGame() {
        var scn = startWithTwoRebelsAndAnXwingInLostPile();
        var reinforcements = scn.GetLSCard("reinforcements");
        var reinforcements2 = scn.GetLSCard("reinforcements2");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var xwing = scn.GetLSCard("xwing");

        assertTrue(scn.LSCardPlayAvailable(reinforcements2, "Draw destiny"));
        scn.PrepareLSDestiny(2);
        scn.LSPlayCard(reinforcements, "Draw destiny");
        scn.PassAllResponses();
        scn.LSExpectDecision("Viewing Lost Pile");
        scn.LSPass();
        scn.LSExpectDecision("Choose value for X");
        scn.LSDecided(2);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card to retrieve");
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose card to retrieve");
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose a retrieved card to take into hand");
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(xwing);
        scn.PassAllResponses();

        assertInHand(xwing);
        assertEquals(1, java.util.stream.Stream.of(trooper, trooper2).filter(card -> scn.GetLSUsedPile().contains(card)).count());
        assertInZone(Zone.LOST_PILE, reinforcements);

        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(reinforcements2));
    }

    @Test
    public void RebelReinforcementsMayNotBePlayedUnlessOpponentHasMoreCardsWithAbilityOnTable() {
        var scn = GetScenario();
        var reinforcements = scn.GetLSCard("reinforcements");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLSHand(reinforcements);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("trooper2"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(reinforcements));

        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dsTrooper"));
        scn.LSPass();
        scn.DSPass();
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(reinforcements));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("version", "2210_160");
                    put("current", "1210_160");
                }},
                new HashMap<>() {{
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
    public void RebelReinforcementsVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetLSCard("version").getBlueprint();
        var current = scn.GetLSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Once per game, if opponent has more cards with ability on table than you, draw destiny and retrieve up to that number of Rebel characters and/or Rebel starships (may take one retrieved card into hand).",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1210_160", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }
}
