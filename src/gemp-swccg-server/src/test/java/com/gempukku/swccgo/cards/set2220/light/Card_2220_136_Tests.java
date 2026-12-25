package com.gempukku.swccgo.cards.set2220.light;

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
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Wars Not Make One Great: original (pre-errata) version of 1220_136. */
public class Card_2220_136_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wars", "2220_136");
                    put("obi", "1_21"); put("xwing", "1_146");
                    put("inner", "13_24");
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); put("destroyer", "1_302"); put("system", "1_289");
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
    public void WarsNotMakeOneGreatStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wars").getBlueprint();

        assertEquals("Wars Not Make One Great", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void WarsNotMakeOneGreatDeploysOnTable() {
        var scn = GetScenario();
        var wars = scn.GetLSCard("wars");

        scn.StartGame();
        scn.MoveCardsToLSHand(wars);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(wars));
        scn.LSDeployCard(wars);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, wars);
    }

    @Test
    public void WarsNotMakeOneGreatCapsBattleDestinyDrawsAtTwoWhereYourJediIsPresent() {
        var scn = GetScenario();
        var wars = scn.GetLSCard("wars");
        var obi = scn.GetLSCard("obi");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(wars);
        scn.MoveCardsToLocation(site, obi, vader);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassBattleStartResponses();
        assertEquals(2, scn.GetLSBattleDestinyLimit());
        assertEquals(2, scn.GetDSBattleDestinyLimit());
    }

    @Test
    public void WarsNotMakeOneGreatTakesInnerStrengthFromReserveDeck() {
        var scn = GetScenario();
        var wars = scn.GetLSCard("wars");
        var inner = scn.GetLSCard("inner");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(wars);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(inner);
        assertTrue(scn.LSCardActionAvailable(wars, "Take Inner Strength into hand from Reserve Deck"));
        scn.LSUseCardAction(wars, "Take Inner Strength into hand from Reserve Deck");
        int safety = 0;
        while (safety++ < 16 && !scn.LSHasCardChoiceAvailable(inner)) {
            if (scn.DSGetDecision() != null) {
                scn.DSPass();
            }
            else if (scn.LSGetDecision() != null) {
                scn.LSPass();
            }
            else {
                break;
            }
        }
        scn.LSChooseCard(inner);
        scn.PassAllResponses();
        assertEquals(Zone.HAND, inner.getZone());
    }

    @Test
    public void WarsNotMakeOneGreatTakeIsOnlyDuringYourTurnAndOncePerTurn() {
        var scn = GetScenario();
        var wars = scn.GetLSCard("wars");
        var inner = scn.GetLSCard("inner");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(wars);
        scn.MoveCardsToTopOfLSReserveDeck(inner);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(wars, "Take Inner Strength into hand from Reserve Deck"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(wars, "Take Inner Strength into hand from Reserve Deck"));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("inner1", "13_24");
                    put("inner2", "13_24");
                    put("version", "2220_136");
                    put("current", "1220_136");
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
    public void WarsNotMakeOneGreatVersionHasTheOldTextAndVersionInfo() {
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
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Deploy on table. During battles where your Jedi is present, players may not draw more than two battle destiny. During your turn, may take Inner Strength into hand from Reserve Deck; reshuffle. (Immune to Alter.)",
                card.getGameText());
        var version = card.getLegacyVersion();
        assertEquals("1220_136", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2013, 7, 24), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }

    @Test
    public void WarsNotMakeOneGreatVersionIsTheSameUniqueCardAsTheCurrentPrinting() {
        for (boolean currentOnTable : java.util.List.of(true, false)) {
            for (boolean otherOut : java.util.List.of(false, true)) {
                var scn = GetVersionScenario();
                var onTable = scn.GetLSCard(currentOnTable ? "current" : "version");
                var inHand = scn.GetLSCard(currentOnTable ? "version" : "current");
                scn.StartGame();

                if (otherOut)
                    scn.MoveCardsToLSSideOfTable(onTable);
                scn.MoveCardsToLSHand(inHand);
                scn.SkipToLSTurn(Phase.DEPLOY);
                scn.EnsureLSForcePile(5);
                assertEquals(!otherOut, scn.LSCardPlayAvailable(inHand));
            }
        }
    }

    private static final String TAKE = "Take Inner Strength into hand from Reserve Deck";

    private void take(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl wars, com.gempukku.swccgo.game.PhysicalCardImpl inner) {
        scn.LSUseCardAction(wars, TAKE);
        int safety = 0;
        while (safety++ < 16 && !scn.LSHasCardChoiceAvailable(inner)) {
            if (scn.DSGetDecision() != null)
                scn.DSPass();
            else if (scn.LSGetDecision() != null)
                scn.LSPass();
            else
                break;
        }
        int before = scn.GetLSHandCount();
        scn.LSChooseCard(inner);
        scn.PassAllResponses();
        assertEquals(before + 1, scn.GetLSHandCount());
    }

    @Test
    public void WarsNotMakeOneGreatMayTakeInnerStrengthMoreThanOnceDuringYourTurnButNotOnOpponentsTurn() {
        var scn = GetVersionScenario();
        var wars = scn.GetLSCard("version");
        var inner1 = scn.GetLSCard("inner1");
        var inner2 = scn.GetLSCard("inner2");

        //test1: a second take in the same turn (the current card: once during your turn)
        //test2: not during opponent's turn
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(wars);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(inner1, inner2);
        assertTrue(scn.LSCardActionAvailable(wars, TAKE));
        take(scn, wars, inner1);
        if (scn.AwaitingDSControlPhaseActions())
            scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(wars, TAKE));
        take(scn, wars, inner2); //test1
        scn.MoveCardsToTopOfLSReserveDeck(inner1);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(wars, TAKE)); //test2
    }

    @Test
    public void WarsNotMakeOneGreatDoesNotLimitBattleDestinyWhereYourJediIsOnlyAboardAStarship() {
        var scn = GetScenario();
        var system = scn.GetDSCard("system");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("wars"));
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, xwing, scn.GetDSCard("destroyer"));
        scn.BoardAsPilot(xwing, scn.GetLSCard("obi"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassBattleStartResponses();
        assertTrue(scn.GetLSBattleDestinyLimit() > 2);
        assertTrue(scn.GetDSBattleDestinyLimit() > 2);
    }
}
