package com.gempukku.swccgo.cards.set207.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_207_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("sidon", "207_24");
                    put("meson", "207_28");
                    put("shuttle", "204_55");
                    put("dantooine", "1_282");
                }},
                30, 30, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void SidonIthanoStatsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sidon").getBlueprint();

        assertEquals("Sidon Ithano", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_7, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals("Delphidian pirate. Leader.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PIRATE);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void SidonIthanoAddsTwoToPowerOfAnythingHePilotsOrThreeToMesonMartinet() {
        for (String ship : new String[]{"meson", "shuttle"}) {
            var scn = Start();
            scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
            scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), scn.GetDSCard(ship));
            scn.BoardAsPilot(scn.GetDSCard(ship), scn.GetDSCard("sidon"));
            assertEquals(3 + (ship.equals("meson") ? 3 : 2), scn.GetPower(scn.GetDSCard(ship)));
        }
    }

    private VirtualTableScenario Start() {
        var scn = GetScenario();
        scn.StartGame();
        return scn;
    }
}
