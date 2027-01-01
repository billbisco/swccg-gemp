package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_273_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("walkway", "7_273");
                    put("platform", "5_169");
                    put("chamber", "5_166");
                }},
                20, 20,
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
    public void UpperWalkwayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("walkway").getBlueprint();

        assertEquals("Cloud City: Upper Walkway", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("walkway")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("walkway")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    @Test
    public void UpperWalkwayDarkSideMayMoveForFreeToAnyOtherCloudCityExteriorSiteDuringMovePhase() {
        var scn = GetScenario();
        //test1: not in another phase
        //test2: to exterior Cloud City sites only, without using Force
        var walkway = scn.GetDSCard("walkway");
        var platform = scn.GetDSCard("platform");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(walkway);
        scn.MoveLocationToTable(platform);
        scn.MoveLocationToTable(chamber);
        var trooper = scn.GetDSFiller(1);
        scn.MoveCardsToLocation(walkway, trooper);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(walkway)); //test1
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(walkway);
        scn.DSChooseCard(walkway);
        assertTrue(scn.DSHasCardChoiceAvailable(platform)); //test2
        assertFalse(scn.DSHasCardChoiceAvailable(chamber));
        assertFalse(scn.DSHasCardChoiceAvailable(dsLocation));
        scn.DSChooseCard(platform);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertAtLocation(platform, trooper);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void UpperWalkwayLightSideForceDrainIsOneLessHere() {
        var scn = GetScenario();
        //the Dark Side drain here is not reduced
        var walkway = scn.GetDSCard("walkway");

        scn.StartGame();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(walkway);
        scn.MoveCardsToLocation(walkway, scn.GetLSFiller(1));
        assertEquals(2 - 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), walkway, scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(lsLocation, scn.GetLSFiller(1));
        scn.MoveCardsToLocation(walkway, scn.GetDSFiller(1));
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), walkway, scn.DS), scn.epsilon);
    }

    @Test
    public void UpperWalkwayLightSideCancelsDarkSideTextWhileControlling() {
        var scn = GetScenario();
        //test1: both sides there: the Dark Side text works
        //test2: Light Side controls: only the Dark Side text is canceled
        var luke = scn.GetLSCard("luke");
        var walkway = scn.GetDSCard("walkway");

        scn.StartGame();
        var lsLocation = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(walkway);
        scn.MoveCardsToLocation(walkway, scn.GetDSFiller(1), luke);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(walkway.isLocationGameTextCanceledForPlayer(scn.DS)); //test1
        scn.MoveCardsToLocation(lsLocation, scn.GetDSFiller(1));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(walkway.isLocationGameTextCanceledForPlayer(scn.DS)); //test2
        assertFalse(walkway.isLocationGameTextCanceledForPlayer(scn.LS));
    }
}
