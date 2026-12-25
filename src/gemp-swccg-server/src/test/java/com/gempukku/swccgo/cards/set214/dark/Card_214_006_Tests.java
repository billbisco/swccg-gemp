package com.gempukku.swccgo.cards.set214.dark;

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

public class Card_214_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("falcon", "206_8");
                    put("poe", "204_8");
                    put("pilot", "1_27");
                    put("mirax", "10_12");
                }},
                new HashMap<>() {{
                    put("kijimi", "214_6");
                    put("devastator", "1_301");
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
    public void KijimiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("kijimi").getBlueprint();

        assertEquals("Kijimi", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_14, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("kijimi")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("kijimi")));
        assertEquals(6, card.getParsec(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_14);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Whether the character may deploy to Kijimi as a 'react' when Dark Side initiates a battle there. */
    private boolean MayReact(String name) {
        var scn = GetScenario();
        var kijimi = scn.GetDSCard("kijimi");
        var tie = scn.GetDSCard("tie");
        var xwing = scn.GetLSCard("xwing");
        var falcon = scn.GetLSCard("falcon");
        scn.StartGame();
        scn.MoveLocationToTable(kijimi);
        scn.MoveCardsToLocation(kijimi, tie, xwing, falcon);
        scn.MoveCardsToLSHand(scn.GetLSCard(name));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(kijimi);
        scn.PassForceUseResponses();
        scn.DSPass();
        return scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("react");
    }

    @Test
    public void KijimiPoeAndLightSideSmugglersMayDeployHereAsReact() {
        assertTrue(MayReact("poe"));
        assertTrue(MayReact("mirax"));
        assertFalse(MayReact("pilot"));
    }

    /** Whether Devastator (hyperspeed 3) may move from Kijimi to Tibrin, 4 parsecs away. */
    private boolean MayMoveFourParsecs(boolean controlled) {
        var scn = GetScenario();
        var kijimi = scn.GetDSCard("kijimi");
        var devastator = scn.GetDSCard("devastator");
        var xwing = scn.GetLSCard("xwing");
        var tibrin = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(kijimi);
        scn.MoveCardsToLocation(kijimi, devastator);
        if (!controlled) scn.MoveCardsToLocation(kijimi, xwing);
        scn.SkipToPhase(Phase.MOVE);
        scn.DSUseCardAction(devastator, "Move");
        return scn.DSHasCardChoiceAvailable(tibrin);
    }

    @Test
    public void KijimiAddsOneToHyperspeedOfDarkSideStarshipsMovingFromHereWhenControlling() {
        assertTrue(MayMoveFourParsecs(true));
        assertFalse(MayMoveFourParsecs(false));
    }
}
