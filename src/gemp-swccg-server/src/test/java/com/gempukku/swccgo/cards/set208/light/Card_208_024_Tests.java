package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Yavin 4: Massassi War Room */
public class Card_208_024_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "208_24"); // Yavin 4: Massassi War Room
                    put("dodonna", "1_10"); // General Dodonna
                    put("rebel", "1_28"); // Rebel Trooper
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("stun", "1_268"); // Set For Stun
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
    public void MassassiWarRoomStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Yavin 4: Massassi War Room", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_8);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
        }});
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.WAR_ROOM);
        }});
    }

    @Test
    public void MassassiWarRoomDeploysRebelLeaderHereFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var dodonna = scn.GetLSCard("dodonna");
        var rebel = scn.GetLSCard("rebel");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(dodonna, rebel);
        scn.LSUseCardAction(card, "Reserve Deck");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(dodonna);
        scn.PassAllResponses();
        assertAtLocation(card, dodonna);
        scn.DSPass();
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void MassassiWarRoomMakesLightSideCharactersHereImmuneToSetForStun() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var stun = scn.GetDSCard("stun");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, luke);
        scn.MoveCardsToDSHand(stun);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardPlayAvailable(stun));
    }

    @Test
    public void MassassiWarRoomDoesNotProtectCharactersElsewhereFromSetForStun() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var luke = scn.GetLSCard("luke");
        var stun = scn.GetDSCard("stun");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(lsSite, luke);
        scn.MoveCardsToDSHand(stun);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(stun));
    }
}
