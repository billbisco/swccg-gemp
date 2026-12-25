package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Careful Planning */
public class Card_601_240_Tests {
    protected VirtualTableScenario GetScenario() {
        return GetScenario(StartingSetup.DeclineLSStartingInterrupt);
    }

    protected VirtualTableScenario GetScenario(StartingSetup startingInterrupt) {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("site", "12_80"); // Naboo: Swamp
                    put("three", "13_32"); // Naboo: Theed Palace Generator Core
                    put("effect", "11_18"); // Great Shot, Kid!
                    put("effect2", "11_17"); // Don't Do That Again
                    put("notImmune", "3_32"); // Bacta Tank
                    put("card", "601_240"); // Careful Planning
                }},
                new HashMap<>() {{

                }},
                20, 20,
                StartingSetup.LSStartingLocation("12_78"),
                StartingSetup.DefaultDSGroundLocation,
                startingInterrupt,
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
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Plays the card as the starting interrupt. */
    private static final StartingSetup PLAY_CARD = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>();
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("card"));
        }
    };
    @Test
    public void CarefulPlanningDeploysRelatedSiteWithFewerThanThreeForceIconsAndEffectsImmuneToAlter() {
        var scn = GetScenario(PLAY_CARD);
        scn.StartGame(false);
        scn.PassAllResponses();
        //the site with three Force icons is no choice, so the other one is deployed at once
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("site"));
        assertFalse(scn.GetLSCard("three").getZone().isInPlay());
        assertEquals(2, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("effect"));
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("effect2"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("effect").getZone().isInPlay());
        assertTrue(scn.GetLSCard("effect2").getZone().isInPlay());
        assertFalse(scn.GetLSCard("notImmune").getZone().isInPlay());
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
    }
}
