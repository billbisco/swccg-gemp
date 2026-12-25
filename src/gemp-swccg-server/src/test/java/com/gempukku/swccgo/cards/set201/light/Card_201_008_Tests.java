package com.gempukku.swccgo.cards.set201.light;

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
import static org.junit.Assert.assertTrue;

/** A New Secret Base (V) */
public class Card_201_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "201_8"); // A New Secret Base
                    put("kessel", "1_126"); // Kessel
                    put("corulag", "106_2"); // Corulag
                    put("red", "1_146"); // X-wing
                    put("bsquad", "7_150"); // X-wing Assault Squadron
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ANewSecretBaseVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("A New Secret Base", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void ANewSecretBaseVDeploysBattlegroundSystemFromReserveDeckForTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("kessel"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureLSForcePile(2);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy battleground system");
        scn.PassAllResponses();
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("kessel")));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void ANewSecretBaseVLetsPlayerDrawTopCardOfReserveDeckAfterForceDrainAtBattlegroundSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("red"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int hand = scn.GetLSHandCount();
        scn.LSForceDrainAt(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Draw top card")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Draw top card");
        scn.PassAllResponses();
        assertEquals(hand + 1, scn.GetLSHandCount());
    }
}
