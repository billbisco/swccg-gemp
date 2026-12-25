package com.gempukku.swccgo.cards.set208.dark;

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

import static org.junit.Assert.assertEquals;

/** Alert My Star Destroyer! (V) */
public class Card_208_038_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("card", "208_38"); // Alert My Star Destroyer!
                    put("chimaera", "219_2"); // Chimaera
                    put("thrawn", "207_21"); // Grand Admiral Thrawn
                    put("kessel", "1_288"); // Kessel
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AlertMyStarDestroyerVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Alert My Star Destroyer!", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AlertMyStarDestroyerVRevealsStarDestroyerToDeployItWithMatchingPilotForOneLessEach() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("kessel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("chimaera"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(12);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("thrawn"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        int cost = scn.GetDeployCost(scn.GetDSCard("chimaera")) + scn.GetDeployCost(scn.GetDSCard("thrawn"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Reveal pilot or Star Destroyer");
        scn.DSChooseCard(scn.GetDSCard("chimaera"));
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("thrawn"));
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
    }
}
