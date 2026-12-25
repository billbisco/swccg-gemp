package com.gempukku.swccgo.cards.set12.light;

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

/** Coruscant */
public class Card_12_073_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ship", "1_146"); // X-wing
                    put("ship2", "1_146"); // X-wing
                    put("pship", "1_3"); // Biggs Darklighter
                    put("pship2", "1_11"); // Han Solo
                    put("luke", "1_19"); // Luke Skywalker
                    put("site", "12_74"); // Coruscant: Docking Bay
                    put("card", "12_73"); // Coruscant
                }},
                new HashMap<>() {{
                    put("ship", "1_304"); // TIE Fighter
                    put("ship2", "1_304"); // TIE Fighter
                    put("pship", "1_180"); // Imperial Pilot
                    put("pship2", "1_180"); // Imperial Pilot
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CoruscantStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Coruscant", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_I);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    /** The player's total power in a battle at the related site, with two starships at the system or somewhere else. */
    private float GetPowerAtTheSite(boolean dark, boolean atTheSystem, boolean opponentToo) {
        var scn = GetScenario();
        scn.StartGame();
        var system = scn.GetLSCard("card");
        var site = scn.GetLSCard("site");
        scn.MoveLocationToTable(system);
        scn.MoveLocationToTable(site);
        var place = atTheSystem ? system : scn.GetDSStartingLocation();
        for (String name : new String[]{"ship", "ship2"}) {
            var ship = dark ? scn.GetDSCard(name) : scn.GetLSCard(name);
            scn.MoveCardsToLocation(place, ship);
            scn.BoardAsPilot(ship, dark ? scn.GetDSCard("p" + name) : scn.GetLSCard("p" + name));
        }
        if (opponentToo) {
            var other = dark ? scn.GetLSCard("ship") : scn.GetDSCard("ship");
            scn.MoveCardsToLocation(system, other);
            scn.BoardAsPilot(other, dark ? scn.GetLSCard("pship") : scn.GetDSCard("pship"));
        }
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return dark ? scn.GetDSTotalPower() : scn.GetLSTotalPower();
    }

    @Test
    public void CoruscantAddsOneToTotalPowerForEachOfYourStarshipsIfYouControl() {
        for (boolean dark : new boolean[]{true, false}) {
            float without = GetPowerAtTheSite(dark, false, false);
            assertEquals(without + 2, GetPowerAtTheSite(dark, true, false), VirtualTableScenario.epsilon);
            // Not in control
            assertEquals(without, GetPowerAtTheSite(dark, true, true), VirtualTableScenario.epsilon);
        }
    }
}
