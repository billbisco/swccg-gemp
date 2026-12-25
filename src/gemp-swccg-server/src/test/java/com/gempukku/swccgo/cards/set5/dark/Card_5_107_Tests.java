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

public class Card_5_107_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("console", "5_107");
                    put("chamber", "5_166");
                    put("freezing", "5_114");
                    put("freezing2", "5_114");
                    put("prepare", "5_148");
                    put("ugnaught", "5_105");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                }},
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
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
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void CarboniteChamberConsoleDeploysOnlyOnCarboniteChamber() {
        var scn = GetScenario();
        var console = scn.GetDSCard("console");

        scn.StartGame();
        scn.MoveCardsToDSHand(console);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(console));

        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("console"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("console"));
        scn.DSChooseCard(scn.GetDSCard("chamber"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("chamber"), scn.GetDSCard("console")));
    }

    @Test
    public void CarboniteChamberConsoleTakesUgnaughtPrepareTheChamberOrCarbonFreezingIntoHandOncePerTurn() {
        var scn = GetScenario();
        var console = scn.GetDSCard("console");
        var chamber = scn.GetDSCard("chamber");
        var freezing = scn.GetDSCard("freezing");
        var prepare = scn.GetDSCard("prepare");
        var ugnaught = scn.GetDSCard("ugnaught");
        var vader = scn.GetDSCard("vader");

        //test1: only those three; test2: costs 1 Force; test3: once each turn
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, console);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(freezing, prepare, ugnaught, vader);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(console);
        scn.PassAllResponses();
        scn.DSExpectDecision("into hand");
        assertTrue(scn.DSHasCardChoicesAvailable(freezing, prepare, ugnaught)); //test1
        scn.DSChooseCard(ugnaught);
        scn.PassAllResponses();
        assertInHand(ugnaught);
        assertEquals(force - 1, scn.GetDSForcePileCount()); //test2
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(console)); //test3
    }

    private boolean HanFrozenByDestinyOfSix(boolean withConsole) {
        var scn = GetScenario();
        var chamber = scn.GetDSCard("chamber");
        var han = scn.GetLSCard("han");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        if (withConsole) {
            scn.AttachCardsTo(chamber, scn.GetDSCard("console"));
        }
        scn.AttachCardsTo(chamber, scn.GetDSCard("freezing"));
        scn.MoveCardsToLocation(chamber, scn.GetDSCard("trooper"));
        scn.CaptureCardWith(scn.GetDSCard("trooper"), han);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("freezing"));
        scn.DSChooseCard(han);
        scn.PassAllResponses();
        return han.isFrozen();
    }

    @Test
    public void CarboniteChamberConsoleAddsThreeToCarbonFreezingDestiny() {
        //test1: 6 + 2 does not exceed 10; test2: 6 + 2 + 3 does
        assertFalse(HanFrozenByDestinyOfSix(false)); //test1
        assertTrue(HanFrozenByDestinyOfSix(true)); //test2
    }
}
