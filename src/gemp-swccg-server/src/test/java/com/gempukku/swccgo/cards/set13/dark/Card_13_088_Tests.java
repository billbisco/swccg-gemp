package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.ForceDrainsMayNotBeCanceledModifier;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_13_088_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21");
                    put("luke", "1_19");
                    put("sense", "1_109");
                }},
                new HashMap<>() {{
                    put("ebb", "13_88");
                    put("vader", "1_168");
                    put("circle", "1_271");
                    put("epicDuel", "5_129");
                    put("stormtrooper", "1_194");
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
    public void TheEbbOfBattleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ebb").getBlueprint();

        assertEquals("The Ebb Of Battle", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TheEbbOfBattleActivatesOneForceAndIsImmuneToSense() {
        var scn = GetScenario();
        var ebb = scn.GetDSCard("ebb");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("obi"));
        scn.MoveCardsToDSHand(ebb);
        scn.MoveCardsToLSHand(scn.GetLSCard("sense"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(ebb);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("sense")));
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, ebb);
    }

    @Test
    public void TheEbbOfBattleAddsOneToYourDuelDestiny() {
        var scn = GetScenario();
        var ebb = scn.GetDSCard("ebb");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("obi"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("epicDuel"));
        scn.MoveCardsToDSHand(ebb, scn.GetDSCard("circle"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        for (int i = 0; i < 2; ++i) {
            scn.PrepareDSDestiny(3);
            scn.PrepareLSDestiny(3);
        }
        scn.DSPlayCard(scn.GetDSCard("circle"), "Initiate epic duel");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetLSCard("obi"));
        assertTrue(Offered(scn, VirtualTableScenario.DS, ebb));
        scn.DSPlayCard(ebb, "Add 1 to duel destiny");
        scn.PassAllResponsesUntil("Choose Force to lose");
        // without the extra 1 the duel would be tied at 12
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("obi"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
    }

    @Test
    public void TheEbbOfBattleCancelsForceDrainOnlyAsCombatCardUnderDarkJedi() {
        for (String holder : new String[]{"vader", "stormtrooper"}) {
            var scn = GetScenario();
            var ebb = scn.GetDSCard("ebb");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard(holder));
            scn.StackCardsFaceDownOn(scn.GetDSCard(holder), ebb);
            ebb.setCombatCard(true);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.CONTROL);
            int lost = scn.GetDSLostPileCount();
            scn.LSForceDrainAt(scn.GetDSStartingLocation());
            assertEquals(holder.equals("vader"), Offered(scn, VirtualTableScenario.DS, ebb));
            if (holder.equals("vader")) {
                scn.DSPlayCard(ebb);
                scn.PassAllResponses();
                assertFalse(scn.IsActiveForceDrain());
                assertFalse(scn.AwaitingDSForceLossPayment());
                assertInZone(Zone.TOP_OF_LOST_PILE, ebb);
                assertEquals(lost + 1, scn.GetDSLostPileCount());
            }
        }
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void TheEbbOfBattleMayNotCancelForceDrainFromHand() {
        var scn = GetScenario();
        var ebb = scn.GetDSCard("ebb");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(ebb);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        assertFalse(Offered(scn, VirtualTableScenario.DS, ebb));
    }

    @Test
    public void TheEbbOfBattleActivatesForceDuringOpponentsTurn() {
        var scn = GetScenario();
        var ebb = scn.GetDSCard("ebb");
        scn.StartGame();
        scn.MoveCardsToDSHand(ebb);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.LSPass();
        scn.DSPlayCard(ebb);
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
    }

    @Test
    public void TheEbbOfBattleDoesNotAddToOpponentsDuelDestiny() {
        var scn = GetScenario();
        var ebb = scn.GetDSCard("ebb");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("obi"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("epicDuel"));
        scn.MoveCardsToDSHand(ebb, scn.GetDSCard("circle"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.CONTROL);
        for (int i = 0; i < 2; ++i) {
            scn.PrepareDSDestiny(3);
            scn.PrepareLSDestiny(3);
        }
        scn.DSPlayCard(scn.GetDSCard("circle"), "Initiate epic duel");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetLSCard("obi"));
        int offers = 0;
        for (int i = 0; i < 80 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (VirtualTableScenario.DS.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(VirtualTableScenario.DS, ebb, ""))
                ++offers;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        // two destinies each: only the two of the Dark Side may be raised
        assertEquals(2, offers);
    }

    @Test
    public void TheEbbOfBattleDoesNotCancelForceDrainThatMayNotBeCanceled() {
        var scn = GetScenario();
        var ebb = scn.GetDSCard("ebb");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.StackCardsFaceDownOn(scn.GetDSCard("vader"), ebb);
        ebb.setCombatCard(true);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.ApplyAdHocModifier(new ForceDrainsMayNotBeCanceledModifier(scn.GetLSCard("luke"), site, VirtualTableScenario.LS));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        assertFalse(Offered(scn, VirtualTableScenario.DS, ebb));
    }

    @Test
    public void TheEbbOfBattleNotPlayableToActivateForceWithoutReserveDeck() {
        var scn = GetScenario();
        var ebb = scn.GetDSCard("ebb");
        scn.StartGame();
        scn.MoveCardsToDSHand(ebb);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(ebb));
        while (scn.GetDSReserveDeckCount() > 0)
            scn.MoveCardsToTopOfDSForcePile(scn.GetTopOfDSReserveDeck());
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(ebb));
    }
}
