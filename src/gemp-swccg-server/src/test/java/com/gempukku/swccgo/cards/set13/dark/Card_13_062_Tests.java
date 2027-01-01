package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Conduct Your Search */
public class Card_13_062_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scout", "3_16"); // Rebel Scout
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "13_62"); // Conduct Your Search
                    put("door", "8_159"); // Endor: Back Door
                    put("closed", "8_120"); // Closed Door
                    put("trap", "6_159"); // Trap Door
                    put("scout2", "8_92"); // Biker Scout Trooper
                    put("trooper", "1_194"); // Stormtrooper
                    put("forest", "8_161"); // Endor: Dark Forest
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ConductYourSearchStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Conduct Your Search", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ConductYourSearchDeploysOnTableAndDeploysCardWithDoorInTitleOncePerDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("card"));
        scn.LSPass();
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("door"), scn.GetDSCard("trap"));
        scn.DSUseCardAction(scn.GetDSCard("card"), "from Reserve Deck");
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("door")));
        assertFalse(com.gempukku.swccgo.cards.DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("trap"))); // an Interrupt

        scn.DSChooseCard(scn.GetDSCard("door"));
        scn.PassAllResponses();
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("door"));
        if (scn.LSAnyDecisionsAvailable()) scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "from Reserve Deck"));
    }
    @Test
    public void ConductYourSearchReducesPowerAndForfeitOfRebelScoutsOnlyAtEndorSitesWhereYouHaveScout() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetLSCard("scout"), scn.GetLSCard("leia"), scn.GetDSCard("trooper"));
        assertEquals(2, scn.GetPower(scn.GetLSCard("scout")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("scout")));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetDSCard("scout2"));
        assertEquals(2 - 1, scn.GetPower(scn.GetLSCard("scout")));
        assertEquals(3 - 3, scn.GetForfeit(scn.GetLSCard("scout")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("leia")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("scout"), scn.GetDSCard("scout2"));
        assertEquals(2, scn.GetPower(scn.GetLSCard("scout")));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("scout")));
    }
    @Test
    public void ConductYourSearchIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), scn.GetDSCard("card"), "Alter"));
    }
}
