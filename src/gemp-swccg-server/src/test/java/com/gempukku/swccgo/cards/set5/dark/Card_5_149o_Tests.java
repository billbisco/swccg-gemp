package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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

/** Projective Telepathy (printed) */
public class Card_5_149o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("anger", "4_16"); // Anger, Fear, Aggression
                }},
                new HashMap<>() {{
                    put("card", "5_149o"); // ?
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ProjectiveTelepathyPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Projective Telepathy", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Light Side, with the given Force left, initiates a battle at Marketplace and Dark Side plays the card. */
    private VirtualTableScenario GetBattle(int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.DrainLSForcePileTo(force + 1);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("card"), "Make opponent use 2 Force or cancel battle");
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void ProjectiveTelepathyPrintedLetsOpponentUseTwoForceToKeepBattle() {
        var scn = GetBattle(2);
        scn.LSChoose("Use 2 Force");
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
        assertTrue(scn.IsActiveBattle());
    }

    @Test
    public void ProjectiveTelepathyPrintedLetsOpponentChooseToCancelBattle() {
        var scn = GetBattle(2);
        scn.LSChoose("Cancel battle");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSForcePileCount());
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void ProjectiveTelepathyPrintedCancelsBattleWhenOpponentCannotUseTwoForce() {
        var scn = GetBattle(1);
        assertFalse(scn.IsActiveBattle());
        assertEquals(1, scn.GetLSForcePileCount());
    }

    @Test
    public void ProjectiveTelepathyPrintedMakesOpponentUseTwoForceOrCancelForceDrain() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("card"), "Make opponent use 2 Force or cancel drain");
        scn.PassAllResponses();
        scn.LSChoose("Cancel Force drain");
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    @Test
    public void ProjectiveTelepathyPrintedMayMakeOwnerUseTwoForceForOwnBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("card"), "Use 2 Force or cancel battle");
        scn.PassAllResponses();
        scn.DSChoose("Cancel battle");
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void ProjectiveTelepathyPrintedCancelsAngerFearAggressionBeingInserted() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("anger"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("anger"));
        scn.DSPlayCard(scn.GetDSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("anger"));
    }
}
