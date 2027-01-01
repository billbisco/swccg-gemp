package com.gempukku.swccgo.cards.set7.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_7_286_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("corvette", "1_140");
                    put("falcon", "109_2");
                }},
                new HashMap<>() {{
                    put("kuat", "7_286");
                    put("carida", "8_156");
                    put("devastator", "1_301");
                    put("tie", "1_304");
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
    public void KuatStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("kuat").getBlueprint();

        assertEquals("Kuat", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void KuatLightSideOccupyingMakesStarDestroyersDeployForOneMoreAndControllingForThreeMore() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var kuat = scn.GetDSCard("kuat");
        var devastator = scn.GetDSCard("devastator");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        //test1: not occupying; test2: controlling; test3: occupying only
        scn.MoveLocationToTable(kuat);
        scn.MoveCardsToDSHand(devastator);
        int cost = scn.GetDeployCost(devastator);
        scn.MoveCardsToLocation(kuat, xwing);
        assertEquals(cost + 3, scn.GetDeployCost(devastator)); //test2
        scn.MoveCardsToLocation(kuat, tie);
        assertEquals(cost + 1, scn.GetDeployCost(devastator)); //test3
        scn.MoveCardsToLSHand(xwing);
        assertEquals(cost, scn.GetDeployCost(devastator)); //test1
    }

    @Test
    public void KuatLightSideMovementToKuatRequiresOneMoreForce() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var kuat = scn.GetDSCard("kuat");
        var carida = scn.GetDSCard("carida");

        scn.StartGame();
        scn.MoveLocationToTable(kuat);
        scn.MoveLocationToTable(carida);
        scn.MoveCardsToLocation(carida, xwing);
        scn.SkipToLSTurn(Phase.MOVE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(xwing, "hyperspeed");
        scn.LSChooseCard(kuat);
        scn.PassAllResponses();
        assertAtLocation(kuat, xwing);
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void KuatDarkSideStarshipsMoveAsReactForFreeToBattleAtKuat() {
        var scn = GetScenario();
        var falcon = scn.GetLSCard("falcon");
        var kuat = scn.GetDSCard("kuat");
        var carida = scn.GetDSCard("carida");
        var devastator = scn.GetDSCard("devastator");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        scn.MoveLocationToTable(kuat);
        scn.MoveLocationToTable(carida);
        scn.MoveCardsToLocation(kuat, tie, falcon);
        scn.MoveCardsToLocation(carida, devastator);
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.LSUseCardAction(kuat, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 30 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(kuat)); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(kuat);
        System.out.println("DBG " + scn.GetDecidingPlayer() + scn.GetCurrentDecision().getText() + (scn.GetCurrentDecision().getDecisionParameters().get("actionText") != null ? java.util.Arrays.toString(scn.GetCurrentDecision().getDecisionParameters().get("actionText")) : ""));
        scn.DSChooseCard(devastator);
        scn.PassAllResponses();
        assertAtLocation(kuat, devastator);
        assertEquals(force, scn.GetDSForcePileCount());
    }
}
