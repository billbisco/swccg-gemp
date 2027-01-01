package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Endor Shield (V) */
public class Card_201_029_Tests {
    private static final StartingSetup EndorOperations = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("operations", "8_167"); // Endor Operations
                put("endor", "8_157"); // Endor
                put("bunker", "8_160"); // Endor: Bunker
                put("platform", "8_166"); // Endor: Landing Platform
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.DSChoose("Left");
        }
    };
    private static final StartingSetup RebelStrikeTeam = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("strike", "8_78"); // Rebel Strike Team
                put("landing", "8_77"); // Endor: Rebel Landing Site
                put("endor", "8_68"); // Endor
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };
    private boolean lightObjective = false;

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "201_29"); // Endor Shield
                    put("motti", "1_164"); // Admiral Motti
                    put("thrawn", "10_40"); // Grand Admiral Thrawn
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                lightObjective ? RebelStrikeTeam : StartingSetup.DefaultLSGroundLocation, EndorOperations,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EndorShieldStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Endor Shield", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_1);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private boolean IsLightForceGeneratedAtEndor(boolean shield, boolean withLightObjective) {
        lightObjective = withLightObjective;
        var scn = GetScenario();
        scn.StartGame();
        if (shield) scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        var endor = Filters.findFirstFromTopLocationsOnTable(scn.game(), Filters.Endor_system);
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), endor, scn.LS) > 0;
    }

    @Test
    public void EndorShieldStopsOpponentGeneratingForceAtEndorWithYourEndorObjectiveOnly() {
        assertFalse(IsLightForceGeneratedAtEndor(true, false));
        assertTrue(IsLightForceGeneratedAtEndor(false, false));
        assertTrue(IsLightForceGeneratedAtEndor(true, true));
    }

    @Test
    public void EndorShieldTakesImperialAdmiralIntoHandTwicePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("motti"), scn.GetDSCard("thrawn"), scn.GetDSCard("vader"));
        for (String admiral : new String[]{"motti", "thrawn"}) {
            scn.DSUseCardAction(scn.GetDSCard("card"), "Take card");
            scn.PassAllResponses();
            scn.DSChooseCard(scn.GetDSCard(admiral));
            scn.PassAllResponses();
            assertInHand(scn.GetDSCard(admiral));
            scn.LSPass();
        }
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
