package com.gempukku.swccgo.cards.set1107.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1107_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dash", "1107_2");
                    put("xwing", "1_146");
                    put("rogue1", "3_66");
                    put("rogue4", "7_154");
                    put("snowspeeder", "3_69");
                    put("luke", "1_19");
                    put("droid", "7_3");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("atat", "3_157");
                    put("vader", "1_168");
                    put("mos", "1_295");
                    put("dyer", "8_93");
                    put("grond", "1109_40");
                    put("alien", "6_103");
                }},
                40, 40,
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
    public void DashRendarStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dash").getBlueprint();

        assertEquals("Dash Rendar", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
            add(Keyword.SMUGGLER);
            add(Keyword.ROGUE_SQUADRON);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.DASH);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REFLECTIONS_II);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private void startBattleAtMosEisley(VirtualTableScenario scn, PhysicalCardImpl opposing, PhysicalCardImpl... companions) {
        var mos = scn.GetDSCard("mos");
        var rogue1 = scn.GetLSCard("rogue1");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, opposing);
        scn.MoveCardsToLocation(mos, companions);
        scn.BoardAsPilot(rogue1, scn.GetLSCard("dash"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(mos);
    }


    @Test
    public void DashRendarAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var rogue1 = scn.GetLSCard("rogue1");
        var mos = scn.GetDSCard("mos");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, rogue1);
        scn.BoardAsPilot(rogue1, dash);
        assertEquals(6, scn.GetPower(rogue1)); //3 printed
    }

    @Test
    public void DashRendarPilotingAloneDrawsOneBattleDestinyIfUnableToOtherwise() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var rogue1 = scn.GetLSCard("rogue1");
        var alien = scn.GetDSCard("alien");
        startBattleAtMosEisley(scn, alien, rogue1);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void DashRendarNotPilotingDrawsNoBattleDestiny() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var mos = scn.GetDSCard("mos");
        var alien = scn.GetDSCard("alien");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, dash, alien);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(mos);
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void DashRendarPilotingWithACompanionDrawsNoBattleDestiny() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var rogue1 = scn.GetLSCard("rogue1");
        var droid = scn.GetLSCard("droid");
        var alien = scn.GetDSCard("alien");
        startBattleAtMosEisley(scn, alien, rogue1, droid);
        assertEquals(0, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void DashRendarPilotingWithACompanionDrawsOneBattleDestinyAgainstAnImperial() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var rogue1 = scn.GetLSCard("rogue1");
        var droid = scn.GetLSCard("droid");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        startBattleAtMosEisley(scn, stormtrooper, rogue1, droid);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void DashRendarPilotingWithACompanionDrawsOneBattleDestinyAgainstAnAtAt() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var rogue1 = scn.GetLSCard("rogue1");
        var droid = scn.GetLSCard("droid");
        var atat = scn.GetDSCard("atat");
        var alien = scn.GetDSCard("alien");
        var mos = scn.GetDSCard("mos");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, rogue1, droid, atat);
        scn.BoardAsPilot(rogue1, dash);
        scn.BoardAsPilot(atat, alien);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(mos);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void DashRendarPilotingAloneDrawsNoSecondBattleDestinyWhenHeCanAlreadyDraw() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rogue1 = scn.GetLSCard("rogue1");
        var alien = scn.GetDSCard("alien");
        var mos = scn.GetDSCard("mos");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, rogue1, alien);
        scn.BoardAsPilot(rogue1, scn.GetLSCard("dash"));
        scn.MoveCardsToLocation(mos, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(mos);
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void DashRendarPilotingAloneLimitsOpponentToOneBattleDestiny() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var rogue1 = scn.GetLSCard("rogue1");
        var mos = scn.GetDSCard("mos");
        var dyer = scn.GetDSCard("dyer");
        var grond = scn.GetDSCard("grond");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, rogue1, dyer, grond, vader);
        scn.BoardAsPilot(rogue1, dash);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(mos);
        assertEquals(2, scn.GetDSBattleDestinyCount());
        assertEquals(1, scn.GetDSBattleDestinyLimit());
    }

    @Test
    public void DashRendarDoesNotLimitOpponentsBattleDestinyAtAnotherLocation() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var rogue1 = scn.GetLSCard("rogue1");
        var luke = scn.GetLSCard("luke");
        var mos = scn.GetDSCard("mos");
        var dyer = scn.GetDSCard("dyer");
        var grond = scn.GetDSCard("grond");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var otherSite = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, rogue1);
        scn.BoardAsPilot(rogue1, dash);
        scn.MoveCardsToLocation(otherSite, luke, dyer, grond, vader);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(otherSite);
        assertEquals(2, scn.GetDSBattleDestinyCount());
        assertEquals(Integer.MAX_VALUE, scn.GetDSBattleDestinyLimit());
    }

    @Test
    public void DashRendarIsMatchingPilotForUniqueRogueSpeedersOnly() {
        var scn = GetScenario();
        var dash = scn.GetLSCard("dash");
        var rogue1 = scn.GetLSCard("rogue1");
        var rogue4 = scn.GetLSCard("rogue4");
        var snowspeeder = scn.GetLSCard("snowspeeder");
        var xwing = scn.GetLSCard("xwing");
        assertTrue(scn.IsMatchingPilot(rogue1, dash));
        assertTrue(scn.IsMatchingPilot(rogue4, dash));
        assertFalse(scn.IsMatchingPilot(snowspeeder, dash));
        assertFalse(scn.IsMatchingPilot(xwing, dash));
    }
}
