package com.gempukku.swccgo.cards.set3.dark;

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
import com.gempukku.swccgo.logic.actions.TopLevelGameTextAction;
import com.gempukku.swccgo.logic.effects.GoMissingEffect;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_3_108_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "2_3");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("roar", "2_58");
                }},
                new HashMap<>() {{
                    put("mournful", "3_108");
                    put("vader", "1_168");
                    put("saber", "1_324");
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
    public void MournfulRoarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("mournful").getBlueprint();

        assertEquals("Mournful Roar", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Vader battles Chewie and a friend in Dark Side's turn; Light Side forfeits the friend. */
    private VirtualTableScenario ForfeitInBattle(String friend) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), scn.GetLSCard(friend), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("mournful"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(5);
        scn.SkipToDamageSegment(true);
        scn.PassAllResponses();
        scn.PassDamageSegmentActions();
        scn.DSExpectDecision("forfeit (if desired)");
        scn.DSPass();
        assertTrue(scn.AwaitingLSAttritionPayment());
        scn.LSChooseCard(scn.GetLSCard(friend));
        return scn;
    }

    @Test
    public void MournfulRoarDeploysOnChewieWhenHanJustLost() {
        var scn = ForfeitInBattle("han");
        assertTrue(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("mournful")));
        scn.DSPlayCard(scn.GetDSCard("mournful"));
        scn.DSChooseCard(scn.GetLSCard("chewie"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("chewie"), scn.GetDSCard("mournful")));
    }

    @Test
    public void MournfulRoarDoesNotDeployWhenAnotherCharacterJustLost() {
        var scn = ForfeitInBattle("luke");
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("mournful")));
    }

    @Test
    public void MournfulRoarDeploysWhenHanJustBecameMissing() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var han = scn.GetLSCard("han");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("chewie"), han);
        scn.MoveCardsToDSHand(scn.GetDSCard("mournful"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExecuteAdHocEffect(site, new GoMissingEffect(new TopLevelGameTextAction(site, scn.DS, site.getCardId()), han));
        assertTrue(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("mournful")));
    }

    /** Mournful Roar on Chewie, with Han in Light Side's hand. */
    private VirtualTableScenario GetDeployedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"));
        scn.AttachCardsTo(scn.GetLSCard("chewie"), scn.GetDSCard("mournful"));
        scn.MoveCardsToLSHand(scn.GetLSCard("han"), scn.GetLSCard("roar"));
        return scn;
    }

    @Test
    public void MournfulRoarMakesOpponentLoseOneForceAtEndOfEveryPlayersTurn() {
        var scn = GetDeployedScenario();
        for (int turn = 1; turn <= 2; ++turn) {
            scn.SkipToPhase(Phase.DRAW);
            int lost = scn.GetLSLostPileCount();
            int ownLost = scn.GetDSLostPileCount();
            scn.PassDrawActions();
            scn.PassAllResponses();
            assertTrue(scn.AwaitingLSForceLossPayment());
            scn.LSPayRemainingForceLossFromReserveDeck();
            assertEquals(lost + 1, scn.GetLSLostPileCount());
            assertEquals(ownLost, scn.GetDSLostPileCount());
        }
    }

    @Test
    public void MournfulRoarPreventsOpponentFromPlayingWookieeRoar() {
        for (boolean onTable : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            if (onTable) {
                scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"));
                scn.AttachCardsTo(scn.GetLSCard("chewie"), scn.GetDSCard("mournful"));
            }
            scn.MoveCardsToLSHand(scn.GetLSCard("roar"));
            scn.EnsureLSForcePile(4);
            scn.SkipToPhase(Phase.CONTROL);
            scn.DSPass();
            assertTrue(scn.AwaitingLSControlPhaseActions());
            assertEquals(!onTable, scn.LSCardPlayAvailable(scn.GetLSCard("roar")));
        }
    }

    @Test
    public void MournfulRoarIsCanceledWhenHanDeploys() {
        var scn = GetDeployedScenario();
        scn.SkipToPhase(Phase.DRAW);
        scn.PassDrawActions();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSDeployCardAndPassResponses(scn.GetLSCard("han"), scn.GetLSStartingLocation());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("mournful"));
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
}
