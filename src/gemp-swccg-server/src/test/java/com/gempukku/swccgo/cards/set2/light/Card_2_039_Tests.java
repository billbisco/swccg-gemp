package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dantooine_effect", "2_39");
                    put("dantooine", "1_122");
                }},
                new HashMap<>() {{
                    put("deathstar", "2_143");
                    put("commence", "2_130");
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
    public void TheyreOnDantooineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("dantooine_effect").getBlueprint();

        assertEquals("They're On Dantooine", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TheyreOnDantooineUsesTwoForceToDeployOnDantooineAndStopsCommencePrimaryIgnition() {
        var scn = GetScenario();
        var dantooine_effect = scn.GetLSCard("dantooine_effect");
        var dantooine = scn.GetLSCard("dantooine");
        var deathstar = scn.GetDSCard("deathstar");
        var commence = scn.GetDSCard("commence");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveLocationToTable(deathstar);
        scn.MoveCardsToLSHand(dantooine_effect);
        assertFalse(scn.game().getModifiersQuerying().isPlayingCardProhibited(scn.gameState(), commence, false));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(dantooine_effect);
        scn.LSChooseCard(dantooine);
        System.out.println("DBG "+scn.GetCurrentPlayer().charAt(0)+scn.GetCurrentPhase()+" "+scn.DescribeDecision("Dark Side Player")+" / "+scn.DescribeDecision("Light Side Player"));
        scn.LSChooseCard(deathstar);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(dantooine, dantooine_effect));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertTrue(scn.game().getModifiersQuerying().isPlayingCardProhibited(scn.gameState(), commence, false));
    }
}
