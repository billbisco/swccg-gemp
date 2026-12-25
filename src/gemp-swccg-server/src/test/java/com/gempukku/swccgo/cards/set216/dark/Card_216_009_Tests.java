package com.gempukku.swccgo.cards.set216.dark;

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
import static org.junit.Assert.assertFalse;

/** Mustafar: Private Platform (Docking Bay) */
public class Card_216_009_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bay", "1_129"); // Docking Bay 94
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "216_9"); // Mustafar: Private Platform (Docking Bay)
                    put("vader", "1_168"); // Darth Vader
                    put("tie", "1_306"); // Vader's Custom TIE
                    put("shuttle", "7_309"); // Vader's Personal Shuttle
                    put("black11", "9_153"); // Black 11
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void PrivatePlatformStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Mustafar: Private Platform (Docking Bay)", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_16);
        }});
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DOCKING_BAY);
        }});
    }

    private int GetTransitCost(String player, boolean from, boolean vaderHere) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        var start = from ? scn.GetDSCard("card") : scn.GetLSCard("bay");
        var end = from ? scn.GetLSCard("bay") : scn.GetDSCard("card");
        if (vaderHere)
            scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("vader"));
        scn.EnsureForcePile(player, 14);
        if (player.equals(VirtualTableScenario.DS)) {
            scn.MoveCardsToLocation(start, scn.GetDSCard("vader"));
            scn.SkipToPhase(Phase.MOVE);
            int force = scn.GetDSForcePileCount();
            scn.DSUseCardAction(start, "ransit");
            scn.DSChooseCard(end);
            scn.DSChooseCard(scn.GetDSCard("vader"));
            scn.PassAllResponses();
            assertAtLocation(end, scn.GetDSCard("vader"));
            return force - scn.GetDSForcePileCount();
        }
        scn.MoveCardsToLocation(start, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(start, "ransit");
        scn.LSChooseCard(end);
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertAtLocation(end, scn.GetLSCard("luke"));
        return force - scn.GetLSForcePileCount();
    }


    @Test
    public void PrivatePlatformLightSideTransitToOrFromHereRequiresFourMoreForceOrSixMoreIfVaderHere() {
        int normal = 1; //Docking Bay 94
        assertEquals(normal + 4, GetTransitCost(VirtualTableScenario.LS, false, false));
        assertEquals(normal + 6, GetTransitCost(VirtualTableScenario.LS, false, true));
        int from = GetTransitCost(VirtualTableScenario.LS, true, false);
        assertEquals(from + 2, GetTransitCost(VirtualTableScenario.LS, true, true));
    }

    @Test
    public void PrivatePlatformDarkSideDeploysStarfighterWithVaderInTitleHereFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("tie"), scn.GetDSCard("shuttle"), scn.GetDSCard("black11"));
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("shuttle"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("card"), scn.GetDSCard("shuttle"));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }
}
