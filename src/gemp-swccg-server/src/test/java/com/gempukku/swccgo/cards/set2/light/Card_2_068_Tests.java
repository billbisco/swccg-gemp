package com.gempukku.swccgo.cards.set2.light;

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

public class Card_2_068_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ruins", "2_68");
                    put("leader", "9_16");
                    put("trooper", "1_28");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("deathstar", "2_143");
                    put("stormtrooper", "1_194");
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
    public void MassassiRuinsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ruins").getBlueprint();

        assertEquals("Yavin 4: Massassi Ruins", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("ruins")));
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("ruins")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void MassassiRuinsAddsOneToPowerOfLightSideStarshipsAtDeathStarWhenControllingWithLeader() {
        var scn = GetScenario();
        var ruins = scn.GetLSCard("ruins");
        var leader = scn.GetLSCard("leader");
        var trooper = scn.GetLSCard("trooper");
        var xwing = scn.GetLSCard("xwing");
        var deathstar = scn.GetDSCard("deathstar");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var elsewhere = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(ruins);
        scn.MoveLocationToTable(deathstar);
        scn.MoveCardsToLocation(ruins, trooper);
        scn.MoveCardsToLocation(deathstar, xwing);
        assertEquals(3, scn.GetPower(xwing));

        scn.MoveCardsToLocation(ruins, leader);
        assertEquals(4, scn.GetPower(xwing));

        scn.MoveCardsToLocation(ruins, stormtrooper);
        assertEquals(3, scn.GetPower(xwing));
    }

    @Test
    public void MassassiRuinsAddsOneToDarkSideForceDrain() {
        var scn = GetScenario();
        var ruins = scn.GetLSCard("ruins");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        scn.StartGame();
        scn.MoveLocationToTable(ruins);
        scn.MoveCardsToLocation(ruins, stormtrooper);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(ruins);
        scn.PassForceDrainStartResponses();
        assertEquals(3, scn.GetForceDrainTotal());
    }
}
