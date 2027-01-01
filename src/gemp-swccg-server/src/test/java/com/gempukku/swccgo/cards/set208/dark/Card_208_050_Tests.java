package com.gempukku.swccgo.cards.set208.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Jedha */
public class Card_208_050_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("baze", "207_1");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("card", "208_50");
                    put("tie", "1_304");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void JedhaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Jedha", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_8);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void JedhaLightSideForceDrainIsMinusOneUnlessBazeHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        assertEquals(2 - 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.game().getGameState(), scn.GetDSCard("card"), scn.LS), scn.epsilon);
        scn.BoardAsPassenger(scn.GetLSCard("xwing"), scn.GetLSCard("baze"));
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.game().getGameState(), scn.GetDSCard("card"), scn.LS), scn.epsilon);
    }

    @Test
    public void JedhaWhileDarkSideControlsSuperlaserWeaponDestinyDrawsArePlusOne() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        assertEquals(0, GetWeaponDestinyModifiers(scn));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("vader"));
        assertEquals(1, GetWeaponDestinyModifiers(scn));
    }

    private long GetWeaponDestinyModifiers(VirtualTableScenario scn) {
        return scn.game().getModifiersQuerying().getModifiers(scn.game().getGameState(), ModifierType.EACH_WEAPON_DESTINY).stream().filter(m -> m.getSource(scn.game().getGameState()) == scn.GetDSCard("card")).count();
    }
}
