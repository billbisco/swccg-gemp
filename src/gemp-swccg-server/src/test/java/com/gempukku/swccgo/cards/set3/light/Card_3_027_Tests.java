package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

public class Card_3_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("zev", "3_27");
                    put("rogue2", "3_67");
                    put("xwing", "1_147");
                    put("speeder", "3_69");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("atst", "1_194");
                    put("atst2", "1_194");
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
    public void ZevSenescaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("zev").getBlueprint();

        assertEquals("Zev Senesca", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROGUE_SQUADRON);
        }});
    }

    @Test
    public void ZevSenescaAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var zev = scn.GetLSCard("zev");
        var speeder = scn.GetLSCard("speeder");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder);
        int power = scn.GetPower(speeder);
        int maneuver = scn.GetManeuver(speeder);
        scn.BoardAsPilot(speeder, zev);
        assertEquals(power + 2, scn.GetPower(speeder));
        assertEquals(maneuver, scn.GetManeuver(speeder));
    }

    @Test
    public void ZevSenescaAddsThreeToManeuverOfRogue2() {
        var scn = GetScenario();
        var zev = scn.GetLSCard("zev");
        var rogue2 = scn.GetLSCard("rogue2");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, rogue2);
        scn.BoardAsPilot(rogue2, zev);
        assertEquals(5, scn.GetPower(rogue2));
        assertEquals(7, scn.GetManeuver(rogue2));
    }

    private boolean DrawsBattleDestinyPiloting(String vehicle) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(vehicle), scn.GetDSCard("atst"), scn.GetDSCard("atst2"));
        scn.BoardAsPilot(scn.GetLSCard(vehicle), scn.GetLSCard("zev"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToPowerSegment();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        return scn.LSDecisionAvailable("battle destiny?");
    }

    @Test
    public void ZevSenescaMayDrawOneBattleDestinyOnlyWhilePilotingRogue2() {
        assertTrue(DrawsBattleDestinyPiloting("rogue2"));
        assertFalse(DrawsBattleDestinyPiloting("speeder"));
    }
}
