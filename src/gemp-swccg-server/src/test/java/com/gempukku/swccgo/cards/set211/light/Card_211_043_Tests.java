package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Kamino */
public class Card_211_043_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "211_43"); // Kamino
                    put("center", "211_41"); // Kamino: Clone Training Center
                    put("clone", "210_9"); // Clone Trooper
                    put("clone2", "210_9"); // Clone Trooper
                    put("mosEisley", "1_133"); // Tatooine: Mos Eisley
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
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
    public void KaminoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Kamino", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_11);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.EPISODE_I);
        }});
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void KaminoDeploysKaminoSiteFromReserveDeckForOneForceOncePerTurn() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var center = scn.GetLSCard("center");
        var mosEisley = scn.GetLSCard("mosEisley");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(center, mosEisley);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(card, "Kamino site");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(center);
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, center.getZone());
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void KaminoLowersDarkSideForceDrainByOneWhenOpponentHasTwoClones() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var clone = scn.GetLSCard("clone");
        var clone2 = scn.GetLSCard("clone2");
        var tie = scn.GetDSCard("tie");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, tie);
        scn.MoveCardsToLocation(lsSite, clone, clone2);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(card);
        scn.PassAllResponses();
        assertEquals(2 - 1, scn.GetForceDrainTotal());
    }

    @Test
    public void KaminoLeavesDarkSideForceDrainAloneWhenOpponentHasOneClone() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var clone = scn.GetLSCard("clone");
        var tie = scn.GetDSCard("tie");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, tie);
        scn.MoveCardsToLocation(lsSite, clone);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(card);
        scn.PassAllResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }
}
