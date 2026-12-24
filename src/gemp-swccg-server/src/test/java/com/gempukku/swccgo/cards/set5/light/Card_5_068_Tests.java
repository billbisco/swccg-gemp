package com.gempukku.swccgo.cards.set5.light;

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

public class Card_5_068_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shocking", "5_068");
                    put("scomp", "1_139");
                }},
                new HashMap<>() {{
                    put("crew", "1_266");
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
    public void ShockingInformationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shocking").getBlueprint();
        assertEquals("Shocking Information", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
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
    public void ShockingInformationDisablesScompLinksAtALocationForTheTurn() {
        var scn = GetScenario();
        var shocking = scn.GetLSCard("shocking");
        var scomp = scn.GetLSCard("scomp");

        scn.StartGame();
        scn.MoveLocationToTable(scomp);
        scn.MoveCardsToLSHand(shocking);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(Filters.has_Scomp_link.accepts(scn.game(), scomp));
        scn.LSPlayCard(shocking, "Disable scomp links");
        scn.LSChooseCard(scomp);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, shocking);
        assertFalse(Filters.has_Scomp_link.accepts(scn.game(), scomp));
        scn.SkipToDSTurn();
        assertTrue(Filters.has_Scomp_link.accepts(scn.game(), scomp));
    }

    @Test
    public void ShockingInformationMakesOpponentLoseFourForceAndTheCardThatScansYourHand() {
        var scn = GetScenario();
        var shocking = scn.GetLSCard("shocking");
        var crew = scn.GetDSCard("crew");

        scn.StartGame();
        scn.MoveCardsToLSHand(shocking);
        scn.MoveCardsToDSHand(crew);
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.DSPlayCard(crew);
        scn.PassForceUseResponses();
        scn.PassCardPlayResponses();
        scn.LSPlayCard(shocking, "Make opponent lose Force and card");
        scn.PassAllResponses();
        scn.DSDismissRevealedCards();
        System.out.println("C "+scn.DescribeDecision(scn.DS)+scn.DescribeDecision(scn.LS)+scn.GetDSLostPileCount());
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 5, scn.GetDSLostPileCount());
        assertInZone(Zone.LOST_PILE, crew);
    }
}
