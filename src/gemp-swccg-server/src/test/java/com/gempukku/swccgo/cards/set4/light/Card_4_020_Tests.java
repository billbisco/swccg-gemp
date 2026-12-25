package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.RetrieveForceEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Descent Into The Dark */
public class Card_4_020_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "4_20"); // Descent Into The Dark
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("blaster", "1_152"); // Blaster
                    put("blaster2", "1_152"); // Blaster
                    put("superficial", "9_43"); // Superficial Damage
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194"); // Stormtrooper
                    put("rifle", "1_312"); // Blaster Rifle
                    put("ebb", "13_88"); // The Ebb Of Battle
                    put("myo", "1_189"); // Myo
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DescentIntoTheDarkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Descent Into The Dark", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void DescentIntoTheDarkDeploysAfterCardPlacedInUsedPileAndRecirculatesAllUsedPiles() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("blaster"), scn.GetLSCard("blaster2"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("stormtrooper"));
        int reserve = scn.GetDSReserveDeckCount();
        scn.LSDeployCard(scn.GetLSCard("blaster"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 10 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        assertEquals(0, scn.GetDSUsedPileCount());
        assertEquals(0, scn.GetLSUsedPileCount());
        assertEquals(reserve + 1, scn.GetDSReserveDeckCount());

        //the next card placed in a Used Pile cancels it
        scn.DSPass();
        scn.LSDeployCard(scn.GetLSCard("blaster2"));
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void DescentIntoTheDarkMayNotDeployDuringOpponentsTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("rifle"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("rifle"));
        scn.DSChooseCard(scn.GetDSCard("stormtrooper"));
        for (int i = 0; i < 10 && !scn.AwaitingLSDeployPhaseActions(); i++) {
            assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("rifle")));
    }

    /** Deploys Descent Into The Dark after the Light Side used Force for a weapon. */
    private void DeployDescent(VirtualTableScenario scn) {
        scn.LSDeployCard(scn.GetLSCard("blaster"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 10 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
    }

    @Test
    public void DescentIntoTheDarkKeepsTheOrderOfRecirculatedCards() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSCard("rifle"));
        assertEquals(scn.GetDSCard("rifle"), scn.GetTopOfDSUsedPile());
        DeployDescent(scn);
        // the Used Pile goes under the Reserve Deck as it lay: its top card first, its bottom card last
        var reserve = scn.GetDSReserveDeck();
        assertEquals(scn.GetDSCard("rifle"), reserve.get(reserve.size() - 2));
        assertEquals(scn.GetDSCard("stormtrooper"), reserve.get(reserve.size() - 1));
    }

    @Test
    public void DescentIntoTheDarkIsCanceledWhenOpponentUsesForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("blaster"));
        scn.MoveCardsToDSHand(scn.GetDSCard("rifle"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        DeployDescent(scn);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("card"));
        scn.DSDeployCard(scn.GetDSCard("rifle"));
        scn.DSChooseCard(scn.GetDSCard("stormtrooper"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void DescentIntoTheDarkDeploysDuringYourTurnWhenOpponentPlacesACardInUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
        scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("rifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(3);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        for (int i = 0; i < 10 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("rifle"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("rifle"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        boolean offered = false;
        for (int i = 0; i < 20 && !offered && !scn.AwaitingLSWeaponsSegmentActions(); i++) {
            offered = scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card"));
            if (!offered)
                scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(offered);
    }

    /** Passes until Descent Into The Dark may be deployed after the given response step; false if it never may. */
    private boolean OfferedAfter(VirtualTableScenario scn, PhysicalCardImpl placed) {
        for (int i = 0; i < 60; i++) {
            boolean inUsedPile = scn.GetLSUsedPile().contains(placed) || scn.GetDSUsedPile().contains(placed);
            if (inUsedPile && scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card")))
                return true;
            if (!scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"))
                return false;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void DescentIntoTheDarkDeploysAfterUsedInterrupt() {
        var scn = GetScenario();
        var ebb = scn.GetDSCard("ebb");
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(ebb);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPass();
        scn.DSPlayCard(ebb); // free: activates 1 Force
        assertTrue(OfferedAfter(scn, ebb));
    }

    @Test
    public void DescentIntoTheDarkDeploysAfterDestinyDraw() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(4);
        var destiny = scn.GetTopOfLSReserveDeck();
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("battle destiny"); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSChooseYes();
        assertTrue(OfferedAfter(scn, destiny));
    }

    @Test
    public void DescentIntoTheDarkDeploysAfterRetrieval() {
        var scn = GetScenario();
        var lost = scn.GetLSCard("trooper");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToTopOfLSLostPile(lost);
        scn.SkipToLSTurn(Phase.DEPLOY);
        var retrieve = new TopLevelGameTextAction(luke, VirtualTableScenario.LS, luke.getCardId());
        retrieve.appendEffect(new RetrieveForceEffect(retrieve, VirtualTableScenario.LS, 1));
        scn.carryOutEffectInPhaseActionByPlayer(VirtualTableScenario.LS, retrieve);
        assertTrue(OfferedAfter(scn, lost));
    }

    @Test
    public void DescentIntoTheDarkDeploysAfterMyoRegenerates() {
        var scn = GetScenario();
        var myo = scn.GetDSCard("myo");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("trooper"),
                scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), myo);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        for (int i = 0; i < 6 && !scn.DSHasCardChoiceAvailable(myo); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSChooseCard(myo);
        assertTrue(OfferedAfter(scn, myo));
    }

    @Test
    public void DescentIntoTheDarkDeploysAfterWeaponForfeitedToUsedPile() {
        var scn = GetScenario();
        var blaster = scn.GetLSCard("blaster");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("superficial"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"),
                scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3), scn.GetDSFiller(4));
        scn.AttachCardsTo(scn.GetLSCard("luke"), blaster);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSUseCardAction(scn.GetLSCard("superficial"), "Forfeit a weapon");
        scn.LSChooseCard(blaster);
        assertTrue(OfferedAfter(scn, blaster));
    }
}
