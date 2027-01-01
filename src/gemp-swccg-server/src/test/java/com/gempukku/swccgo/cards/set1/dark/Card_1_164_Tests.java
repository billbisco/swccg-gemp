package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1_164_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("biggs", "1_3");
                    put("falcon", "1_143");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("motti", "1_164");
                    put("destroyer", "1_302");
                    put("fighter", "1_303");
                    put("fighter2", "1_304");
                    put("tatooine", "1_289");
                    put("yavin", "1_296");
                }},
                20,
                20,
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
    public void AdmiralMottiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("motti").getBlueprint();

        assertEquals("Admiral Motti", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.ADMIRAL);
            add(Keyword.COMMANDER);
        }});
        assertTrue(card.hasPersona(Persona.MOTTI));
    }

    private int DeployCostOfMotti(int imperialStarships) {
        var scn = GetScenario();
        var tatooine = scn.GetDSCard("tatooine");
        var motti = scn.GetDSCard("motti");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        if (imperialStarships > 0) {
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard("fighter"));
        }
        if (imperialStarships > 1) {
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard("fighter2"));
        }
        scn.MoveCardsToLocation(tatooine, scn.GetLSCard("xwing"));
        scn.MoveCardsToDSHand(motti);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(5);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(motti, scn.GetDSStartingLocation());
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void AdmiralMottiDeploysMinusTwoIfAtLeastTwoImperialStarshipsOnTable() {
        assertEquals(3, DeployCostOfMotti(1));
        assertEquals(1, DeployCostOfMotti(2));
    }

    @Test
    public void AdmiralMottiAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var motti = scn.GetDSCard("motti");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer);
        assertEquals(8, scn.GetPower(destroyer));
        scn.BoardAsPilot(destroyer, motti);
        assertEquals(10, scn.GetPower(destroyer));
    }

    @Test
    public void AdmiralMottiSubtractsOneFromForfeitOfRebelPilotsAtSameSystem() {
        var scn = GetScenario();
        var biggs = scn.GetLSCard("biggs");
        var falcon = scn.GetLSCard("falcon");
        var leia = scn.GetLSCard("leia");
        var motti = scn.GetDSCard("motti");
        var destroyer = scn.GetDSCard("destroyer");
        var tatooine = scn.GetDSCard("tatooine");
        var yavin = scn.GetDSCard("yavin");

        //test1: Rebel pilot at same system; test2: at another system; test3: Rebel who is not a pilot
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLocation(tatooine, destroyer, falcon);
        scn.BoardAsPilot(destroyer, motti);
        scn.BoardAsPilot(falcon, biggs);
        scn.BoardAsPassenger(falcon, leia);
        assertEquals(4, scn.GetForfeit(biggs)); //test1
        assertEquals(6, scn.GetForfeit(leia)); //test3
        scn.MoveCardsToLocation(yavin, falcon);
        assertEquals(5, scn.GetForfeit(biggs)); //test2
    }
}
