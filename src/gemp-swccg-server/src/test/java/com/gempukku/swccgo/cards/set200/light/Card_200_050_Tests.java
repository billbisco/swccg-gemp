package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Careful Planning */
public class Card_200_050_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "200_50"); // Careful Planning
                    put("site", "1_133"); // Tatooine: Mos Eisley
                    put("planning", "9_41"); // Strike Planning
                    put("assignments", "9_39"); // Squadron Assignments
                    put("aim", "8_34"); // Aim High
                    put("traffic", "1_66"); // Traffic Control
                }},
                new HashMap<>() {{
                }},
                20, 20,
                new StartingSetup.StartingLocation("1_127"),
                StartingSetup.DefaultDSGroundLocation,
                CAREFUL_PLANNING,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CarefulPlanningStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Careful Planning", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CarefulPlanningDeploysRelatedSiteAndThreeEffectsAlwaysImmuneToAlterAndIsLost() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var site = scn.GetLSCard("site");
        var planning = scn.GetLSCard("planning");
        var assignments = scn.GetLSCard("assignments");
        var aim = scn.GetLSCard("aim");
        var traffic = scn.GetLSCard("traffic");

        scn.StartGame();
        assertEquals(Zone.LOCATIONS, site.getZone());
        assertInZone(Zone.SIDE_OF_TABLE, planning, assignments, aim);
        assertInZone(Zone.TOP_OF_LOST_PILE, card);
        assertFalse(traffic.getZone().isInPlay());
    }

    private static final StartingSetup CAREFUL_PLANNING = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>();
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSExpectDecision("Choose starting interrupt");
            scn.LSChooseCard(scn.GetLSCard("card"));
            scn.PassAllResponses();
            scn.LSChoose("Left");
            scn.PassAllResponses();
            assertEquals(3, scn.LSGetSelectableCount());
            scn.LSChooseCard(scn.GetLSCard("planning"));
            scn.PassAllResponses();
            scn.LSChooseCard(scn.GetLSCard("assignments"));
            scn.PassAllResponses();
            scn.LSChooseCard(scn.GetLSCard("aim"));
            scn.PassAllResponses();
        }
    };
}
