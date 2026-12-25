package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Tatooine: Cantina */
public class Card_1_128_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("talz", "1_31"); // Talz
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "1_128"); // Tatooine: Cantina
                }},
                new HashMap<>() {{
                    put("boba", "5_91"); // Boba Fett
                    put("tusken", "1_196"); // Tusken Raider
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TatooineCantinaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Tatooine: Cantina", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void TatooineCantinaChangesPowerOfLightAliensAndForfeitOfDarkAliensExceptTuskenRaiders() {
        var scn = GetScenario();
        scn.StartGame();
        var cantina = scn.GetLSCard("card");
        scn.MoveLocationToTable(cantina);
        var talz = scn.GetLSCard("talz");
        var luke = scn.GetLSCard("luke");
        var boba = scn.GetDSCard("boba");
        var tusken = scn.GetDSCard("tusken");
        var all = new PhysicalCardImpl[]{talz, luke, boba, tusken};
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), all);
        int[] power = new int[4], forfeit = new int[4];
        for (int i = 0; i < 4; ++i) {
            power[i] = scn.GetPower(all[i]);
            forfeit[i] = scn.GetForfeit(all[i]);
        }
        scn.MoveCardsToLocation(cantina, all);
        assertEquals(power[0] + 1, scn.GetPower(talz));
        assertEquals(forfeit[0] + 0, scn.GetForfeit(talz));
        assertEquals(power[1], scn.GetPower(luke));
        assertEquals(forfeit[1], scn.GetForfeit(luke));
        assertEquals(power[2] + 0, scn.GetPower(boba));
        assertEquals(forfeit[2] + 1, scn.GetForfeit(boba));
        assertEquals(power[3], scn.GetPower(tusken));
        assertEquals(forfeit[3], scn.GetForfeit(tusken));
    }
}
