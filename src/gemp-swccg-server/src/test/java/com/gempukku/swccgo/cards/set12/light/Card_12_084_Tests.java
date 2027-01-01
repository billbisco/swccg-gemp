package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Tatooine */
public class Card_12_084_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tatooine", "12_84");
                    put("kessel", "1_126"); // Kessel
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("control", "12_185"); // Trade Federation Droid Control Ship
                    put("ind", "10_49"); // Stinger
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
    public void TatooineCoruscantStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tatooine").getBlueprint();
        
        assertEquals("Tatooine", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(7, card.getParsec());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** The Force an X-wing uses to move by hyperspeed from one system to the other. */
    private int GetMoveCost(boolean fromTatooine) {
        var scn = GetScenario();
        var tatooine = scn.GetLSCard("tatooine");
        var kessel = scn.GetLSCard("kessel");
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(fromTatooine ? tatooine : kessel, xwing);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(xwing, "hyperspeed");
        scn.LSChooseCard(fromTatooine ? kessel : tatooine);
        scn.PassAllResponses();
        assertAtLocation(fromTatooine ? kessel : tatooine, xwing);
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void TatooineCoruscantLightSideMovementFromHereUsingHyperspeedRequiresOneLessForce() {
        var scn = GetScenario();
        assertEquals(0, GetMoveCost(true));
        assertEquals(1, GetMoveCost(false));
    }

    private int GetDarkSideLimit(String companion) {
        var scn = GetScenario();
        var tatooine = scn.GetLSCard("tatooine");
        var xwing = scn.GetLSCard("xwing");
        var destroyer = scn.GetDSCard("destroyer");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, destroyer, xwing);
        if (companion != null) {
            scn.MoveCardsToLocation(tatooine, scn.GetDSCard(companion));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(tatooine);
        assertTrue(scn.GetBattleDestinyLimit(scn.LS) > 1);
        return scn.GetDSBattleDestinyLimit();
    }

    @Test
    public void TatooineCoruscantDarkSideMayNotDrawMoreThanOneBattleDestinyWithoutATradeFederationOrIndependentStarshipHere() {
        var scn = GetScenario();
        assertEquals(1, GetDarkSideLimit(null));
        assertTrue(GetDarkSideLimit("control") > 1);
        assertTrue(GetDarkSideLimit("ind") > 1);
    }
}
