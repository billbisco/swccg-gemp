package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.timing.Action;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Cloud City: Upper Plaza Corridor: extra regular moves may use location-text movement.
 */
public class Card_5_084_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("plaza", "5_84");
                    put("downtown", "7_113");
                    put("poe", "204_8");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("far", "5_166");
                }},
                40,
                40,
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
        var card = scn.GetLSCard("plaza").getBlueprint();

        assertEquals(Title.Upper_Plaza_Corridor, card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
    }

    @Test
    public void CloudCityUpperPlazaCorridorExtraRegularMoveMayUseLocationText() {
        var scn = GetScenario();
        var plaza = scn.GetLSCard("plaza");
        var downtown = scn.GetLSCard("downtown");
        var poe = scn.GetLSCard("poe");

        scn.StartGame();
        scn.MoveLocationToTable(plaza);
        scn.MoveLocationToTable(downtown);
        scn.MoveCardsToLocation(plaza, poe);
        scn.SkipToPhase(Phase.CONTROL);

        assertEquals(Phase.CONTROL, scn.gameState().getCurrentPhase());
        Action duringControl = poe.getBlueprint().getRegularMoveAction(
                scn.LS, scn.game(), poe, false, 0, false, false, Filters.any);
        assertNull(duringControl);

        Action extraRegular = poe.getBlueprint().getRegularMoveAction(
                scn.LS, scn.game(), poe, false, 0, true, false, Filters.any);
        assertNotNull(extraRegular);
        String text = extraRegular.getText() == null ? "" : extraRegular.getText().toLowerCase();
        assertTrue(text.contains("cloud city") || text.contains("location") || text.contains("regular move"));
    }

    @Test
    public void CloudCityUpperPlazaCorridorLetsYouMoveFreeToAndFromAnyCloudCitySite() {
        var scn = GetScenario();
        //test1: from here to a Cloud City site that is not adjacent, using no Force
        //test2: only to Cloud City sites
        //test3: from a Cloud City site to here

        var plaza = scn.GetLSCard("plaza");
        var downtown = scn.GetLSCard("downtown");
        var far = scn.GetDSCard("far");
        var walkway = scn.GetLSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var poe = scn.GetLSCard("poe");

        scn.StartGame();
        scn.MoveLocationToTable(downtown);
        scn.MoveLocationToTable(far);
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(plaza, luke);
        scn.MoveCardsToLocation(far, poe);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(plaza, "Move from here to other Cloud City site");
        scn.LSChooseCard(plaza);
        assertTrue(scn.LSHasCardChoicesAvailable(downtown, far, walkway)); //test1
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSStartingLocation())); //test2
        scn.LSChooseCard(downtown);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertAtLocation(downtown, luke); //test1

        scn.DSPass();
        scn.LSUseCardAction(plaza, "Move from other Cloud City site to here");
        scn.LSChooseCard(far);
        scn.LSChooseCard(plaza);
        scn.LSChooseCard(poe);
        scn.PassAllResponses();
        assertAtLocation(plaza, poe); //test3
        assertEquals(force, scn.GetLSForcePileCount()); //test1
    }

    @Test
    public void CloudCityUpperPlazaCorridorFreeMoveIsNotForOpponentNorOutsideYourMovePhase() {
        var scn = GetScenario();
        //test1: no action for Dark Side in its move phase, nor for Light Side then
        //test2: no action in your deploy phase

        var plaza = scn.GetLSCard("plaza");

        scn.StartGame();
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(plaza, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.MOVE);
        assertFalse(scn.DSCardActionAvailable(plaza)); //test1
        scn.DSPass();
        assertTrue(scn.AwaitingLSMovePhaseActions());
        assertFalse(scn.LSCardActionAvailable(plaza)); //test1
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(plaza, "Move from")); //test2
    }

    @Test
    public void CloudCityUpperPlazaCorridorAddsOneToDarkSideForceDrainIfItControls() {
        var scn = GetScenario();
        //test1: Dark Side drains for the Light Side icon plus 1
        //test2: Light Side gets no bonus on its own drain (no Dark Side icons, so nothing is lost)

        var plaza = scn.GetLSCard("plaza");

        scn.StartGame();
        scn.MoveLocationToTable(plaza);
        scn.MoveCardsToLocation(plaza, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(plaza);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal()); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plaza"));
        scn.MoveCardsToLocation(scn.GetLSCard("plaza"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(scn.GetLSCard("plaza"));
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment()); //test2
        assertEquals(lost, scn.GetDSLostPileCount()); //test2
    }
}
