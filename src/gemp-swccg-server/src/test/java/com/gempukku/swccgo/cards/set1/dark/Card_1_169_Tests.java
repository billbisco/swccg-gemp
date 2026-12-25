package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dathcha */
public class Card_1_169_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("card", "1_169"); // Dathcha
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
    public void DathchaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dathcha", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(Species.JAWA, card.getSpecies());
    }

    @Test
    public void DathchaDeploysOnlyOnTatooineUsingTwoForceFromEachForcePile() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.EnsureDSForcePile(4);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int darkForce = scn.GetDSForcePileCount();
        int lightForce = scn.GetLSForcePileCount();
        scn.DSDeployCard(card);
        assertTrue(scn.DSHasCardChoiceNotAvailable(lsSite));
        scn.DSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, card);
        assertEquals(darkForce - 2, scn.GetDSForcePileCount());
        assertEquals(lightForce - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void DathchaCannotDeployWhenOpponentHasOnlyOneForce() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");

        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.EnsureDSForcePile(6);
        scn.EnsureLSForcePile(1);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSDeployAvailable(card));
    }

    @Test
    public void DathchaIsPowerPlusTwoAtSitesOffTatooine() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card);
        assertEquals(2, scn.GetPower(card));
        scn.MoveCardsToLocation(lsSite, card);
        assertEquals(2 + 2, scn.GetPower(card));
    }
}
