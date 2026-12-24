package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_112_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tunnel", "7_112");
                    put("jawa", "1_12");
                    put("rebel", "1_28");
                    put("lando", "5_5");
                    put("lobot", "5_6");
                }},
                new HashMap<>() {{
                    put("ugnaught", "5_105");
                    put("jawa2", "1_182");
                    put("trooper", "1_194");
                    put("lando", "5_99");
                    put("lobot", "7_187");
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
    public void CoreTunnelStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tunnel").getBlueprint();

        assertEquals("Cloud City: Core Tunnel", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertArrayEquals(new int[]{1, 1}, new int[]{card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    @Test
    public void CoreTunnelYourAliensArePowerPlusOneForLightAndForfeitMinusOneForDark() {
        var scn = GetScenario();
        //test1: Light Side's alien is power +1, Dark Side's is not
        //test2: Dark Side's alien is forfeit -1, Light Side's is not
        //test3: nothing for other characters or elsewhere
        var tunnel = scn.GetLSCard("tunnel");
        scn.StartGame();
        scn.MoveLocationToTable(tunnel);
        scn.MoveCardsToLocation(tunnel, scn.GetLSCard("jawa"), scn.GetLSCard("rebel"), scn.GetDSCard("ugnaught"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("jawa2"));
        assertEquals(1 + 1, scn.GetPower(scn.GetLSCard("jawa"))); //test1
        assertEquals(1, scn.GetPower(scn.GetDSCard("ugnaught")));
        assertEquals(2 - 1, scn.GetForfeit(scn.GetDSCard("ugnaught"))); //test2
        assertEquals(1, scn.GetForfeit(scn.GetLSCard("jawa")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("rebel"))); //test3
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper")));
        assertEquals(1, scn.GetForfeit(scn.GetDSCard("jawa2")));
    }

    private int LSDrains(String... names) {
        var scn = GetScenario();
        var tunnel = scn.GetLSCard("tunnel");
        scn.StartGame();
        scn.MoveLocationToTable(tunnel);
        for (String name : names)
        scn.MoveCardsToLocation(tunnel, scn.GetLSCard(name));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(tunnel);
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    private int DSDrains(String... names) {
        var scn = GetScenario();
        var tunnel = scn.GetLSCard("tunnel");
        scn.StartGame();
        scn.MoveLocationToTable(tunnel);
        for (String name : names)
        scn.MoveCardsToLocation(tunnel, scn.GetDSCard(name));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(tunnel);
        scn.PassAllResponsesUntil("Choose Force to lose");
        return scn.GetForceDrainTotal();
    }

    @Test
    public void CoreTunnelAddsOneToForceDrainOnlyOnceWithYourLandoOrYourLobot() {
        //test1: Light Side; test2: Dark Side
        assertEquals(1, LSDrains("rebel")); //test1
        assertEquals(1 + 1, LSDrains("lando"));
        assertEquals(1 + 1, LSDrains("rebel", "lobot"));
        assertEquals(1 + 1, LSDrains("lando", "lobot"));
        assertEquals(1, DSDrains("trooper")); //test2
        assertEquals(1 + 1, DSDrains("lando"));
        assertEquals(1 + 1, DSDrains("lobot", "trooper"));
    }
}
