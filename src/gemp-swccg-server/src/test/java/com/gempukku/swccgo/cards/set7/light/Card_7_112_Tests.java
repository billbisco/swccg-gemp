package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Cloud City: Core Tunnel */
public class Card_7_112_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("talz", "1_31"); // Talz
                    put("luke", "1_19"); // Luke Skywalker
                    put("lobot", "5_6"); // Lobot
                    put("card", "7_112"); // Cloud City: Core Tunnel
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                    put("lando", "5_99"); // Lando Calrissian
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CloudCityCoreTunnelStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Cloud City: Core Tunnel", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.MOBILE);
            add(Icon.SCOMP_LINK);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CLOUD_CITY_LOCATION);
        }});
    }

    private VirtualTableScenario GetTunnel() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void CloudCityCoreTunnelAliensHereAreForfeitMinusOneForDarkAndPowerPlusOneForLight() {
        var scn = GetTunnel();
        var elsewhere = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(elsewhere, scn.GetDSCard("boba"), scn.GetDSCard("trooper"), scn.GetLSCard("talz"), scn.GetLSCard("luke"));
        int boba = scn.GetForfeit(scn.GetDSCard("boba")), bobaPower = scn.GetPower(scn.GetDSCard("boba"));
        int talz = scn.GetPower(scn.GetLSCard("talz")), talzForfeit = scn.GetForfeit(scn.GetLSCard("talz"));
        int trooper = scn.GetForfeit(scn.GetDSCard("trooper")), luke = scn.GetPower(scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("boba"), scn.GetDSCard("trooper"), scn.GetLSCard("talz"), scn.GetLSCard("luke"));
        assertEquals(boba - 1, scn.GetForfeit(scn.GetDSCard("boba")));
        assertEquals(bobaPower, scn.GetPower(scn.GetDSCard("boba")));
        assertEquals(talz + 1, scn.GetPower(scn.GetLSCard("talz")));
        assertEquals(talzForfeit, scn.GetForfeit(scn.GetLSCard("talz")));
        assertEquals(trooper, scn.GetForfeit(scn.GetDSCard("trooper")));
        assertEquals(luke, scn.GetPower(scn.GetLSCard("luke")));
    }

    @Test
    public void CloudCityCoreTunnelYourLandoOrYourLobotAddsOneToYourForceDrain() {
        var scn = GetTunnel();
        var tunnel = scn.GetLSCard("card");
        var querying = scn.game().getModifiersQuerying();
        float dark = querying.getForceDrainAmount(scn.gameState(), tunnel, scn.DS), light = querying.getForceDrainAmount(scn.gameState(), tunnel, scn.LS);
        scn.MoveCardsToLocation(tunnel, scn.GetDSCard("lando"));
        assertEquals(dark + 1, querying.getForceDrainAmount(scn.gameState(), tunnel, scn.DS), VirtualTableScenario.epsilon);
        assertEquals(light, querying.getForceDrainAmount(scn.gameState(), tunnel, scn.LS), VirtualTableScenario.epsilon);
        scn.MoveCardsToLocation(tunnel, scn.GetLSCard("lobot"));
        assertEquals(light + 1, querying.getForceDrainAmount(scn.gameState(), tunnel, scn.LS), VirtualTableScenario.epsilon);
    }
}
