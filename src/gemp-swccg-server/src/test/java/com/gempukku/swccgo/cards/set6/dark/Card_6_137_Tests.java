package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Yuzzum */
public class Card_6_137_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ewok", "8_13"); // Ewok Tribesman
                }},
                new HashMap<>() {{
                    put("card", "6_137"); // Yuzzum
                    put("fett", "5_91"); // Boba Fett
                    put("greedo", "1_178"); // General Tagge
                    put("prisoner", "2_142"); // We Have A Prisoner
                    put("forest", "8_161"); // Endor: Dark Forest
                    put("endor", "8_157"); // Endor
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void YuzzumStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Yuzzum", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.JABBAS_PALACE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
        assertEquals(Species.YUZZUM, card.getSpecies());
    }

    @Test
    public void YuzzumDeploysOnlyOnEndorOrToSameSiteAsBountyHunter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("fett"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("forest"), scn.GetLSStartingLocation()));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("forest"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("forest"), scn.GetDSCard("card"));
    }
    @Test
    public void YuzzumPowerPlusTwoWhenPresentWithEwok() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ewok"));
        assertEquals(2, scn.GetPower(scn.GetDSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ewok"));
        assertEquals(2 + 2, scn.GetPower(scn.GetDSCard("card")));
    }
    @Test
    public void YuzzumTakesWeHaveAPrisonerIntoHandDuringControlPhaseIfBountyHunterPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("trooper"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.SkipToLSTurn();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("fett"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("prisoner"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card into hand");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("prisoner"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("prisoner"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
