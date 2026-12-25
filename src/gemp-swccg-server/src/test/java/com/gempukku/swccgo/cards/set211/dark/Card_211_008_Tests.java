package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

public class Card_211_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("console", "211_8");
                    put("chamber", "5_166");
                    put("yours", "5_144");
                    put("vader", "1_168");
                    put("fett", "5_91");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CarboniteChamberConsoleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("console").getBlueprint();

        assertEquals("Carbonite Chamber Console", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_11);
            add(Icon.DEVICE);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void CarboniteChamberConsoleDeploysOnCarboniteChamber() {
        var scn = GetScenario();
        var console = scn.GetDSCard("console");
        var chamber = scn.GetDSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToDSHand(console);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(console);
        scn.DSChooseCard(chamber);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(chamber, console));
    }

    @Test
    public void CarboniteChamberConsoleActivatesOneForceDuringOpponentsTurnWithFrozenCaptiveOnTable() {
        var scn = GetScenario();
        var console = scn.GetDSCard("console");
        var chamber = scn.GetDSCard("chamber");
        var fett = scn.GetDSCard("fett");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, console);
        scn.MoveCardsToLocation(chamber, fett, luke);
        scn.CaptureCardWith(fett, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(console, "Activate 1 Force"));

        scn.FreezeCard(luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(console, "Activate 1 Force");
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(console, "Activate 1 Force"));

        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(console, "Activate 1 Force"));
    }

    @Test
    public void CarboniteChamberConsoleTakesHesAllYoursBountyHunterIntoHandForOneForce() {
        var scn = GetScenario();
        var console = scn.GetDSCard("console");
        var chamber = scn.GetDSCard("chamber");
        var yours = scn.GetDSCard("yours");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, console);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(yours, vader);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(console, "He's All Yours");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(yours);
        scn.PassAllResponses();
        assertInHand(yours);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(console, "He's All Yours"));
    }
}
