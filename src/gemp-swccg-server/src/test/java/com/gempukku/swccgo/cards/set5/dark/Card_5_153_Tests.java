package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;

public class Card_5_153_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("crew", "1_104");
                    put("vehicle", "3_69");
                }},
                new HashMap<>() {{
                    put("shocking", "5_153");
                    put("scomp", "1_287");
                }},
                40, 40,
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
    public void ShockingRevelationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shocking").getBlueprint();
        assertEquals("Shocking Revelation", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    @Test
    public void ShockingRevelationDisablesScompLinksAtALocationForTheTurn() {
        var scn = GetScenario();
        var shocking = scn.GetDSCard("shocking");
        var scomp = scn.GetDSCard("scomp");

        scn.StartGame();
        scn.MoveLocationToTable(scomp);
        scn.MoveCardsToDSHand(shocking);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(Filters.has_Scomp_link.accepts(scn.game(), scomp));
        scn.DSPlayCard(shocking, "Disable scomp links");
        scn.DSChooseCard(scomp);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, shocking);
        assertFalse(Filters.has_Scomp_link.accepts(scn.game(), scomp));
        scn.SkipToLSTurn();
        assertTrue(Filters.has_Scomp_link.accepts(scn.game(), scomp));
    }

    @Test
    public void ShockingRevelationMakesOpponentLoseFourForceAndTheCardThatScansYourHand() {
        var scn = GetScenario();
        var shocking = scn.GetDSCard("shocking");
        var crew = scn.GetLSCard("crew");
        var vehicle = scn.GetLSCard("vehicle");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vehicle);
        scn.MoveCardsToDSHand(shocking);
        scn.MoveCardsToLSHand(crew);
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(crew);
        scn.PassForceUseResponses();
        scn.PassCardPlayResponses();
        scn.DSPlayCard(shocking, "Make opponent lose Force and card");
        scn.PassAllResponses();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 5, scn.GetLSLostPileCount());
        assertInZone(Zone.LOST_PILE, crew);
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("access", "1_108");
                    put("r2", "2_14");
                    put("site", "1_132");
                    put("karrde", "10_24");
                    put("grim", "2_49");
                }},
                new HashMap<>() {{
                    put("shocking", "5_153");
                    put("q2", "2_99");
                }},
                10,
                10,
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
    public void ShockingRevelationMayNotBePlayedAgainstGrimtaash() {
        var scn = GetScenarioWithOtherCards();

        var shocking = scn.GetDSCard("shocking");
        var grim = scn.GetLSCard("grim");

        scn.StartGame();
        scn.MoveCardsToDSHand(shocking);
        scn.MoveCardsToLSHand(grim);
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayLostInterrupt(grim);
        scn.DSExpectDecision("Use 4 Force - Optional responses");
        assertFalse(scn.DSCardPlayAvailable(shocking));
        // Dark Side gets no chance to play it before the hand is shown
        scn.PassAllResponsesUntil("Opponent's hand");
        assertInHand(shocking);
    }
}
