package com.gempukku.swccgo.cards.set217.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The Rise Of Skywalker */
public class Card_217_051_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "217_51"); // The Rise Of Skywalker
                    put("family", "217_50"); // The Force Is Strong In My Family
                    put("planning", "9_41"); // Strike Planning
                    put("assignments", "9_39"); // Squadron Assignments
                    put("traffic", "1_66"); // Traffic Control
                }},
                new HashMap<>() {{
                }},
                20, 20,
                new StartingSetup.StartingLocation("217_48"),
                StartingSetup.DefaultDSGroundLocation,
                RISE_OF_SKYWALKER,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TheRiseOfSkywalkerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("The Rise Of Skywalker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST_OR_STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_17);
            add(Icon.SKYWALKER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TheRiseOfSkywalkerStartingDeploysTheForceIsStrongInMyFamilyAndTwoFreeEffectsAndReturnsToReserveDeck() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var family = scn.GetLSCard("family");
        var planning = scn.GetLSCard("planning");
        var assignments = scn.GetLSCard("assignments");
        var traffic = scn.GetLSCard("traffic");

        scn.StartGame();
        assertTrue(family.getZone().isInPlay());
        assertInZone(Zone.SIDE_OF_TABLE, planning, assignments);
        assertFalse(traffic.getZone().isInPlay());
        assertFalse(scn.GetLSLostPile().contains(card));
    }

    @Test
    public void TheRiseOfSkywalkerLostPeeksAtCardsInYourForcePile() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayLostInterrupt(card);
        scn.PassAllResponses();
        scn.LSExpectDecision("Force Pile");
        assertEquals(force, scn.LSGetBPChoices().size());
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, card);
    }

    private static final StartingSetup RISE_OF_SKYWALKER = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>();
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChoose("Left");
            scn.LSExpectDecision("Choose starting interrupt");
            scn.LSChooseCard(scn.GetLSCard("card"));
            scn.PassAllResponses();
            scn.LSChooseOption("I Have It");
            scn.PassAllResponses();
            assertEquals(2, scn.LSGetSelectableCount());
            scn.LSChooseCard(scn.GetLSCard("planning"));
            scn.PassAllResponses();
        }
    };
}
