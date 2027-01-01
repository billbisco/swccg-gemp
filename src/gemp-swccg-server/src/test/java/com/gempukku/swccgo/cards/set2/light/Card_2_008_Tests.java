package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_2_008_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_8");
                    put("trooper", "1_28");
                    put("hut", "3_58");
                    put("xwing", "1_144");
                }},
                new HashMap<>() {{
                    put("trevagg", "1_176");
                    put("stormtrooper", "1_194");
                    put("system", "1_282");
                }},
                15, 15,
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
    public void GaroufLafoeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertTrue(card.hasPowerAttribute());
        assertEquals(1, card.getPower(), scn.epsilon);
        assertTrue(card.hasAbilityAttribute());
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertTrue(card.hasLandspeedAttribute());
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertTrue(card.hasForfeitAttribute());
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.A_NEW_HOPE);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void GaroufLafoeAddsOneToForfeitOfYourCharactersAtSameTatooineSite() {
        var scn = GetScenario();
        //test1: himself and a trooper are +1
        //test2: opponent's is not changed
        //test3: a tax collector there suspends it
        var garouf = scn.GetLSCard("card");
        var trooper = scn.GetLSCard("trooper");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var trevagg = scn.GetDSCard("trevagg");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), trooper);
        int plain = scn.GetForfeit(trooper);
        int plainOpponent = scn.GetForfeit(stormtrooper);
        scn.MoveCardsToLocation(site, garouf, trooper, stormtrooper);
        assertEquals(3, scn.GetForfeit(garouf)); //test1
        assertEquals(plain + 1, scn.GetForfeit(trooper)); //test1
        assertEquals(plainOpponent, scn.GetForfeit(stormtrooper)); //test2
        scn.MoveCardsToLocation(site, trevagg);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(plain, scn.GetForfeit(trooper)); //test3
    }

    @Test
    public void GaroufLafoeSubtractsOneFromForfeitOfOpponentsCharactersAtSameHothSite() {
        var scn = GetScenario();
        //test1: opponent's is -1, yours unchanged
        var garouf = scn.GetLSCard("card");
        var trooper = scn.GetLSCard("trooper");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var corridor = scn.GetLSCard("hut");

        scn.StartGame();
        scn.MoveLocationToTable(corridor);
        scn.MoveCardsToLocation(corridor, trooper, stormtrooper);
        int plain = scn.GetForfeit(trooper);
        int plainOpponent = scn.GetForfeit(stormtrooper);
        scn.MoveCardsToLocation(corridor, garouf);
        assertEquals(plain, scn.GetForfeit(trooper)); //test1
        assertEquals(plainOpponent - 1, scn.GetForfeit(stormtrooper));
    }

    @Test
    public void GaroufLafoeAddsOneToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var red1 = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), red1);
        scn.BoardAsPilot(red1, scn.GetLSCard("card"));
        assertEquals(4, scn.GetPower(red1));
    }
}
