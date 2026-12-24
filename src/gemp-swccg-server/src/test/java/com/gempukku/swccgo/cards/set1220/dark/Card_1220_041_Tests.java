package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("farm", "1_132");
                }},
                new HashMap<>() {{
                    put("location", "1220_41");
                    put("cantina", "1_290");
                    put("jundland", "1_293");
                    put("warroom", "3_145");
                    put("hoth", "3_144");
                    put("hothsystem", "3_143");
                    put("caves", "3_150");
                    put("deathstar", "1_284");
                    put("market", "12_176");
                }},
                10, 10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Whether the player may choose the card in the current decision; a searched pile also displays cards that may not be chosen. */
    private boolean selectable(VirtualTableScenario scn, String playerId, PhysicalCardImpl card) {
        String[] displayed = scn.GetADParam(playerId, "blueprintId");
        String[] selectable = scn.GetADParam(playerId, "selectable");
        if (displayed == null || selectable == null) {
            return scn.HasCardChoiceAvailable(playerId, card);
        }
        for (int i = 0; i < displayed.length; i++) {
            if (displayed[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void LocationLocationLocationStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("location").getBlueprint();

        assertEquals("Location, Location, Location", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void LocationLocationLocationMakesYourLocationsDestinyPlusOne() {
        var scn = GetScenario();
        var location = scn.GetDSCard("location");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        int base = scn.GetDestiny(site);
        scn.MoveCardsToDSHand(location);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(location));
        scn.DSPlayCard(location);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, location);
        assertEquals(base + 1, scn.GetDestiny(site));
    }

    private static final String DEPLOY = "Deploy battleground planet site";

    private VirtualTableScenario inDeployPhase(boolean yours, int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("location"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("cantina"));
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("farm"));
        if (yours) {
            scn.SkipToDSTurn(Phase.CONTROL);
        } else {
            scn.SkipToLSTurn(Phase.CONTROL);
        }
        scn.EnsureDSForcePile(yours ? force : 0);
        scn.DrainDSForcePileTo(yours ? force : 0);
        scn.EnsureLSForcePile(yours ? 0 : force);
        scn.DrainLSForcePileTo(yours ? 0 : force);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void LocationLocationLocationDeploysABattlegroundPlanetSiteForTwoForceOncePerDeployPhase() {
        var scn = inDeployPhase(true, 5);
        var location = scn.GetDSCard("location");
        var cantina = scn.GetDSCard("cantina");
        scn.DSUseCardAction(location, DEPLOY);
        scn.PassForceUseResponses();
        scn.DSChooseCard(cantina);
        scn.DSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, cantina);
        assertEquals(3, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(location, DEPLOY));
    }

    @Test
    public void LocationLocationLocationOffersOnlyBattlegroundPlanetSitesNotOnTableExceptWarRooms() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("location"));
        scn.MoveLocationToTable(scn.GetDSCard("hothsystem"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("cantina"), scn.GetDSCard("jundland"), scn.GetDSCard("hoth"),
                scn.GetDSCard("warroom"), scn.GetDSCard("caves"), scn.GetDSCard("deathstar"), scn.GetDSCard("market"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSUseCardAction(scn.GetDSCard("location"), DEPLOY);
        scn.PassForceUseResponses();
        assertTrue(selectable(scn, scn.DS, scn.GetDSCard("cantina")));
        assertTrue(selectable(scn, scn.DS, scn.GetDSCard("jundland")));
        assertTrue(selectable(scn, scn.DS, scn.GetDSCard("hoth")));
        //test1: a battleground planet site that is a War Room
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("warroom")));
        //test2: no battleground
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("caves")));
        //test3: no planet site
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("deathstar")));
        //test4: a copy of Marketplace is on table
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("market")));
    }

    @Test
    public void LocationLocationLocationNeedsTwoForce() {
        var scn = inDeployPhase(true, 1);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("location"), DEPLOY));
    }

    @Test
    public void LocationLocationLocationLetsOpponentDeployASiteInTheirDeployPhase() {
        var scn = inDeployPhase(false, 2);
        var farm = scn.GetLSCard("farm");
        scn.LSUseCardAction(scn.GetDSCard("location"), DEPLOY);
        scn.PassForceUseResponses();
        scn.LSChooseCard(farm);
        scn.LSChoose("Left");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, farm);
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void LocationLocationLocationNotUsableInTheOtherPlayersDeployPhase() {
        var scn = inDeployPhase(true, 2);
        scn.EnsureLSForcePile(2);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("location"), DEPLOY));
    }

    @Test
    public void LocationLocationLocationDoesNotRaiseDestinyOfOpponentsLocations() {
        var scn = GetScenario();
        scn.StartGame();
        int before = scn.GetDestiny(scn.GetLSStartingLocation());
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("location"));
        assertEquals(before, scn.GetDestiny(scn.GetLSStartingLocation()));
    }
}
