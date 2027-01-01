package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

public class Card_219_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("mines", "219_14");
                    put("miner", "5_102");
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
    public void ImperialStripMinesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mines").getBlueprint();

        assertEquals("Lothal: Imperial Strip Mines", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("mines")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("mines")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_19);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.UNDERGROUND);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** What the player activates with the given character at the mines. */
    private int Activation(boolean dark, String...characters) {
        var scn = GetScenario();
        var mines = scn.GetDSCard("mines");
        scn.StartGame();
        scn.MoveLocationToTable(mines);
        for (var name : characters) scn.MoveCardsToLocation(mines, name.equals("trooper") ? scn.GetLSCard(name) : scn.GetDSCard(name));
        if (dark) scn.SkipToDSTurn();
        else scn.SkipToLSTurn();
        return dark ? scn.DSActivateMaxForceAndPass() : scn.LSActivateMaxForceAndPass();
    }

    @Test
    public void ImperialStripMinesAddsTwoToDarkSideForceGenerationWithMinerPresent() {
        assertEquals(Activation(true, "stormtrooper") + 2, Activation(true, "miner"));
    }

    @Test
    public void ImperialStripMinesAddsOneToLightSideForceGenerationWhenControlling() {
        assertEquals(Activation(false) + 1, Activation(false, "trooper"));
        assertEquals(Activation(false), Activation(false, "trooper", "stormtrooper"));
    }
}
