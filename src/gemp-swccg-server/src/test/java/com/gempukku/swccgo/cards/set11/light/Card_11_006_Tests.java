package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.cards.ResponseSteps;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Obi-Wan Kenobi, Padawan Learner */
public class Card_11_006_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "11_6"); // Obi-Wan Kenobi, Padawan Learner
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
    public void ObiWanKenobiPadawanLearnerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Obi-Wan Kenobi, Padawan Learner", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(5, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(6, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(8, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPISODE_I);
            add(Icon.REPUBLIC);
            add(Icon.TATOOINE);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PADAWAN);
        }});
    }

    /** Obi-Wan at the Cantina; a battle is initiated at the Marketplace. */
    private VirtualTableScenario Initiate(boolean dark, boolean onTatooine) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(onTatooine ? scn.GetLSCard("cantina") : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        if (dark) {
            scn.SkipToPhase(Phase.BATTLE);
            scn.EnsureLSForcePile(3);
            scn.DSInitiateBattle(scn.GetDSStartingLocation());
        }
        else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(scn.GetDSStartingLocation());
        }
        return scn;
    }

    @Test
    public void ObiWanKenobiPadawanLearnerMayRelocateToABattleOpponentInitiatesAtARelatedTatooineSite() {
        var scn = Initiate(true, true);
        var obi = scn.GetLSCard("card");
        int force = scn.GetLSForcePileCount();
        ResponseSteps.passUntilOffered(scn, obi);
        scn.LSUseCardAction(obi);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), obi);
        assertTrue(scn.IsParticipatingInBattle(obi));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        for (var other : new VirtualTableScenario[]{Initiate(false, true), Initiate(true, false)})
            assertFalse(ResponseSteps.isOfferedInResponses(other, other.GetLSCard("card")));
    }

    @Test
    public void ObiWanKenobiPadawanLearnerDeploysForTwoLessToTatooineAndIsImmuneToAttritionLessThanFour() {
        for (boolean tatooine : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            var obi = scn.GetLSCard("card");
            scn.MoveCardsToLSHand(obi);
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.EnsureLSForcePile(7);
            scn.SkipToPhase(Phase.DEPLOY);
            int force = scn.GetLSForcePileCount();
            scn.LSDeployCardAndPassResponses(obi, tatooine ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation());
            assertEquals(force - (tatooine ? 4 : 6), scn.GetLSForcePileCount());
            assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), obi), VirtualTableScenario.epsilon);
        }
    }
}
