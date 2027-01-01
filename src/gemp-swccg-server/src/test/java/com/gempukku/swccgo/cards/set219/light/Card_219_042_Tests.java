package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Lothal: Tarkintown */
public class Card_219_042_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "219_42"); // Lothal: Tarkintown
                    put("sabine", "207_9"); // Sabine Wren
                    put("luke", "1_19"); // Luke Skywalker
                    put("zeb", "208_13"); // Zeb Orrelios
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LothalTarkintownStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Lothal: Tarkintown", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.VIRTUAL_SET_19);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LothalTarkintownLetsSabineOrZebDrawBattleDestinyIfUnableToOtherwise() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("zeb"), scn.GetDSCard("vader"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("card"));
        assertEquals(1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LothalTarkintownReducesDarkSideForceDrainUnlessTarkinHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("vader"));
        float drain = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.DS);
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("tarkin"));
        assertEquals(drain + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("card"), scn.DS), VirtualTableScenario.epsilon);
    }
}
