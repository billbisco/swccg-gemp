package com.gempukku.swccgo.cards.set12.dark;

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

public class Card_12_171_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gungan", "12_7");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("swamp", "12_171");
                    put("droid", "12_118");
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
    public void NabooSwampStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("swamp").getBlueprint();

        assertEquals("Naboo: Swamp", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("swamp")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("swamp")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SWAMP);
        }});
    }

    private int Drain(boolean dark, String character) {
        var scn = GetScenario();
        var swamp = scn.GetDSCard("swamp");
        scn.StartGame();
        scn.MoveLocationToTable(swamp);
        scn.MoveCardsToLocation(swamp, dark ? scn.GetDSCard(character) : scn.GetLSCard(character));
        if (dark) {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSForceDrainAt(swamp);
        }
        else {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(swamp);
        }
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void NabooSwampAddsOneToDarkSideForceDrainWithBattleDroidPresent() {
        assertEquals(2, Drain(true, "droid"));
        assertEquals(1, Drain(true, "stormtrooper"));
    }

    @Test
    public void NabooSwampAddsOneToLightSideForceDrainWithGunganPresent() {
        assertEquals(2, Drain(false, "gungan"));
        assertEquals(1, Drain(false, "trooper"));
    }
}
