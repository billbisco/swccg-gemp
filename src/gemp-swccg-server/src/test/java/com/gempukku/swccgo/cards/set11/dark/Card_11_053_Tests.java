package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_053_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("daroe", "11_53");
                    put("tie", "1_303");
                    put("destroyer", "1_302");
                    put("kessel", "1_288");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DaroeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("daroe").getBlueprint();

        assertEquals("Daroe", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.JAWA, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.ALIEN);
            add(Icon.PILOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DaroeAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var daroe = scn.GetDSCard("daroe");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, tie);
        int power = tie.getBlueprint().getPower().intValue();
        scn.BoardAsPilot(tie, daroe);
        assertEquals(power + 2, scn.GetPower(tie));
    }

    /** Light Side initiates a battle at the system where Daroe is; the card is on top of Dark Side's Reserve Deck. */
    private void InitiateBattle(VirtualTableScenario scn, PhysicalCardImpl topCard) {
        var xwing = scn.GetLSCard("xwing");
        var daroe = scn.GetDSCard("daroe");
        var tie = scn.GetDSCard("tie");
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, tie, xwing);
        scn.BoardAsPilot(tie, daroe);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.MoveCardsToTopOfDSReserveDeck(topCard);
        scn.LSUseCardAction(dsLocation, "Initiate battle");
        scn.PassForceUseResponses();
    }

    /** Both players see the revealed card. */
    private void DismissRevealedCard(VirtualTableScenario scn) {
        scn.DSDismissRevealedCards();
        scn.LSDismissRevealedCards();
        scn.PassAllResponses();
    }

    @Test
    public void DaroeMayDeployRevealedStarDestroyerHereForFree() {
        var scn = GetScenario();
        var daroe = scn.GetDSCard("daroe");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        InitiateBattle(scn, destroyer);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(daroe, "Reveal top card of Reserve Deck");
        DismissRevealedCard(scn);
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(dsLocation, destroyer);
        assertEquals(force, scn.GetDSForcePileCount());
        assertTrue(scn.IsParticipatingInBattle(destroyer));
    }

    @Test
    public void DaroeRevealedStarDestroyerIsLostIfNotDeployed() {
        var scn = GetScenario();
        var daroe = scn.GetDSCard("daroe");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        InitiateBattle(scn, destroyer);
        scn.DSUseCardAction(daroe, "Reveal top card of Reserve Deck");
        DismissRevealedCard(scn);
        scn.DSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, destroyer);
    }

    @Test
    public void DaroeRevealedCardOtherThanStarDestroyerIsLost() {
        var scn = GetScenario();
        var daroe = scn.GetDSCard("daroe");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        InitiateBattle(scn, kessel);
        scn.DSUseCardAction(daroe, "Reveal top card of Reserve Deck");
        DismissRevealedCard(scn);
        assertInZone(Zone.LOST_PILE, kessel);
    }

    @Test
    public void DaroeMayDeclineToReveal() {
        var scn = GetScenario();
        var daroe = scn.GetDSCard("daroe");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        InitiateBattle(scn, destroyer);
        assertTrue(scn.DSCardActionAvailable(daroe));
        scn.DSPass();
        scn.PassAllResponses();
        assertInZone(Zone.RESERVE_DECK, destroyer);
    }

    @Test
    public void DaroeMayNotRevealWhenYouInitiateBattle() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var daroe = scn.GetDSCard("daroe");
        var tie = scn.GetDSCard("tie");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, tie, xwing);
        scn.BoardAsPilot(tie, daroe);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(dsLocation, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(daroe));
    }

    @Test
    public void DaroeMayNotRevealForBattleAtAnotherSystem() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        var daroe = scn.GetDSCard("daroe");
        var tie = scn.GetDSCard("tie");
        var destroyer = scn.GetDSCard("destroyer");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(dsLocation, tie);
        scn.BoardAsPilot(tie, daroe);
        scn.MoveCardsToLocation(kessel, destroyer, xwing);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(kessel, "Initiate battle");
        scn.PassForceUseResponses();
        assertFalse(scn.DSCardActionAvailable(daroe));
    }
}
