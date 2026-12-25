package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

/** Colonel Jendon */
public class Card_9_105_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "9_105"); // Colonel Jendon
                    put("onyx", "9_160"); // Onyx 1
                    put("tie", "4_172"); // TIE Avenger
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ColonelJendonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Colonel Jendon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ONYX_SQUADRON);
        }});
        assertTrue(card.hasPersona(Persona.JENDON));
    }

    @Test
    public void ColonelJendonPilotingOnyxOneAddsThreeToPowerOneToManeuverAndDrawsBattleDestiny() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var onyx = scn.GetDSCard("onyx");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, onyx, xwing);
        scn.BoardAsPilot(onyx, card);
        assertEquals(3 + 3, scn.GetPower(onyx));
        assertEquals(4 + 1, scn.GetManeuver(onyx));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void ColonelJendonPilotingAnotherStarfighterAddsPowerAndManeuverButDrawsNoBattleDestiny() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, tie, xwing);
        scn.BoardAsPilot(tie, card);
        assertEquals(2 + 3, scn.GetPower(tie));
        assertEquals(4 + 1, scn.GetManeuver(tie));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(0, scn.GetDSBattleDestinyCount());
    }
}
