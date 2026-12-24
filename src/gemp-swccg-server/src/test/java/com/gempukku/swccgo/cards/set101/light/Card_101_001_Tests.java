package com.gempukku.swccgo.cards.set101.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.filters.Filters;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Death Star: Level 6 Core Shaft Corridor */
public class Card_101_001_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corridor", "101_1");
                    put("luke", "1_19"); // Luke Skywalker
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("trooper", "1_28"); // Rebel Trooper
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                    put("war", "1_287"); // Death Star: War Room
                    put("military", "1_286"); // Death Star: Level 4 Military Corridor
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
    public void DeathStarLevelSixCoreShaftCorridorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("corridor").getBlueprint();
        
        assertEquals("Death Star: Level 6 Core Shaft Corridor", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE_INTRO_TWO_PLAYER, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void DeathStarLevelSixCoreShaftCorridorLukeAndObiWanArePowerPlusTwoIfLightSideControls() {
        var scn = GetScenario();
        //test1: not controlled
        //test2: Luke here and Obi-Wan elsewhere, not Leia
        //test3: Dark Side also here
        var corridor = scn.GetLSCard("corridor");
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");
        var leia = scn.GetLSCard("leia");
        var storm = scn.GetDSCard("storm");
        var lstart = scn.GetLSStartingLocation();
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(dstart, obiwan, leia);
        int power = scn.GetPower(obiwan);
        int leias = scn.GetPower(leia);
        scn.MoveCardsToLocation(lstart, luke);
        assertEquals(3, scn.GetPower(luke)); //test1
        scn.MoveCardsToLocation(corridor, luke);
        assertEquals(3 + 2, scn.GetPower(luke)); //test2
        assertEquals(power + 2, scn.GetPower(obiwan));
        assertEquals(leias, scn.GetPower(leia));
        scn.MoveCardsToLocation(corridor, storm);
        assertEquals(3, scn.GetPower(luke)); //test3
        assertEquals(power, scn.GetPower(obiwan));
    }

    @Test
    public void DeathStarLevelSixCoreShaftCorridorLightSideNeedsTwoAbilityToControlDeathStarSitesIfDarkSideControls() {
        var scn = GetScenario();
        //test1: ability 1 is enough before Dark Side controls
        //test2: ability 1 is not enough
        //test3: ability 2 is enough
        //test4: not at a site elsewhere
        var corridor = scn.GetLSCard("corridor");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var storm = scn.GetDSCard("storm");
        var war = scn.GetDSCard("war");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveLocationToTable(war);
        scn.MoveCardsToLocation(war, trooper);
        assertTrue(Filters.controls(scn.LS).accepts(scn.game(), war)); //test1
        scn.MoveCardsToLocation(corridor, storm);
        assertFalse(Filters.controls(scn.LS).accepts(scn.game(), war)); //test2
        scn.MoveCardsToLocation(war, luke);
        assertTrue(Filters.controls(scn.LS).accepts(scn.game(), war)); //test3
        scn.MoveCardsToLSHand(luke);
        scn.MoveCardsToLocation(dstart, trooper);
        assertTrue(Filters.controls(scn.LS).accepts(scn.game(), dstart)); //test4
    }
}
