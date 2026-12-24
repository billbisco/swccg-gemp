package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_066_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bg", "1230_66");
                    put("slug", "1_53");
                    put("grimtaash", "2_49");
                    put("filler", "1_28");
                    put("houjix", "2_50");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("molator", "1_225");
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

    /** Whether the player may choose the card in the current decision; a searched pile also displays cards that may not be chosen. */
    private boolean selectable(VirtualTableScenario scn, String playerId, PhysicalCardImpl card) {
        String[] displayed = scn.GetADParam(playerId, "blueprintId");
        String[] selectable = scn.GetADParam(playerId, "selectable");
        if (displayed == null || selectable == null) {
            return scn.HasCardChoiceAvailable(playerId, card);
        }
        for (int i = 0; i < displayed.length; i++) {
            if (displayed[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bg").getBlueprint();
        assertEquals("BG-J38", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.JABBAS_PALACE);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("bg");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, card);
        assertTrue(card.getZone() == Zone.AT_LOCATION || card.getZone() == Zone.ATTACHED);
    }

    private VirtualTableScenario withBGJ38() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("bg"));
        return scn;
    }

    @Test
    public void BGJ38RaisesDestinyOfYourDejariksByTwo() {
        var scn = withBGJ38();
        assertEquals(5, scn.GetDestiny(scn.GetLSCard("slug")));
        assertEquals(4, scn.GetDestiny(scn.GetLSCard("grimtaash")));
        //test1: another card of yours
        assertEquals(1, scn.GetDestiny(scn.GetLSCard("filler")));
        //test2: opponent's dejarik
        assertEquals(3, scn.GetDestiny(scn.GetDSCard("molator")));
    }

    @Test
    public void BGJ38MakesGrimtaashImmuneToSense() {
        var scn = withBGJ38();
        assertTrue(Filters.immuneToCardTitle(Title.Sense).accepts(scn.game(), scn.GetLSCard("grimtaash")));
        assertFalse(Filters.immuneToCardTitle(Title.Sense).accepts(scn.game(), scn.GetLSCard("houjix")));
    }

    @Test
    public void BGJ38TakesGrimtaashIntoHandOncePerTurn() {
        var scn = withBGJ38();
        var bg = scn.GetLSCard("bg");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("grimtaash"), scn.GetLSCard("houjix"));
        scn.LSUseCardAction(bg, "Take Grimtaash");
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("houjix")));
        scn.LSChooseCard(scn.GetLSCard("grimtaash"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("grimtaash"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(bg, "Take Grimtaash"));
    }
}
