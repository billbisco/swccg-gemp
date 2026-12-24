package com.gempukku.swccgo.cards.set4.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Lieutenant Commander Ardan */
public class Card_4_103_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("talz", "1_31"); // Talz
                    put("talz2", "1_31"); // Talz
                    put("trooper", "1_28"); // Rebel Trooper
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("lieutenantCommanderArdan", "4_103");
                    put("storm", "1_194"); // Stormtrooper
                    put("dalien", "6_112"); // Klaatu
                    put("kessel", "1_288"); // Kessel
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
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
    public void LieutenantCommanderArdanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lieutenantCommanderArdan").getBlueprint();
        
        assertEquals("Lieutenant Commander Ardan", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.COMMANDER);
        }});
    }

    @Test
    public void LieutenantCommanderArdanDrawsOneBattleDestinyIfNotAbleToOtherwiseAtASite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var lieutenantCommanderArdan = scn.GetDSCard("lieutenantCommanderArdan");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, lieutenantCommanderArdan, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void LieutenantCommanderArdanDoesNotDrawASecondBattleDestinyWhenAbleToDrawOne() {
        var scn = GetScenario();
        //test1: total ability of 4
        var trooper = scn.GetLSCard("trooper");
        var lieutenantCommanderArdan = scn.GetDSCard("lieutenantCommanderArdan");
        var storm = scn.GetDSCard("storm");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, lieutenantCommanderArdan, storm, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dstart);
        assertEquals(1, scn.GetDSBattleDestinyCount()); //test1
    }

    private float GetImmunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void LieutenantCommanderArdanIsImmuneToAttritionLessThanNumberOfOpponentsAliensPresent() {
        var scn = GetScenario();
        //test1: not your own alien, not a Rebel
        //test2: two aliens
        var talz = scn.GetLSCard("talz");
        var talz2 = scn.GetLSCard("talz2");
        var trooper = scn.GetLSCard("trooper");
        var lieutenantCommanderArdan = scn.GetDSCard("lieutenantCommanderArdan");
        var dalien = scn.GetDSCard("dalien");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dstart, lieutenantCommanderArdan, dalien, trooper, talz);
        assertEquals(1, GetImmunity(scn, lieutenantCommanderArdan), scn.epsilon); //test1
        scn.MoveCardsToLocation(dstart, talz2);
        assertEquals(2, GetImmunity(scn, lieutenantCommanderArdan), scn.epsilon); //test2
    }
}
