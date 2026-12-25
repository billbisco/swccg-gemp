package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardType;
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
import static org.junit.Assert.assertTrue;

/** Luke's Cape */
public class Card_2_035_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_35"); // Luke's Cape
                    put("luke", "1_19"); // Luke Skywalker
                    put("momaw", "2_13"); // Nalan Cheel
                    put("r2", "2_14"); // R2-D2 (Artoo-Detoo)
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
    public void LukesCapeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Luke's Cape", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario GetDeployed(boolean onTatooine) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(onTatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("momaw"), scn.GetLSCard("r2"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("luke"), scn.GetLSCard("momaw")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("r2"), scn.GetDSCard("vader")));
        scn.LSChooseCard(scn.GetLSCard("momaw"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("momaw"), scn.GetLSCard("card")));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        return scn;
    }
    @Test
    public void LukesCapeDeploysOnRebelOrAlienForTwoAndGivesImmunityToAttritionLessThanThree() {
        var scn = GetDeployed(true);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("momaw")), scn.epsilon);
    }
    @Test
    public void LukesCapeAddsOneToYourForceGenerationUnlessAtTatooineLocation() {
        var scn = GetDeployed(true);
        float generation = scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), scn.LS);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("momaw"));
        assertEquals(generation + 1, scn.game().getModifiersQuerying().getTotalForceGeneration(scn.gameState(), scn.LS), scn.epsilon);
    }
}
