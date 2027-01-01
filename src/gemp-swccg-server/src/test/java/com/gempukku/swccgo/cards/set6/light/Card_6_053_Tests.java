package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Bargaining Table */
public class Card_6_053_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "6_53"); // Bargaining Table
                    put("alien", "2_6"); // Corellian
                    put("alien2", "2_6"); // Corellian
                    put("unique", "6_25"); // Laudica
                    put("other", "1_28"); // Rebel Trooper
                    put("luke", "1_19"); // Luke Skywalker
                    put("alterLS", "1_71"); // Alter
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("alterDS", "1_234"); // Alter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BargainingTableStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Bargaining Table", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side drains at both sites with one character at each; Bargaining Table is on table and your hand holds these cards. */
    private VirtualTableScenario GetDrainScenario(PhysicalCardImpl[] hand, VirtualTableScenario scn) {
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(5));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSFiller(6));
        scn.MoveCardsToLSHand(hand);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void BargainingTableCancelsAForceDrainByPlacingANonUniqueAlienHere() {
        var scn = GetScenario();
        var alien = scn.GetLSCard("alien");
        GetDrainScenario(new PhysicalCardImpl[]{alien, scn.GetLSCard("alien2"), scn.GetLSCard("unique"), scn.GetLSCard("other")}, scn);
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Cancel Force drain");
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("unique")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("other")));
        scn.LSChooseCard(alien);
        scn.PassAllResponses();
        assertFalse(scn.IsActiveForceDrain());
        assertEquals(lost, scn.GetLSLostPileCount());
        assertTrue(scn.IsStackedOn(scn.GetLSCard("card"), alien));
    }

    @Test
    public void BargainingTableCancelsOnlyOneForceDrainPerTurn() {
        var scn = GetScenario();
        GetDrainScenario(new PhysicalCardImpl[]{scn.GetLSCard("alien"), scn.GetLSCard("alien2")}, scn);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Cancel Force drain");
        scn.LSChooseCard(scn.GetLSCard("alien"));
        scn.PassAllResponses();
        scn.LSPass();
        scn.DSForceDrainAt(scn.GetLSStartingLocation());
        scn.LSExpectDecision("FORCE_DRAIN_INITIATED");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void BargainingTableCancelingAForceDrainIsOptional() {
        var scn = GetScenario();
        GetDrainScenario(new PhysicalCardImpl[]{scn.GetLSCard("alien")}, scn);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Cancel Force drain"));
        scn.LSDecline();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSForceLossPayment());
        assertInZone(Zone.HAND, scn.GetLSCard("alien"));
    }

    @Test
    public void BargainingTableMayNotCancelAForceDrainWithoutANonUniqueAlienInHand() {
        var scn = GetScenario();
        GetDrainScenario(new PhysicalCardImpl[]{scn.GetLSCard("unique"), scn.GetLSCard("other")}, scn);
        scn.LSExpectDecision("FORCE_DRAIN_INITIATED");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void BargainingTableAliensDeployFromHereAsIfFromHand() {
        var scn = GetScenario();
        var alien = scn.GetLSCard("alien");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.StackCardsOn(scn.GetLSCard("card"), alien);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(alien);
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), alien);
        assertEquals(1, force - scn.GetLSForcePileCount());
    }

    /** This player cancels Bargaining Table with Alter while two cards are here. */
    private VirtualTableScenario GetAlterScenario(boolean byOpponent) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("card"));
        scn.StackCardsOn(scn.GetLSCard("card"), scn.GetLSCard("alien"), scn.GetLSCard("alien2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        var alter = byOpponent ? scn.GetDSCard("alterDS") : scn.GetLSCard("alterLS");
        scn.MoveCardsToHand(alter);
        scn.PrepareLSDestiny(1);
        scn.PrepareDSDestiny(1);
        if (byOpponent) {
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.PrepareDSDestiny(1);
            scn.DSPlayCard(alter);
            scn.DSChooseCard(scn.GetLSCard("card"));
            scn.DSChooseCard(scn.GetDSCard("vader"));
        }
        else {
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.PrepareLSDestiny(1);
            scn.LSPlayCard(alter);
            scn.LSChooseCard(scn.GetLSCard("card"));
            scn.LSChooseCard(scn.GetLSCard("luke"));
        }
        return scn;
    }

    private void PassUntilDeployingForFreeIsOffered(VirtualTableScenario scn) {
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"))); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void BargainingTableAliensHereMayDeployForFreeIfCanceledByOpponent() {
        var scn = GetAlterScenario(true);
        PassUntilDeployingForFreeIsOffered(scn);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("alien"));
        scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.LSDecline();
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("alien"));
        assertEquals(force, scn.GetLSForcePileCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"), scn.GetLSCard("alien2"));
    }

    @Test
    public void BargainingTableAliensHereMayNotDeployForFreeIfCanceledByYou() {
        var scn = GetAlterScenario(false);
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("alien"));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("card"), scn.GetLSCard("alien"), scn.GetLSCard("alien2"));
    }
}
