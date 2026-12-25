package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_201_036_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("sentry", "201_36");
                    put("vader", "1_168");
                    put("executor", "4_167");
                    put("stormtrooper", "1_194");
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
    public void TieSentryShipsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sentry").getBlueprint();

        assertEquals("TIE Sentry Ships", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_1);
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TieSentryShipsTakesDrawnStarshipIntoHandToRedrawDestiny() {
        var scn = GetScenario();
        var sentry = scn.GetDSCard("sentry");
        var vader = scn.GetDSCard("vader");
        var executor = scn.GetDSCard("executor");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, trooper);
        scn.MoveCardsToDSHand(sentry);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(4);
        scn.MoveCardsToTopOfDSReserveDeck(executor);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSPass();
        scn.DSPlayCard(sentry, "Take destiny card into hand");
        scn.PassAllResponses();
        assertInHand(executor);
        // Vader adds 1 to the new draw
        assertEquals(5, scn.GetDSTotalDestiny());
        assertInZone(Zone.USED_PILE, sentry);
    }

    @Test
    public void TieSentryShipsRetrievesStarshipIntoHandForThreeForce() {
        var scn = GetScenario();
        var sentry = scn.GetDSCard("sentry");
        var vader = scn.GetDSCard("vader");
        var executor = scn.GetDSCard("executor");
        scn.StartGame();
        scn.MoveCardsToDSHand(sentry);
        scn.MoveCardsToTopOfDSLostPile(executor, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(sentry, "Retrieve a starship");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(executor);
        scn.PassAllResponses();
        assertInHand(executor);
        assertEquals(force - 3, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, sentry);
    }
}
