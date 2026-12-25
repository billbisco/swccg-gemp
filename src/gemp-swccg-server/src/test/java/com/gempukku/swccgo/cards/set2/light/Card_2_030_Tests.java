package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Cell 2187 */
public class Card_2_030_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_30"); // Cell 2187
                    put("corridor", "7_118"); // Death Star: Detention Block Corridor
                    put("compactor", "1_125"); // Death Star: Trash Compactor
                    put("bay", "1_124"); // Death Star: Docking Bay 327
                    put("leia", "1_17"); // Leia Organa
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("trooper2", "1_28"); // Rebel Trooper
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
    public void Cell2187StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Cell 2187", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CAN_RELEASE_CAPTIVES);
        }});
    }

    /** Leia is the target; Luke and two Rebel Troopers are imprisoned in the Detention Block Corridor. */
    private VirtualTableScenario GetEffectDeployed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("corridor"));
        scn.MoveLocationToTable(scn.GetLSCard("compactor"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        for (String name : new String[] {"luke", "trooper", "trooper2"}) {
            scn.MoveCardsToLocation(scn.GetLSCard("corridor"), scn.GetLSCard(name));
            scn.gameState().imprisonCharacter(scn.game(), scn.GetLSCard(name), scn.GetLSCard("corridor"));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetLSCard("corridor"), scn.GetLSCard("compactor")));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("bay"), scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("compactor"));
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(scn.GetLSCard("leia"))) scn.LSChooseCard(scn.GetLSCard("leia"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("compactor"), scn.GetLSCard("card")));
        return scn;
    }
    @Test
    public void Cell2187MayNotDeployWithoutSpyOrLeaderOffDeathStar() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("compactor"));
        scn.MoveCardsToLocation(scn.GetLSCard("compactor"), scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void Cell2187IsLostWithoutReleasingCaptivesWhenDestinyIsZero() {
        var scn = GetEffectDeployed();
        scn.PrepareLSDestiny(0);
        scn.MoveCardsToLocation(scn.GetLSCard("compactor"), scn.GetLSCard("leia"));
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isCaptive());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void Cell2187ReleasesDestinyNumberOfCaptivesWhenReachedByTargetAndIsLost() {
        var scn = GetEffectDeployed();
        scn.PrepareLSDestiny(2);
        scn.MoveCardsToLocation(scn.GetLSCard("compactor"), scn.GetLSCard("leia"));
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        scn.LSChooseCards(scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        for (int i = 0; i < 10 && scn.LSAnyDecisionsAvailable() && !scn.AwaitingLSDeployPhaseActions(); i++) {
            if (scn.LSReleaseDecisionAvailable()) scn.LSChooseRally();
            else if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("luke"))) scn.LSChooseCard(scn.GetLSCard("luke"));
            else if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("trooper"))) scn.LSChooseCard(scn.GetLSCard("trooper"));
            else scn.LSPass();
            scn.PassAllResponses();
        }
        assertFalse(scn.GetLSCard("luke").isCaptive());
        assertFalse(scn.GetLSCard("trooper").isCaptive());
        assertTrue(scn.GetLSCard("trooper2").isCaptive());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }
}
