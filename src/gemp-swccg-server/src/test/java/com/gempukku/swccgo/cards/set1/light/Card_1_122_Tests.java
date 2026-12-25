package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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

public class Card_1_122_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dantooine", "1_122");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("xwing2", "1_146");
                    put("yavin", "1_135");
                }},
                new HashMap<>() {{
                    put("fighter", "1_303");
                    put("fighter2", "1_303");
                }},
                20,
                20,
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
    public void DantooineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dantooine").getBlueprint();

        assertEquals("Dantooine", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getParsec());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(0, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void DantooineReducesDeployCostOfLightSideStarships() {
        var scn = GetScenario();
        var dantooine = scn.GetLSCard("dantooine");
        var corvette = scn.GetLSCard("corvette");
        var xwing = scn.GetLSCard("xwing");
        var xwing2 = scn.GetLSCard("xwing2");
        var yavin = scn.GetLSCard("yavin");

        //test1: capital starship -2; test2: starfighter -1; test3: not elsewhere
        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(yavin);
        scn.MoveCardsToLSHand(corvette, xwing, xwing2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(12);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(corvette, dantooine);
        assertEquals(force - 2, scn.GetLSForcePileCount()); //test1
        scn.DSPass();
        scn.LSDeployCardAndPassResponses(xwing, dantooine);
        assertEquals(force - 3, scn.GetLSForcePileCount()); //test2
        scn.DSPass();
        scn.LSDeployCardAndPassResponses(xwing2, yavin);
        assertEquals(force - 5, scn.GetLSForcePileCount()); //test3
    }

    @Test
    public void DantooineDoesNotReduceDeployCostOfDarkSideStarships() {
        var scn = GetScenario();
        var dantooine = scn.GetLSCard("dantooine");
        var fighter = scn.GetDSCard("fighter");
        var fighter2 = scn.GetDSCard("fighter2");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, fighter2);
        scn.MoveCardsToDSHand(fighter);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(fighter, dantooine);
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void DantooineAddsOneToDarkSidesForceDrainIfControlled() {
        var scn = GetScenario();
        var dantooine = scn.GetLSCard("dantooine");
        var fighter = scn.GetDSCard("fighter");

        //test1: Dark Side drains for one icon + 1; test2: Light Side has no icon to drain for
        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, fighter);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(dantooine);
        scn.PassResponses("FORCE_DRAIN_INITIATED");
        assertEquals(2, scn.GetForceDrainTotal()); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("dantooine"), scn.GetLSCard("xwing"));
        assertEquals(0, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetLSCard("dantooine"), VirtualTableScenario.LS), scn.epsilon); //test2
    }
}
