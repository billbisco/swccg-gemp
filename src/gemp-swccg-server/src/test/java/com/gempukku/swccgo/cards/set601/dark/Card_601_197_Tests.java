package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Combat Readiness */
public class Card_601_197_Tests {
    protected VirtualTableScenario GetScenario() {
        return GetScenario(StartingSetup.DeclineDSStartingInterrupt);
    }

    protected VirtualTableScenario GetScenario(StartingSetup startingInterrupt) {
        return new VirtualTableScenario(
                new HashMap<>() {{

                }},
                new HashMap<>() {{
                    put("site", "12_171"); // Naboo: Swamp
                    put("three", "13_77"); // Naboo: Theed Palace Generator Core
                    put("effect", "11_69"); // Fanfare
                    put("effect2", "11_72"); // I'm Sorry
                    put("notImmune", "2_119"); // Dark Waters
                    put("card", "601_197"); // Combat Readiness
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DSStartingLocation("12_169"),
                StartingSetup.NoLSStartingInterrupts,
                startingInterrupt,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CombatReadinessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Combat Readiness", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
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
            scn.DSChooseCard(scn.GetDSCard("card"));
        }
    };
    @Test
    public void CombatReadinessDeploysRelatedSiteWithFewerThanThreeForceIconsAndEffectsImmuneToAlter() {
        var scn = GetScenario(PLAY_CARD);
        scn.StartGame(false);
        scn.PassAllResponses();
        //the site with three Force icons is no choice, so the other one is deployed at once
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("site"));
        assertFalse(scn.GetDSCard("three").getZone().isInPlay());
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("effect"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("effect2"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("effect").getZone().isInPlay());
        assertTrue(scn.GetDSCard("effect2").getZone().isInPlay());
        assertFalse(scn.GetDSCard("notImmune").getZone().isInPlay());
        assertTrue(scn.GetDSLostPile().contains(scn.GetDSCard("card")));
    }
}
