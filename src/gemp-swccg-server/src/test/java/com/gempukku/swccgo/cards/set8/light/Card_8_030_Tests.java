package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Teebo */
public class Card_8_030_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_30"); // Teebo
                    put("logray", "8_20"); // Logray
                    put("wicket", "8_32"); // Wicket
                    put("forest", "8_72"); // Endor: Dense Forest
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TeeboStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Teebo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
        assertEquals(Species.EWOK, card.getSpecies());
    }

    private VirtualTableScenario GetForestScenario(String... ewoks) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("forest")));
        for (var ewok : ewoks)
            scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard(ewok));
        return scn;
    }

    @Test
    public void TeeboAddsOneToForfeitOfEachOfYourEwoksIncludingHimselfOnTopOfHisLightSideIcons() {
        var without = GetForestScenario("wicket");
        int wicket = without.GetForfeit(without.GetLSCard("wicket"));
        var scn = GetForestScenario("wicket", "card");
        assertEquals(wicket + 1, scn.GetForfeit(scn.GetLSCard("wicket")));
        assertEquals(1 + 2 + 1, scn.GetForfeit(scn.GetLSCard("card")));
        assertEquals(1 + 2, scn.GetPower(scn.GetLSCard("card")));
    }

    @Test
    public void TeeboAddsTwoToForfeitOfEachOfYourEwoksWhilePresentWithLogray() {
        var scn = GetForestScenario("card", "logray");
        assertEquals(1 + 2 + 2, scn.GetForfeit(scn.GetLSCard("card")));
    }
}
