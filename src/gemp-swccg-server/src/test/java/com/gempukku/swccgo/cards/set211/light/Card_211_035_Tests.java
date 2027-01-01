package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

public class Card_211_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tallie", "211_35");
                    put("red6", "2_72");
                    put("rey", "204_9");
                    put("pilot", "1_27");
                    put("security", "12_47");
                    put("ric", "12_24");
                }},
                new HashMap<>() {{
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TallieLintraInBlue1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tallie").getBlueprint();

        assertEquals("Tallie Lintra In Blue 1", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_11);
            add(Icon.STARSHIP);
            add(Icon.RESISTANCE);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLUE_SQUADRON);
        }});
    }

    /** Whether Tallie may move as a 'react' to a battle at a starship piloted by the given character. */
    private boolean MayReactTo(String name) {
        var scn = GetScenario();
        var tallie = scn.GetLSCard("tallie");
        var red6 = scn.GetLSCard("red6");
        var tie = scn.GetDSCard("tie");
        var system = scn.GetDSStartingLocation();
        var tibrin = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, red6, tie);
        scn.BoardAsPilot(red6, scn.GetLSCard(name));
        scn.MoveCardsToLocation(tibrin, tallie);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassForceUseResponses();
        scn.DSPass();
        return scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(tallie);
    }

    @Test
    public void TallieLintraInBlue1MayMoveAsReactToOwnEpisodeVIICharacterOnly() {
        assertTrue(MayReactTo("rey"));
        assertFalse(MayReactTo("pilot"));
    }

    @Test
    public void TallieLintraInBlue1CharactersHereMayNotHaveForfeitIncreasedAbovePrinted() {
        var scn = GetScenario();
        var tallie = scn.GetLSCard("tallie");
        var red6 = scn.GetLSCard("red6");
        var security = scn.GetLSCard("security");
        var ric = scn.GetLSCard("ric");
        var system = scn.GetDSStartingLocation();
        var elsewhere = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(security);
        scn.MoveCardsToLocation(system, red6);
        scn.BoardAsPilot(red6, ric);
        scn.MoveCardsToLocation(elsewhere, tallie);
        assertEquals(8, scn.GetForfeit(ric));
        scn.MoveCardsToLocation(system, tallie);
        assertEquals(6, scn.GetForfeit(ric));
    }
}
