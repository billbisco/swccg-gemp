package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.querying.Deploy;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Gold 4 */
public class Card_7_142_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "7_142"); // Gold 4
                    put("lepira", "7_28"); // Lieutenant Lepira
                    put("han", "1_11"); // Han Solo
                    put("ywing", "1_147"); // Y-wing
                    put("cannon", "2_81"); // SW-4 Ion Cannon
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("tieFighter", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.LSStartingLocation("4_80"), StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Gold4StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Gold 4", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(2, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getManeuver(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getHyperspeed(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GOLD_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.Y_WING);
        }});
    }

    /** Gold 4 is deployed with Han aboard to Anoat or to Dantooine; three cards are in your Lost Pile. */
    private VirtualTableScenario Deploy(boolean toAnoat) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"), scn.GetLSCard("han"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        var system = toAnoat ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.LSDeployCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("han"));
        scn.LSChooseCard(system);
        return scn;
    }

    private void PassUntilRetrievalOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 6 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"))); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void Gold4MayRetrieveOneForceIfDeployedToAnoat() {
        var scn = Deploy(true);
        PassUntilRetrievalOffered(scn);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSLostPileCount());
    }

    @Test
    public void Gold4RetrievingIsOptional() {
        var scn = Deploy(true);
        PassUntilRetrievalOffered(scn);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card")));
        scn.LSDecline();
        scn.PassAllResponses();
        assertEquals(3, scn.GetLSLostPileCount());
        assertTrue(scn.AwaitingDSDeployPhaseActions());
    }

    @Test
    public void Gold4DoesNotRetrieveIfDeployedElsewhere() {
        var scn = Deploy(false);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertEquals(3, scn.GetLSLostPileCount());
    }

    @Test
    public void Gold4MayAddTwoPilotsOrPassengers() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("lepira"));
        assertEquals(1, scn.GetPassengerCapacity(scn.GetLSCard("card")));
        scn.BoardAsPassenger(scn.GetLSCard("card"), scn.GetLSCard("han"));
        assertEquals(0, scn.GetPassengerCapacity(scn.GetLSCard("card")));
        assertEquals(0, scn.gameState().getAvailablePilotCapacity(scn.game().getModifiersQuerying(), scn.GetLSCard("card"), scn.GetLSCard("luke")));
    }

    /** The Force used to deploy an SW-4 Ion Cannon on this starship. */
    private int GetForceUsedToDeployCannon(String starship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("ywing"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("cannon"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("cannon"));
        scn.LSChooseCard(scn.GetLSCard(starship));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard(starship), scn.GetLSCard("cannon")));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void Gold4SW4IonCannonDeploysFreeAboard() {
        assertEquals(0, GetForceUsedToDeployCannon("card"));
        assertEquals(1, GetForceUsedToDeployCannon("ywing"));
    }

    /** The Force used to fire an SW-4 Ion Cannon aboard this starship. */
    private int GetForceUsedToFireCannon(String starship) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("ywing"), scn.GetDSCard("tieFighter"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetLSCard(starship), scn.GetLSCard("cannon"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("cannon"));
        scn.LSChooseCard(scn.GetDSCard("tieFighter"));
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void Gold4SW4IonCannonFiresFreeAboard() {
        assertEquals(0, GetForceUsedToFireCannon("card"));
        assertEquals(1, GetForceUsedToFireCannon("ywing"));
    }

    private float GetImmunity(String character, boolean asPassenger) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        if (asPassenger) {
            scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
            scn.BoardAsPassenger(scn.GetLSCard("card"), scn.GetLSCard(character));
        }
        else
            scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard(character));
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card"));
    }

    @Test
    public void Gold4IsImmuneToAttritionLessThanFourOnlyWhenMatchingPilotAboard() {
        assertEquals(4, GetImmunity("lepira", false), VirtualTableScenario.epsilon);
        assertEquals(4, GetImmunity("lepira", true), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunity("han", false), VirtualTableScenario.epsilon);
    }
}
