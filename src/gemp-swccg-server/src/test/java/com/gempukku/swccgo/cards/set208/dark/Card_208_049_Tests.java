package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Hoth: Ice Plains (5th Marker) */
public class Card_208_049_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "208_49"); // Hoth: Ice Plains (5th Marker)
                    put("storm", "3_104"); // Ice Storm
                    put("hoth", "3_143"); // Hoth
                    put("interrupt", "1_249"); // Imperial Barrier
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "3_91"); // Snowtrooper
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
    public void IcePlainsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Hoth: Ice Plains (5th Marker)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_8);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.HOTH);
        }});
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MARKER_5);
        }});
    }

    @Test
    public void IcePlainsExchangesInterruptFromHandWithBottomCardOfReserveDeckOncePerGame() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var hoth = scn.GetDSCard("hoth");
        var interrupt = scn.GetDSCard("interrupt");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(card);
        scn.MoveCardsToDSHand(interrupt, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToBottomOfDSReserveDeck(trooper);
        scn.DSUseCardAction(card, "Exchange");
        scn.PassAllResponses();
        assertInHand(trooper, vader);
        assertEquals(interrupt, scn.GetDSReserveDeck().getLast());
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card, "Exchange"));
    }

    @Test
    public void IcePlainsCancelsIceStormAtHothSite() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var storm = scn.GetDSCard("storm");
        var hoth = scn.GetDSCard("hoth");

        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(card);
        scn.MoveCardsToDSHand(storm);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(storm);
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertTrue(scn.GetDSLostPile().contains(storm));
    }
}
