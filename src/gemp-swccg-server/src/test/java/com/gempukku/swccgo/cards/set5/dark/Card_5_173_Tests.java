package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_5_173_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("corridor", "5_173");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("lower", "5_171");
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
    public void CloudCityUpperPlazaCorridorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("corridor").getBlueprint();

        assertEquals("Cloud City: Upper Plaza Corridor", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void CloudCityUpperPlazaCorridorAddsOneToLightSidesForceDrainIfControlled() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var corridor = scn.GetDSCard("corridor");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(corridor);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void CloudCityUpperPlazaCorridorDoesNotAddToDarkSidesForceDrain() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, vader);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(corridor);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void CloudCityUpperPlazaCorridorDarkSideMovesFreeBetweenHereAndAnyCloudCitySite() {
        var scn = GetScenario();
        var corridor = scn.GetDSCard("corridor");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetDSCard("trooper");
        var lower = scn.GetDSCard("lower");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        //test1: from here, only to Cloud City sites; test2: to here
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(lower);
        scn.MoveCardsToLocation(corridor, vader);
        scn.MoveCardsToLocation(lsSite, trooper);
        scn.SkipToPhase(Phase.MOVE);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(corridor, "Move from here");
        scn.DSChooseCard(corridor);
        assertTrue(scn.DSHasCardChoicesAvailable(lsSite, lower)); //test1
        assertTrue(scn.DSHasCardChoiceNotAvailable(dsSite)); //test1
        scn.DSChooseCard(lower);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertAtLocation(lower, vader); //test1
        scn.LSPass();
        scn.DSUseCardAction(corridor, "to here");
        scn.DSChooseCard(lsSite);
        scn.DSChooseCard(corridor);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertAtLocation(corridor, trooper); //test2
        assertEquals(force, scn.GetDSForcePileCount());
    }
}
