package com.gempukku.swccgo.cards.set102.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_102_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("motti", "102_10");
                    put("vsd", "2_155");
                    put("tatooine", "1_289");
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
    public void MottiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("motti").getBlueprint();

        assertEquals("Motti", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JEDI_PACK, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasPersona(Persona.MOTTI));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.PILOT);
            add(Icon.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
        }});
        assertNull(card.getGameText());
    }

    @Test
    public void MottiPilotsStarshipWithoutAddingPower() {
        var scn = GetScenario();
        var motti = scn.GetDSCard("motti");
        var vsd = scn.GetDSCard("vsd");
        var tatooine = scn.GetDSCard("tatooine");
        //test1: a pilot, but no game text that adds power
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, vsd);
        scn.BoardAsPilot(vsd, motti);
        assertTrue(scn.IsAboardAsPilot(vsd, motti));
        assertEquals(6, scn.GetPower(vsd)); //test1
    }

    @Test
    public void MottiDeploysForFourForce() {
        var scn = GetScenario();
        var motti = scn.GetDSCard("motti");

        scn.StartGame();
        scn.MoveCardsToDSHand(motti);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(motti, scn.GetDSStartingLocation());
        assertAtLocation(scn.GetDSStartingLocation(), motti);
        assertEquals(4, force - scn.GetDSForcePileCount());
    }
}
