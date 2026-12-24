package com.gempukku.swccgo.cards.set1220.dark;

import com.gempukku.swccgo.cards.DeckSearchChoices;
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

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_041B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("cantina", "1_128");
                    put("eisley", "1_133");
                    put("warroom", "9_58");
                    put("hut", "1_134");
                    put("forest", "8_72");
                }},
                new HashMap<>() {{
                    put("location", "1220_41");
                    put("dscantina", "1_290");
                    put("dseisley", "1_295");
                    put("dswarroom", "3_145");
                    put("corridor", "1_284");
                    put("jawa", "1_292");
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

    private VirtualTableScenario Deploying(String player, String... reserve) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("location"));
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.SkipToTurn(player, 1);
        scn.SkipToPhase(Phase.CONTROL);
        scn.ActivateForceCheat(player, 3);
        for (String card : reserve)
            scn.MoveCardsToTopOfReserveDeck(player, player.equals(scn.DS) ? scn.GetDSCard(card) : scn.GetLSCard(card));
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void LocationLocationLocationDeploysBattlegroundPlanetSiteNotOnTableForTwoForce() {
        var scn = Deploying(VirtualTableScenario.DS, "dscantina", "dseisley", "dswarroom", "corridor", "jawa");
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("location"), "Deploy battleground planet site");
        scn.PassAllResponses();
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("jawa")));
        // Cantina is on table; Detention Block Corridor is no battleground and on no planet
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("dscantina")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("dswarroom")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.DS, scn.GetDSCard("corridor")));
        scn.DSChooseCard(scn.GetDSCard("dseisley"));
        scn.PassAllResponses();
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetDSCard("dseisley"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("location")));
    }

    @Test
    public void LocationLocationLocationMayBeUsedByOpponentInTheirDeployPhase() {
        var scn = Deploying(VirtualTableScenario.LS, "eisley", "warroom", "hut");
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetDSCard("location"), "Deploy battleground planet site");
        scn.PassAllResponses();
        assertTrue(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("eisley")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("warroom")));
        assertFalse(DeckSearchChoices.mayChoose(scn, scn.LS, scn.GetLSCard("hut")));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void LocationLocationLocationDoesNotRaiseDestinyOfOpponentsLocations() {
        var scn = GetScenario();
        scn.StartGame();
        int before = scn.GetDestiny(scn.GetLSCard("cantina"));
        int yours = scn.GetDestiny(scn.GetDSCard("jawa"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("location"));
        assertEquals(before, scn.GetDestiny(scn.GetLSCard("cantina")));
        assertEquals(yours + 1, scn.GetDestiny(scn.GetDSCard("jawa")));
    }

    @Test
    public void LocationLocationLocationNeedsTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("location"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.DrainDSForcePileTo(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("location")));
    }
}
