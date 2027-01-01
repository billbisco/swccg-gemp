package com.gempukku.swccgo.cards.set7.dark;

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

import static org.junit.Assert.assertEquals;

public class Card_7_288_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("scout", "8_23");
                    put("thief", "6_9");
                    put("trooper", "1_28");
                    put("kashyyyk", "2_64");
                }},
                new HashMap<>() {{
                    put("city", "7_288");
                    put("leader", "2_91");
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                    put("tatooine", "1_289");
                    put("hoth", "3_143");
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
    public void SpaceportCityStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("city").getBlueprint();

        assertEquals("Spaceport City", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.F, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("city")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("city")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPACEPORT_SITE);
        }});
    }

    @Test
    public void SpaceportCityMayNotDeployToTheListedSystems() {
        var scn = GetScenario();
        var kashyyyk = scn.GetLSCard("kashyyyk");
        var city = scn.GetDSCard("city");
        var hoth = scn.GetDSCard("hoth");

        scn.StartGame();
        scn.MoveCardsToDSHand(city);
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(kashyyyk);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployLocation(city);
        scn.PassAllResponses();
        assertEquals(Zone.LOCATIONS, city.getZone());
        assertEquals("Tatooine", city.getPartOfSystem());
    }

    @Test
    public void SpaceportCityDarkSideForceDrainIsPlusOneWithNonUniqueImperialLeaderAtSameOrRelatedSite() {
        var scn = GetScenario();
        var city = scn.GetDSCard("city");
        var leader = scn.GetDSCard("leader");
        var vader = scn.GetDSCard("vader");
        var tatooine = scn.GetDSCard("tatooine");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(city);
        scn.MoveCardsToLocation(city, vader);
        assertEquals(1, DrainAt(scn, scn.DS, city));
        scn.MoveCardsToLocation(dsSite, leader);
        assertEquals(2, DrainAt(scn, scn.DS, city));
        scn.MoveCardsToLocation(city, leader);
        assertEquals(2, DrainAt(scn, scn.DS, city));
        scn.MoveCardsToLocation(lsSite, leader);
        assertEquals(1, DrainAt(scn, scn.DS, city));
    }

    @Test
    public void SpaceportCityLightSideForceDrainIsPlusOneWithThiefOrScoutPresent() {
        var scn = GetScenario();
        var scout = scn.GetLSCard("scout");
        var thief = scn.GetLSCard("thief");
        var trooper = scn.GetLSCard("trooper");
        var city = scn.GetDSCard("city");
        var tatooine = scn.GetDSCard("tatooine");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(city);
        scn.MoveCardsToLocation(city, trooper);
        assertEquals(1, DrainAt(scn, scn.LS, city));
        scn.MoveCardsToLocation(city, thief);
        assertEquals(2, DrainAt(scn, scn.LS, city));
        scn.MoveCardsToLocation(dsSite, thief);
        assertEquals(1, DrainAt(scn, scn.LS, city));
        scn.MoveCardsToLocation(city, scout);
        assertEquals(2, DrainAt(scn, scn.LS, city));
    }

    private int DrainAt(VirtualTableScenario scn, String player, PhysicalCardImpl site) {
        return (int) scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, player);
    }
}
