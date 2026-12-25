package com.gempukku.swccgo.cards.set211.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** See You Around, Kid */
public class Card_211_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "211_2"); // See You Around, Kid
                    put("luke", "1_19"); // Luke Skywalker
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("phasma", "204_38"); // Captain Phasma
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SeeYouAroundKidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("See You Around, Kid", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_11);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Dark Side deploys the given character with See You Around, Kid in Light Side's hand. */
    private VirtualTableScenario GetDeployed(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard(character));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard(character));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void SeeYouAroundKidCancelsGameTextOfJustDeployedFirstOrderCharacterUntilEndOfTurn() {
        var scn = GetDeployed("phasma");
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Cancel")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("phasma").isGameTextCanceled());
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSActivatePhaseActions());
        assertFalse(scn.GetDSCard("phasma").isGameTextCanceled());
    }

    /** Vader has just drawn battle destiny in a battle at a site, with or without See You Around, Kid played before. */
    private VirtualTableScenario GetDrawn(boolean played) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        if (played) {
            scn.LSPlayCard(scn.GetLSCard("card"), "Affect battle destiny draws");
            scn.PassAllResponses();
        }
        if (played) scn.DSPass();
        scn.LSPass();
        scn.PassAllResponsesUntil("Do you want to draw");
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        return scn;
    }

    @Test
    public void SeeYouAroundKidKeepsDestinyDrawsInBattlesAtSitesFromBeingCanceled() {
        var scn = GetDrawn(true);
        assertTrue(scn.game().getModifiersQuerying().mayNotCancelDestinyDraw(scn.gameState(), scn.LS, false));
    }

    @Test
    public void SeeYouAroundKidLeavesDestinyDrawsOpenToBeingCanceledWhenNotPlayed() {
        var scn = GetDrawn(false);
        assertFalse(scn.game().getModifiersQuerying().mayNotCancelDestinyDraw(scn.gameState(), scn.LS, false));
    }

    @Test
    public void SeeYouAroundKidExchangesCardFromHandForCardInForcePileDuringDrawPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("obiwan"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.MoveCardsToTopOfLSForcePile(scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DRAW);
        scn.LSPlayCard(scn.GetLSCard("card"), "Place card from hand under Used Pile");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("luke"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("obiwan"));
    }
}
