package com.gempukku.swccgo.cards.set7.dark;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_290_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("office", "7_290");
                    put("commander", "2_91");
                    put("stormtrooper", "1_194");
                    put("camp", "1_293");
                    put("ponda", "1_190");
                    put("tatooine", "1_289");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DSStartingLocation("3_147"),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void SpaceportPrefectsOfficeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("office").getBlueprint();

        assertEquals("Spaceport Prefect's Office", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("office")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("office")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPACEPORT_SITE);
        }});
    }

    @Test
    public void SpaceportPrefectsOfficeMayNotDeployToHothOrBespin() {
        var scn = GetScenario();
        var office = scn.GetDSCard("office");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveCardsToDSHand(office);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(office));

        scn.MoveLocationToTable(tatooine);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(office));
    }

    @Test
    public void SpaceportPrefectsOfficeAddsOneToPowerAndForfeitOfImperialsAtSameAndRelatedSitesWithImperialLeaderHere() {
        var scn = GetScenario();
        var office = scn.GetDSCard("office");
        var commander = scn.GetDSCard("commander");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var camp = scn.GetDSCard("camp");
        var ponda = scn.GetDSCard("ponda");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(camp);
        scn.MoveLocationToTable(office);
        scn.MoveCardsToLocation(camp, stormtrooper, ponda);
        assertEquals(1, scn.GetPower(stormtrooper));

        scn.MoveCardsToLocation(office, commander);
        assertEquals(2, scn.GetPower(commander));
        assertEquals(3, scn.GetForfeit(commander));
        assertEquals(2, scn.GetPower(stormtrooper));
        assertEquals(3, scn.GetForfeit(stormtrooper));
        assertEquals(2, scn.GetPower(ponda));
    }
}
