package com.gempukku.swccgo.cards.set1220.light;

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
import com.gempukku.swccgo.filters.Filters;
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

public class Card_1220_129_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nick", "1220_129");
                    put("dack", "3_4");
                    put("speeder", "3_69");
                    put("delta", "3_40");
                    put("wes", "3_25");
                    put("tactics", "7_86");
                    put("lucky", "3_45");
                    put("pass", "3_47");
                    put("rapid", "7_100");
                    put("harpoon", "3_79");
                    put("second", "3_69");
                    put("other", "3_69");
                    put("han", "1_11");
                    put("atgar", "3_72");
                }},
                new HashMap<>() {{
                    put("trample", "3_138");
                    put("barrage", "3_140");
                    put("walker", "3_157");
                    put("veers", "3_87");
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
    public void NickOfTimeStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("nick").getBlueprint();

        assertEquals("Nick Of Time", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void NickOfTimeDeploysOnTable() {
        var scn = GetScenario();
        var nick = scn.GetLSCard("nick");

        scn.StartGame();
        scn.MoveCardsToLSHand(nick);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSDeployAvailable(nick));
        scn.LSDeployCard(nick);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, nick);
    }

    @Test
    public void NickOfTimeTakesAttackPatternDeltaFromReserveDeckDuringControlPhase() {
        var scn = GetScenario();
        var nick = scn.GetLSCard("nick");
        var delta = scn.GetLSCard("delta");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(nick);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(delta);
        assertTrue(scn.LSCardActionAvailable(nick, "Take card into hand from Reserve Deck"));
        scn.LSUseCardAction(nick, "Take card into hand from Reserve Deck");
        int safety = 0;
        while (safety++ < 16 && !scn.LSHasCardChoiceAvailable(delta)) {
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
        scn.LSChooseCard(delta);
        scn.PassAllResponses();
        assertEquals(Zone.HAND, delta.getZone());
    }

    @Test
    public void NickOfTimeGivesDackAndWesEachPilotTwo() {
        var scn = GetScenario();
        var nick = scn.GetLSCard("nick");
        var dack = scn.GetLSCard("dack");
        var wes = scn.GetLSCard("wes");
        var speeder = scn.GetLSCard("speeder");
        var second = scn.GetLSCard("second");
        var han = scn.GetLSCard("han");
        var other = scn.GetLSCard("other");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), speeder, second, other);
        scn.BoardAsPilot(speeder, dack);
        scn.BoardAsPilot(second, wes);
        scn.BoardAsPilot(other, han);
        int speederPower = scn.GetPower(speeder);
        int secondPower = scn.GetPower(second);
        int otherPower = scn.GetPower(other);
        scn.MoveCardsToLSSideOfTable(nick);
        assertEquals(speederPower + 2, scn.GetPower(speeder));
        assertEquals(secondPower + 2, scn.GetPower(second));
        assertEquals(otherPower, scn.GetPower(other));
        // both aboard one starship: each adds 2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wes);
        scn.BoardAsPilot(speeder, wes);
        assertEquals(speederPower + 4, scn.GetPower(speeder));
        assertTrue(Filters.pilot.accepts(scn.game(), dack));
        scn.MoveCardsToTopOfLSLostPile(nick);
        assertFalse(Filters.pilot.accepts(scn.game(), dack));
    }

    @Test
    public void NickOfTimeTakesOneListedCardOncePerControlPhase() {
        for (String key : List.of("delta", "tactics", "lucky", "pass", "rapid", "harpoon")) {
            var scn = GetScenario();
            var nick = scn.GetLSCard("nick");
            var card = scn.GetLSCard(key);
            scn.StartGame();
            scn.MoveCardsToLSSideOfTable(nick);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.MoveCardsToTopOfLSReserveDeck(card, scn.GetLSCard("speeder"));
            scn.LSUseCardAction(nick, "Take card into hand from Reserve Deck");
            scn.PassAllResponses();
            assertTrue(selectable(scn, card));
            assertFalse(selectable(scn, scn.GetLSCard("speeder")));
            scn.LSChooseCard(card);
            scn.PassAllResponses();
            assertEquals(Zone.HAND, card.getZone());
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(nick, "Take card into hand"));
            scn.SkipToPhase(Phase.DEPLOY);
            assertFalse(scn.LSCardActionAvailable(nick, "Take card into hand"));
        }
    }

    @Test
    public void NickOfTimeLosesTwoForceToCancelTrampleOrWalkerBarrage() {
        for (String key : List.of("trample", "barrage"))
            for (boolean cancel : List.of(true, false)) {
                var scn = GetScenario();
                var nick = scn.GetLSCard("nick");
                var han = scn.GetLSCard("han");
                var atgar = scn.GetLSCard("atgar");
                var interrupt = scn.GetDSCard(key);
                var site = scn.GetDSStartingLocation();
                scn.StartGame();
                scn.MoveCardsToLSSideOfTable(nick);
                scn.MoveCardsToLocation(site, scn.GetDSCard("walker"), han, atgar);
                scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("veers"));
                scn.MoveCardsToDSHand(interrupt);
                scn.SkipToDSTurn(Phase.CONTROL);
                scn.PrepareDSDestiny(4);
                var target = key.equals("trample") ? han : atgar;
                scn.DSPlayCard(interrupt);
                for (var choice : List.of(scn.GetDSCard("walker"), target))
                    if (scn.DSHasCardChoiceAvailable(choice))
                        scn.DSChooseCard(choice);
                while (scn.LSGetDecision() == null)
                    scn.DSPass();
                assertTrue(scn.LSCardActionAvailable(nick, "Cancel"));
                if (cancel) {
                    scn.LSUseCardAction(nick, "Cancel");
                    scn.PassAllResponses();
                    scn.LSPayRemainingForceLossFromReserveDeck();
                    scn.PassAllResponses();
                    assertTrue(target.getZone().isInPlay());
                    assertEquals(2, scn.GetLSLostPileCount());
                } else {
                    scn.PassAllResponses();
                    assertTrue(scn.GetLSLostPile().contains(target));
                }
            }
    }

    /** Whether the open list of cards lets Light Side pick the card (such lists also show cards that may not be picked). */
    private boolean selectable(VirtualTableScenario scn, PhysicalCardImpl card) {
        int i = scn.LSGetADParamAsList("blueprintId").indexOf(card.getBlueprintId(true));
        return i >= 0 && scn.LSGetADParamAsList("selectable").get(i).equals("true");
    }
}
