package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Carbonite Chamber Console (printed) */
public class Card_5_107o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("card", "5_107o"); // ?
                    put("chamber", "5_166"); // Cloud City: Carbonite Chamber
                    put("ugnaught", "5_105"); // Ugnaught
                    put("prepare", "5_148"); // Prepare The Chamber
                    put("freezing", "5_114"); // Carbon-Freezing
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CarboniteChamberConsolePrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Carbonite Chamber Console", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void CarboniteChamberConsolePrintedDeploysOnCarboniteChamber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("chamber"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("chamber"), scn.GetDSCard("card")));
    }

    @Test
    public void CarboniteChamberConsolePrintedUsesOneForceToTakeNamedCardIntoHandOnceEachTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.AttachCardsTo(scn.GetDSCard("chamber"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(2);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("ugnaught"), scn.GetDSCard("prepare"), scn.GetDSCard("freezing"), scn.GetDSCard("vader"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(3, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("prepare"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("prepare"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Take card into hand"));
    }

    @Test
    public void CarboniteChamberConsolePrintedAddsThreeToCarbonFreezingDestiny() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), scn.GetDSCard("trooper"), scn.GetLSCard("han"));
        scn.CaptureCardWith(scn.GetDSCard("trooper"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetDSCard("chamber"), scn.GetDSCard("freezing"), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("freezing"), "Perform Carbon-Freezing");
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("han").isCaptive());
    }
}
