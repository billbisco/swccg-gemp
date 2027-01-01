package com.gempukku.swccgo.cards.set12.dark;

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

public class Card_12_164_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("bridge", "12_164");
                    put("gunray", "12_112");
                    put("vader", "1_168");
                    put("droid", "14_80");
                    put("medical", "5_97");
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
    public void BlockadeFlagshipBridgeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bridge").getBlueprint();

        assertEquals("Blockade Flagship: Bridge", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.STARSHIP_SITE);
            add(Icon.MOBILE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void BlockadeFlagshipBridgeForceIconsAreCorrect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bridge"));
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetDSCard("bridge")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("bridge")));
    }

    @Test
    public void BlockadeFlagshipBridgeAddsPowerToPresenceDroidsWhileControlledWithNeimoidianLeader() {
        //test1: controlled with Nute Gunray
        //test2: controlled without him
        //test3: contested
        for (int i = 1; i <= 3; ++i) {
            var scn = GetScenario();
            var bridge = scn.GetDSCard("bridge");
            scn.StartGame();
            scn.MoveLocationToTable(bridge);
            scn.MoveCardsToLocation(bridge, scn.GetDSCard(i == 2 ? "vader" : "gunray"));
            if (i == 3)
                scn.MoveCardsToLocation(bridge, scn.GetLSCard("luke"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"), scn.GetDSCard("medical"));
            var query = scn.game().getModifiersQuerying();
            assertEquals(i == 1 ? 3 : 2, query.getPower(scn.gameState(), scn.GetDSCard("droid")), scn.epsilon);
            assertEquals(1, query.getPower(scn.gameState(), scn.GetDSCard("medical")), scn.epsilon);
        }
    }

    @Test
    public void BlockadeFlagshipBridgeReducesLightSideForceDrainUnlessJediHere() {
        for (String rebel : new String[]{"luke", "obi"}) {
            var scn = GetScenario();
            var bridge = scn.GetDSCard("bridge");
            scn.StartGame();
            scn.MoveLocationToTable(bridge);
            scn.MoveCardsToLocation(bridge, scn.GetLSCard(rebel));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.LSForceDrainAt(bridge);
            scn.PassForceDrainStartResponses();
            assertEquals(rebel.equals("obi") ? 2 : 1, scn.GetForceDrainTotal());
        }
    }
}
