package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_210_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("anakin", "15_2");
                    put("amidala", "14_25");
                }},
                new HashMap<>() {{
                    put("mustafar", "210_39");
                    put("vader", "1_168");
                    put("shuttle", "221_1");
                    put("castle", "209_50");
                    put("trooper", "1_194");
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
    public void MustafarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mustafar").getBlueprint();

        assertEquals("Mustafar", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getParsec());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_10);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(2, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void MustafarGainsOneIconOnEachSideWhileAnakinOrVaderHere() {
        var scn = GetScenario();
        var mustafar = scn.GetDSCard("mustafar");
        var vader = scn.GetDSCard("vader");
        var shuttle = scn.GetDSCard("shuttle");

        scn.StartGame();
        scn.MoveLocationToTable(mustafar);
        scn.MoveCardsToLocation(mustafar, shuttle);
        assertEquals(2, scn.GetIconCount(mustafar, Icon.DARK_FORCE));
        assertEquals(1, scn.GetIconCount(mustafar, Icon.LIGHT_FORCE));
        scn.BoardAsPilot(shuttle, vader);
        assertEquals(3, scn.GetIconCount(mustafar, Icon.DARK_FORCE));
        assertEquals(2, scn.GetIconCount(mustafar, Icon.LIGHT_FORCE));
    }

    private int LightSideDrain(boolean vaderOnTable, boolean amidalaAtMustafar) {
        var scn = GetScenario();
        var mustafar = scn.GetDSCard("mustafar");
        var castle = scn.GetDSCard("castle");
        scn.StartGame();
        scn.MoveLocationToTable(mustafar);
        scn.MoveLocationToTable(castle);
        scn.MoveCardsToLocation(mustafar, scn.GetLSCard("xwing"));
        if (vaderOnTable) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        }
        if (amidalaAtMustafar) {
            scn.MoveCardsToLocation(castle, scn.GetLSCard("amidala"));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(mustafar);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void MustafarLightSideForceDrainMinusOneIfVaderOnTableUnlessAmidalaAtMustafarLocation() {
        //test1: Vader not on table; test2: Vader on table; test3: Amidala at Mustafar
        assertEquals(2, LightSideDrain(false, false)); //test1
        assertEquals(1, LightSideDrain(true, false)); //test2
        assertEquals(2, LightSideDrain(true, true)); //test3
    }
}
