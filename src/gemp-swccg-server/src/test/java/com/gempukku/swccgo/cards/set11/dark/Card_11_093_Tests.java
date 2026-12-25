package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_11_093_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("card", "11_93");
                    put("evazan", "1_172");
                    put("reegesk", "2_102");
                    put("trooper", "1_194");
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
    public void MosEspaDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetIconCount(scn.GetDSCard("card"), Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetDSCard("card"), Icon.LIGHT_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void MosEspaDarkAddsOneToPowerAndForfeitOfYourSmugglersAndThievesHere() {
        var scn = GetScenario();
        //test1: Dr. Evazan (smuggler) and Reegesk (thief)
        //test2: not a stormtrooper or the opponent's smuggler
        //test3: not elsewhere
        var espa = scn.GetDSCard("card");
        var evazan = scn.GetDSCard("evazan");
        var reegesk = scn.GetDSCard("reegesk");
        var trooper = scn.GetDSCard("trooper");
        var han = scn.GetLSCard("han");
        scn.StartGame();
        scn.MoveLocationToTable(espa);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), evazan, reegesk);
        assertEquals(1, scn.GetPower(evazan)); //test3
        assertEquals(3, scn.GetForfeit(evazan));
        assertEquals(1, scn.GetPower(reegesk));
        scn.MoveCardsToLocation(espa, evazan, reegesk, trooper, han);
        assertEquals(2, scn.GetPower(evazan)); //test1
        assertEquals(4, scn.GetForfeit(evazan));
        assertEquals(2, scn.GetPower(reegesk));
        assertEquals(4, scn.GetForfeit(reegesk));
        assertEquals(1, scn.GetPower(trooper)); //test2
        assertEquals(3, scn.GetPower(han));
    }

    private int LightSideDrainWith(VirtualTableScenario scn, PhysicalCardImpl character) {
        var espa = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveLocationToTable(espa);
        scn.MoveCardsToLocation(espa, character);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(espa);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void MosEspaDarkMakesOpponentsForceDrainOneLessUnlessItsSmugglerOrThiefHere() {
        //test1: Luke: 2 icons - 1
        //test2: Han, a smuggler: 2
        var scn = GetScenario();
        assertEquals(1, LightSideDrainWith(scn, scn.GetLSCard("luke"))); //test1
        var scn2 = GetScenario();
        assertEquals(2, LightSideDrainWith(scn2, scn2.GetLSCard("han"))); //test2
    }
}
