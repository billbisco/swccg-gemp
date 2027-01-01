package com.gempukku.swccgo.cards.set3.light;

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

import static org.junit.Assert.assertEquals;

public class Card_3_057_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("center", "3_57");
                    put("dodonna", "1_10");
                    put("organa", "1_17");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("corridor", "3_146");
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
    public void HothEchoCommandCenterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("center").getBlueprint();

        assertEquals("Hoth: Echo Command Center (War Room)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.LIGHT_FORCE);
            add(Icon.UNDERGROUND);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.WAR_ROOM);
        }});
    }

    @Test
    public void HothEchoCommandCenterForceIconsAreCorrect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("center"));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("center")));
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("center")));
    }

    /** Light Side's total power at a site with Luke, with these cards at the Command Center. */
    private int LightPower(boolean atHoth, boolean contested, String... rebels) {
        var scn = GetScenario();
        var center = scn.GetLSCard("center");
        scn.StartGame();
        scn.MoveLocationToTable(center);
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        var site = atHoth ? scn.GetDSCard("corridor") : scn.GetDSStartingLocation();
        for (String rebel : rebels)
            scn.MoveCardsToLocation(center, scn.GetLSCard(rebel));
        if (contested)
            scn.MoveCardsToLocation(center, scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToEndOfPowerSegment(false);
        return scn.GetLSTotalPower();
    }

    @Test
    public void HothEchoCommandCenterAddsPowerForEachLeaderInBattlesAtHothWhenControlled() {
        assertEquals(5, LightPower(true, false, "dodonna", "organa", "trooper"));
        assertEquals(4, LightPower(true, false, "dodonna", "trooper"));
        assertEquals(3, LightPower(true, false, "trooper"));
        assertEquals(3, LightPower(true, true, "dodonna", "organa"));
        assertEquals(3, LightPower(false, false, "dodonna", "organa"));
    }

    @Test
    public void HothEchoCommandCenterReducesDarkSideForceDrainByOne() {
        var scn = GetScenario();
        var room = scn.GetLSCard("center");
        scn.StartGame();
        scn.MoveLocationToTable(room);
        scn.MoveCardsToLocation(room, scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(room);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void HothEchoCommandCenterAddsBattleDestinyOnlyWhenDarkSideInitiates() {
        for (boolean darkInitiates : new boolean[]{true, false}) {
            var scn = GetScenario();
            var room = scn.GetLSCard("center");
            scn.StartGame();
            scn.MoveLocationToTable(room);
            scn.MoveCardsToLocation(room, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
            if (darkInitiates) {
                scn.SkipToPhase(Phase.BATTLE);
                scn.DSInitiateBattle(room);
                scn.PassAllResponses();
            } else {
                scn.LSStartBattleAndSkipToWeaponsSegment(room);
            }
            assertEquals(darkInitiates ? 2 : 1, scn.GetDSBattleDestinyCount());
            assertEquals(1, scn.GetLSBattleDestinyCount());
        }
    }
}
