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

/** Coruscant: Galactic Senate */
public class Card_12_075_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("palpatine", "12_28"); // Senator Palpatine
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "12_75"); // Coruscant: Galactic Senate
                }},
                new HashMap<>() {{
                    put("baskol", "12_98"); // Baskol Yeesrim
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CoruscantGalacticSenateStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Coruscant: Galactic Senate", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.DARK_FORCE);
            add(Icon.EPISODE_I);
            add(Icon.INTERIOR_SITE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void CoruscantGalacticSenateCharactersPowerEqualsTheirPoliticsInBattlesHere() {
        var scn = GetScenario();
        scn.StartGame();
        var senate = scn.GetLSCard("card");
        scn.MoveLocationToTable(senate);
        var palpatine = scn.GetLSCard("palpatine");
        var baskol = scn.GetDSCard("baskol");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(senate, palpatine, scn.GetLSCard("luke"), baskol, vader);
        assertEquals(1, scn.GetPower(palpatine));
        assertEquals(6, scn.GetPower(vader));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(senate);
        scn.PassAllResponses();
        assertEquals(palpatine.getBlueprint().getPolitics(), scn.GetPower(palpatine), VirtualTableScenario.epsilon);
        assertEquals(2, scn.GetPower(baskol));
        assertEquals(0, scn.GetPower(vader));
        assertEquals(0, scn.GetPower(scn.GetLSCard("luke")));
    }
}
