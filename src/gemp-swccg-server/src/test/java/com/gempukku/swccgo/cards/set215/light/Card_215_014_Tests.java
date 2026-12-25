package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Kashyyyk: Kachirho */
public class Card_215_014_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "215_14"); // Kachirho
                    put("wookiee", "7_50"); // Wookiee
                    put("luke", "1_19"); // Luke Skywalker
                    put("kashyyyk", "2_64"); // Kashyyyk
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("bast", "1_165"); // Chief Bast
                    put("snoova", "10_48"); // Snoova
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KashyyykKachirhoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Kashyyyk: Kachirho", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_15);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private boolean MayDeployKashyyykLocation(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard(character));
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn.LSCardActionAvailable(scn.GetLSCard("card"));
    }

    @Test
    public void KashyyykKachirhoMayDeployKashyyykLocationOnlyIfYouOccupyWithWookiee() {
        assertTrue(MayDeployKashyyykLocation("wookiee"));
        assertFalse(MayDeployKashyyykLocation("luke"));
    }

    @Test
    public void KashyyykKachirhoOncePerTurnDeploysKashyyykLocationFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("wookiee"), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("kashyyyk"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy a Kashyyyk location");
        scn.LSChooseCard(scn.GetLSCard("kashyyyk"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("kashyyyk"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    private int GetForceUsedToDeployBast(boolean occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        if (occupied)
            scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("bast"));
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("bast"));
        scn.DSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void KashyyykKachirhoDarkSidesNonWookieeCharactersDeployHereForOneMoreForceUnlessDarkSideOccupies() {
        assertEquals(2 + 1, GetForceUsedToDeployBast(false));
        assertEquals(2, GetForceUsedToDeployBast(true));
    }
}
