package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_5_078_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chamber", "5_78");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("freezing", "5_114");
                    put("console", "5_107");
                    put("fett", "5_91");
                    put("ugnaught", "5_105");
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
    public void CarboniteChamberStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chamber").getBlueprint();

        assertEquals("Cloud City: Carbonite Chamber", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetLSCard("chamber")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("chamber")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    @Test
    public void CarboniteChamberAddsOneToLightSideForceDrainWhenControlling() {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(chamber);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void CarboniteChamberLightSideMayCancelCarbonFreezingHereWhenControlling() {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var trooper = scn.GetLSCard("trooper");
        var freezing = scn.GetDSCard("freezing");
        var ugnaught = scn.GetDSCard("ugnaught");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, freezing);
        scn.MoveCardsToLocation(chamber, trooper, ugnaught);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(chamber, "Cancel"));

        scn.MoveCardsToDSHand(ugnaught);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(chamber, "Cancel");
        scn.LSChooseCard(freezing);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, freezing);
    }

    /** Carbon-Freezing targets Luke with a draw of 7, plus 3 for the console; frozen if the total is more than 10. */
    private boolean IsFrozen(boolean darkControls) {
        var scn = GetScenario();
        var chamber = scn.GetLSCard("chamber");
        var trooper = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var freezing = scn.GetDSCard("freezing");
        var console = scn.GetDSCard("console");
        var fett = scn.GetDSCard("fett");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, fett, luke);
        scn.CaptureCardWith(fett, luke);
        if (!darkControls) scn.MoveCardsToLocation(chamber, trooper);
        scn.AttachCardsTo(chamber, freezing, console);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(freezing, "Perform Carbon-Freezing");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        return luke.isFrozen();
    }

    @Test
    public void CarboniteChamberAddsOneToCarbonFreezingDestinyWhenDarkSideControls() {
        assertTrue(IsFrozen(true));
        assertFalse(IsFrozen(false));
    }
}
