package com.gempukku.swccgo.cards.set1.light;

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

/** Revolution */
public class Card_1_062_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_62"); // Revolution
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("evader", "2_131"); // Evader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void RevolutionStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Revolution", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void RevolutionUsesThreeForceToDeployAndRotatesLocation() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.EnsureLSForcePile(3);
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("tatooine"), Icon.LIGHT_FORCE));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("tatooine"));
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("tatooine"), scn.GetLSCard("card")));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("tatooine"), Icon.LIGHT_FORCE));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("tatooine"), Icon.DARK_FORCE));
    }

    @Test
    public void RevolutionRotatesLocationBackWhenCanceled() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.AttachCardsTo(scn.GetLSCard("tatooine"), scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("evader"));
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("tatooine"), Icon.LIGHT_FORCE));
        scn.DSPlayCard(scn.GetDSCard("evader"), "Cancel");
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(scn.GetLSCard("card")));
        assertEquals(2, scn.GetIconCount(scn.GetLSCard("tatooine"), Icon.LIGHT_FORCE));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("tatooine"), Icon.DARK_FORCE));
    }
}
