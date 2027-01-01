package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Ugnaught */
public class Card_5_105_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "5_105"); // Ugnaught
                    put("ugnaught", "5_105"); // Ugnaught
                    put("trooper", "1_194"); // Stormtrooper
                    put("chamber", "5_166"); // Cloud City: Carbonite Chamber
                    put("freezing", "5_114"); // Carbon-Freezing
                    put("blaster", "1_317"); // Imperial Blaster
                    put("belt", "1_207"); // Stormtrooper Utility Belt
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void UgnaughtStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ugnaught", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.UGNAUGHT, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Captive Han goes through Carbon-Freezing (+2 from controlling the chamber) with the given destiny drawn; returns whether he is lost. */
    private boolean IsHanLost(int ugnaughts, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("trooper"), scn.GetLSCard("han"));
        scn.CaptureCardWith(scn.GetDSCard("trooper"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetDSCard("chamber"), scn.GetDSCard("freezing"));
        if (ugnaughts > 0) scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("card"));
        if (ugnaughts > 1) scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("ugnaught"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("freezing"), "Perform Carbon-Freezing");
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        return scn.GetLSCard("han").getZone() == Zone.TOP_OF_LOST_PILE;
    }

    @Test
    public void UgnaughtCumulativelyAddsOneToCarbonFreezingDestinyAtCarboniteChamber() {
        assertTrue(IsHanLost(0, 2));
        assertFalse(IsHanLost(1, 2));
        assertTrue(IsHanLost(1, 1));
        assertFalse(IsHanLost(2, 1));
    }

    @Test
    public void UgnaughtLosesForceFromHandToTakeWeaponOrDeviceFromLostPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("trooper"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("blaster"), scn.GetDSCard("belt"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card into hand from Lost Pile");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("blaster"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("blaster"));
        assertEquals(1, scn.GetDSHandCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void UgnaughtMayNotSearchLostPileWithEmptyHand() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("blaster"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(0, scn.GetDSHandCount());
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
