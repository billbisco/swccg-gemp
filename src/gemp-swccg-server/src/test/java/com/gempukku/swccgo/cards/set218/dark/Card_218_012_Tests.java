package com.gempukku.swccgo.cards.set218.dark;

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
import static org.junit.Assert.assertTrue;

public class Card_218_012_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("malastare", "218_12");
                    put("arena", "11_94");
                    put("tie", "1_304");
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
    public void MalastareStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("malastare").getBlueprint();

        assertEquals("Malastare", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_18, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("malastare")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("malastare")));
        assertTrue(card.hasVirtualSuffix());
        assertEquals(3, card.getParsec(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_18);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private int Drain(boolean dark, String atArena) {
        var scn = GetScenario();
        var malastare = scn.GetDSCard("malastare");
        var arena = scn.GetDSCard("arena");
        scn.StartGame();
        scn.MoveLocationToTable(malastare);
        scn.MoveLocationToTable(arena);
        scn.MoveCardsToLocation(malastare, dark ? scn.GetDSCard("tie") : scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(arena, atArena.equals("trooper") ? scn.GetLSCard(atArena) : scn.GetDSCard(atArena));
        if (dark) {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSForceDrainAt(malastare);
        }
        else {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(malastare);
        }
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void MalastareAddsOneToDarkSideForceDrainWhenControllingPodraceArena() {
        assertEquals(2, Drain(true, "stormtrooper"));
        assertEquals(1, Drain(true, "trooper"));
    }

    @Test
    public void MalastareSubtractsOneFromLightSideForceDrainWhenOpponentControlsPodraceArena() {
        assertEquals(1, Drain(false, "stormtrooper"));
        assertEquals(2, Drain(false, "trooper"));
    }
}
