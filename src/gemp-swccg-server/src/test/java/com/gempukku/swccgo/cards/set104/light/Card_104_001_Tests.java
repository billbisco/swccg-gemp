package com.gempukku.swccgo.cards.set104.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_104_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "104_1");
                    put("perimeter", "3_56");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("veers", "3_87");
                    put("bib", "6_98");
                    put("jawa1", "1_182");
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
    public void ChewieStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("chewie").getBlueprint();

        assertEquals("Chewie", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ESB_INTRO_TWO_PLAYER, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.WOOKIEE, card.getSpecies());
        assertTrue(card.hasPersona(Persona.CHEWIE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.PILOT);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The opposing characters are at Marketplace; Light Side has Chewie in hand and 5 Force. */
    private void Setup(VirtualTableScenario scn, PhysicalCardImpl... opponents) {
        var chewie = scn.GetLSCard("chewie");
        var perimeter = scn.GetLSCard("perimeter");
        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), opponents);
        scn.MoveCardsToLSHand(chewie);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
    }

    @Test
    public void ChewieDeploysOnlyOnHoth() {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");
        var perimeter = scn.GetLSCard("perimeter");
        //test1: with two unique characters of the opponent (and two others) on table
        Setup(scn, scn.GetDSCard("vader"), scn.GetDSCard("bib"), scn.GetDSCard("jawa1"), scn.GetDSCard("stormtrooper"));
        scn.LSDeployCard(chewie); //test1
        assertTrue(scn.LSHasCardChoiceAvailable(perimeter));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
    }

    @Test
    public void ChewieMayNotDeployWithThreeOfOpponentsUniqueCharactersOnTable() {
        var scn = GetScenario();
        var chewie = scn.GetLSCard("chewie");

        Setup(scn, scn.GetDSCard("vader"), scn.GetDSCard("bib"), scn.GetDSCard("veers"));
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSDeployAvailable(chewie));
    }
}
