package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_13_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("generator", "13_31");
                    put("obi", "1_21");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void NabooTheedPalaceGeneratorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("generator").getBlueprint();

        assertEquals("Naboo: Theed Palace Generator", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.REFLECTIONS_III);
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.THEED_PALACE_SITE);
        }});
    }

    @Test
    public void NabooTheedPalaceGeneratorForceIconsAreCorrect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("generator"));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("generator")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetLSCard("generator")));
    }

    @Test
    public void NabooTheedPalaceGeneratorAddsPowerToJediAndDarkJediHereOnly() {
        var scn = GetScenario();
        var generator = scn.GetLSCard("generator");
        scn.StartGame();
        scn.MoveLocationToTable(generator);
        scn.MoveCardsToLocation(generator, scn.GetLSCard("obi"), scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("stormtrooper"));
        var query = scn.game().getModifiersQuerying();
        assertEquals(7, query.getPower(scn.gameState(), scn.GetLSCard("obi")), scn.epsilon);
        assertEquals(3, query.getPower(scn.gameState(), scn.GetLSCard("luke")), scn.epsilon);
        assertEquals(7, query.getPower(scn.gameState(), scn.GetDSCard("vader")), scn.epsilon);
        assertEquals(1, query.getPower(scn.gameState(), scn.GetDSCard("stormtrooper")), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"), scn.GetDSCard("vader"));
        assertEquals(5, query.getPower(scn.gameState(), scn.GetLSCard("obi")), scn.epsilon);
        assertEquals(6, query.getPower(scn.gameState(), scn.GetDSCard("vader")), scn.epsilon);
    }

    private int DarkSideForceDrain() {
        var scn = GetScenario();
        var generator = scn.GetLSCard("generator");
        scn.StartGame();
        scn.MoveLocationToTable(generator);
        scn.MoveCardsToLocation(generator, scn.GetDSCard("stormtrooper"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(generator);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    private int LightSideForceDrain() {
        var scn = GetScenario();
        var generator = scn.GetLSCard("generator");
        scn.StartGame();
        scn.MoveLocationToTable(generator);
        scn.MoveCardsToLocation(generator, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(generator);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void NabooTheedPalaceGeneratorReducesOnlyOneSidesForceDrain() {
        assertEquals("LS".equals("LS") ? 1 : 2, DarkSideForceDrain());
        assertEquals("LS".equals("LS") ? 2 : 1, LightSideForceDrain());
    }
}
