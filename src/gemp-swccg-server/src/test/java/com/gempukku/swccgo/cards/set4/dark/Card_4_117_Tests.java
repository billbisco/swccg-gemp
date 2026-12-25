package com.gempukku.swccgo.cards.set4.dark;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Bombing Run */
public class Card_4_117_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "4_117"); // Bombing Run
                    put("tatooine", "1_289"); // Tatooine
                    put("bomber", "4_173"); // TIE Bomber
                    put("tie", "1_304"); // TIE Fighter
                    put("cantina", "1_290"); // Tatooine: Cantina
                    put("lars", "1_294"); // Tatooine: Lars' Moisture Farm
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BombingRunStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Bombing Run", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.MOBILE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DAGOBAH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BombingRunDeploysOnNonInteriorPlanetSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveLocationToTable(scn.GetDSCard("lars"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetDSCard("lars")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("cantina"), scn.GetLSStartingLocation()));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), scn.GetDSCard("card")));
    }

    @Test
    public void BombingRunMayMoveToAdjacentNonInteriorSiteAtStartOfOwnMovePhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("lars"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.PassBattleActions();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Move to adjacent site");
        scn.DSChooseCard(scn.GetDSCard("lars"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("lars"), scn.GetDSCard("card")));
    }

    @Test
    public void BombingRunLetsOnlyBombersMoveHereFromControlledSystemAndReturnAfterBattlePhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("bomber"), scn.GetDSCard("tie"));
        scn.SkipToDSTurn(Phase.MOVE);
        scn.EnsureDSForcePile(2);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("tie"), "Bombing"));
        scn.DSUseCardAction(scn.GetDSCard("bomber"), "Bombing");
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bomber"));
        scn.SkipToDSTurn(Phase.BATTLE);
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bomber"));
        scn.PassBattleActions();
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("bomber"));
    }
}
