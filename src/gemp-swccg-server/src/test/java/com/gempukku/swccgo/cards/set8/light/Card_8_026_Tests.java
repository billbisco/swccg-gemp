package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Romba */
public class Card_8_026_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_26"); // Romba
                    put("forest", "8_72"); // Endor: Dense Forest
                    put("trail", "8_75"); // Endor: Hidden Forest Trail
                    put("tribesman", "8_13"); // Ewok Tribesman
                }},
                new HashMap<>() {{
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RombaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Romba", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
        assertEquals(Species.EWOK, card.getSpecies());
    }

    @Test
    public void RombaPowerAndForfeitPlusOneForEachLightSideIconAtSameEndorSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("card"));
        assertEquals(0 + 2, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(1 + 2, scn.GetForfeit(scn.GetLSCard("card")));
    }
    @Test
    public void RombaMayNotDeployOffEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }
    @Test
    public void RombaAddsOneToYourForceGenerationAtEachEndorSiteWithEwokPresentWhileOnEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveLocationToTable(scn.GetLSCard("trail"));
        assertEquals(2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSCard("forest"), scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("forest"), scn.GetLSCard("card"));
        assertEquals(2 + 1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSCard("forest"), scn.LS), scn.epsilon);
        assertEquals(2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSCard("trail"), scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSCard("trail"), scn.GetLSCard("tribesman"));
        assertEquals(2 + 1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSCard("trail"), scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSCard("trail"), scn.LS), scn.epsilon);
    }
}
