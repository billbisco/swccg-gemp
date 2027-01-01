package com.gempukku.swccgo.cards.set227.dark;

import com.gempukku.swccgo.cards.set1273.dark.LegacyVb73DarkTestSupport;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** ''Invisible Hand'': Observation Platform */
public class Card_227_003_Tests {
    private static final StartingSetup StunningMove = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("move", "211_26"); // A Stunning Move
                put("republica", "211_17"); // Coruscant: 500 Republica
                put("platform", "211_18"); // Coruscant: Private Platform (Docking Bay)
                put("prisoner", "211_11"); // Insidious Prisoner
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            LegacyVb73DarkTestSupport.resolveUntil(scn, () -> scn.DSDecisionAvailable("Activate"));
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "227_3"); // Invisible Hand: Observation Platform
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StunningMove,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void InvisibleHandObservationPlatformStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Invisible Hand: Observation Platform", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.STARSHIP_SITE);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
            add(Icon.VIRTUAL_SET_27);
            add(Icon.EPISODE_I);
        }});
        assertEquals(List.of(2, 1), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetForceRetrieved(boolean lightOccupies) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetDSCard("prisoner"));
        if (lightOccupies) scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.DSActivateMaxForceAndPass();
        if (lightOccupies) scn.DSChooseAction("Flip");
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("move").isFlipped());
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.DSUseCardAction(scn.GetDSCard("move"), "Search your Force Pile");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetTopOfDSForcePile());
        scn.PassAllResponses();
        int hand = scn.GetDSHandCount();
        scn.LSChooseOption("Opponent takes card into hand");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetDSHandCount());
        return 3 - scn.GetDSLostPileCount();
    }

    @Test
    public void InvisibleHandObservationPlatformRetrievesOneForceWhenYouTakeCardWithAValuableHostage() {
        assertEquals(1, GetForceRetrieved(false));
    }

    @Test
    public void InvisibleHandObservationPlatformRetrievesNothingWhileLightSideOccupies() {
        assertEquals(0, GetForceRetrieved(true));
    }
}
