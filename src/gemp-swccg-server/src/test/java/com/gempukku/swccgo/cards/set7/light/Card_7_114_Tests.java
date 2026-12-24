package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_114_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corridor", "7_114");
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("bossk", "4_92");
                    put("stormtrooper", "1_194");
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
    public void CloudCityNorthCorridorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("corridor").getBlueprint();

        assertEquals("Cloud City: North Corridor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("corridor")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("corridor")));
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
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

    private void LightControls(VirtualTableScenario scn) {
        var corridor = scn.GetLSCard("corridor");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, luke);
        scn.LSActivateForceCheat(3);
    }

    private void DarkControlsAndLightDrains(VirtualTableScenario scn, int force) {
        var corridor = scn.GetLSCard("corridor");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, vader);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.DSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.DrainDSForcePileTo(force);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
    }

    @Test
    public void CloudCityNorthCorridorLightSideCancelsForceDrainAtCloudCitySiteForOneForceOncePerTurn() {
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");
        var vader = scn.GetDSCard("vader");

        LightControls(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        scn.LSUseCardAction(corridor, "Cancel Force drain");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertFalse(scn.IsActiveForceDrain());
    }

    @Test
    public void CloudCityNorthCorridorLightSideCannotCancelForceDrainAtOtherSite() {
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");
        var vader = scn.GetDSCard("vader");

        LightControls(scn);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardActionAvailable(corridor));
    }

    @Test
    public void CloudCityNorthCorridorLightSideCannotCancelForceDrainWithoutControl() {
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");
        var vader = scn.GetDSCard("vader");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        LightControls(scn);
        scn.MoveCardsToLocation(corridor, stormtrooper);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardActionAvailable(corridor));
    }

    @Test
    public void CloudCityNorthCorridorDarkSideCancelsForceDrainAtCloudCitySiteForTwoForce() {
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");

        DarkControlsAndLightDrains(scn, 2);
        scn.DSUseCardAction(corridor, "Cancel Force drain");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertFalse(scn.IsActiveForceDrain());
    }

    @Test
    public void CloudCityNorthCorridorDarkSideCannotCancelForceDrainWithOneForce() {
        var scn = GetScenario();
        var corridor = scn.GetLSCard("corridor");

        DarkControlsAndLightDrains(scn, 1);
        assertFalse(scn.DSAnyActionsAvailable() && scn.DSCardActionAvailable(corridor));
    }
}
