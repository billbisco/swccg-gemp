package com.gempukku.swccgo.cards.set11.light;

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

/** I Did It! (printed) */
public class Card_11_025o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "11_25o"); // ?
                    put("podrace", "11_24"); // Boonta Eve Podrace
                    put("arena", "11_44"); // Tatooine: Podrace Arena
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "1_146"); // X-wing
                    put("tatooine", "1_127"); // Tatooine
                    put("lost1", "1_28"); // Rebel Trooper
                    put("lost2", "1_28"); // Rebel Trooper
                    put("lost3", "1_28"); // Rebel Trooper
                    put("lost4", "1_28"); // Rebel Trooper
                    put("bottom", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IDidItPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("I Did It!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EPIC_EVENT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EPIC_EVENT);
            add(Icon.TATOOINE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void IDidItPrintedMayNotDeployWithoutWinningPodrace() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void IDidItPrintedPlacesBoontaEvePodraceOutOfPlayToRetrieveFourForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("arena"));
        scn.AttachCardsTo(scn.GetLSCard("arena"), scn.GetLSCard("podrace"));
        scn.SkipToLSTurn();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("bottom"), scn.GetLSCard("lost1"), scn.GetLSCard("lost2"), scn.GetLSCard("lost3"), scn.GetLSCard("lost4"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Place Boonta Eve Podrace out of play");
        scn.LSChooseCard(scn.GetLSCard("podrace"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("podrace"));
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void IDidItPrintedPutsBottomCardOfLostPileOnForcePileWhileOccupyingBattlegroundSiteAndSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("bottom"), scn.GetLSCard("lost1"), scn.GetLSCard("lost2"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Place bottom card of Lost Pile on Force Pile");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_FORCE_PILE, scn.GetLSCard("bottom"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void IDidItPrintedMakesOpponentLoseTwoForceOrEmptyForcePileAtEndOfOpponentsTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.DRAW);
        scn.EnsureDSForcePile(3);
        scn.DSPass();
        scn.LSPass();
        int life = scn.GetDSLifeForceRemaining();
        scn.DSChooseOption("loses 2 Force");
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 2, scn.GetDSLifeForceRemaining());
    }
}
