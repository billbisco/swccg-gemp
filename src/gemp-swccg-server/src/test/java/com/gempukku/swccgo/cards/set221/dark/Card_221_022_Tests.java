package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_022_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wedge", "15_16"); // Wedge
                    put("ben", "15_9"); // Old Ben Kenobi
                    put("control", "4_48"); // Control, cancels a Force drain
                }},
                new HashMap<>() {{
                    put("scan", "221_22"); // Hyperwave Scan (V)
                    put("tagge", "1_178"); // General Tagge, forfeit +1 for each Imperial trooper present
                    put("trooper", "1_194"); // Stormtrooper
                    put("bunker", "8_160"); // Endor: Bunker, no battleground
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HyperwaveScanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scan").getBlueprint();
        assertEquals("Hyperwave Scan", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.A_NEW_HOPE);
            add(Icon.VIRTUAL_SET_21);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void HyperwaveScanDeploysOnAnyLocation() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.MoveCardsToDSHand(scn.GetDSCard("scan"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("scan"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetLSStartingLocation(), scn.GetDSCard("bunker")));
        scn.DSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSStartingLocation(), scn.GetDSCard("scan")));
    }

    /** Dark Side Force drains at this site with or without the Effect there; may Light Side play Control to cancel it? */
    private boolean MayCancelForceDrain(boolean battleground, boolean effect) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        var site = battleground ? scn.GetLSStartingLocation() : scn.GetDSCard("bunker");
        scn.MoveCardsToLocation(site, scn.GetDSCard("tagge"));
        if (effect)
            scn.AttachCardsTo(site, scn.GetDSCard("scan"));
        scn.MoveCardsToLSHand(scn.GetLSCard("control"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        for (int i = 0; i < 6 && !scn.LSDecisionAvailable("initiated"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSExpectDecision("initiated");
        return scn.LSCardPlayAvailable(scn.GetLSCard("control"));
    }

    @Test
    public void HyperwaveScanKeepsOpponentFromCancelingYourForceDrainsAtSameBattleground() {
        assertTrue(MayCancelForceDrain(true, false));
        assertFalse(MayCancelForceDrain(true, true));
    }

    @Test
    public void HyperwaveScanProtectsOnlyYourForceDrainsAtSameBattlegroundFromReduction() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var bunker = scn.GetDSCard("bunker");
        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.AttachCardsTo(site, scn.GetDSCard("scan"));
        var query = scn.game().getModifiersQuerying();
        assertTrue(query.cantReduceForceDrainAtLocation(scn.gameState(), site, null, scn.LS, scn.DS));
        assertFalse(query.cantReduceForceDrainAtLocation(scn.gameState(), site, null, scn.DS, scn.LS));
        assertFalse(query.cantReduceForceDrainAtLocation(scn.gameState(), scn.GetLSStartingLocation(), null, scn.LS, scn.DS));
        scn.AttachCardsTo(bunker, scn.GetDSCard("scan"));
        assertFalse(query.cantReduceForceDrainAtLocation(scn.gameState(), bunker, null, scn.LS, scn.DS));
        assertFalse(query.cantReduceForceDrainAtLocation(scn.gameState(), site, null, scn.LS, scn.DS));
    }

    /** The player battles at the Marketplace with the Effect at one of the starting locations; stops at the responses to the battle just initiated. */
    private VirtualTableScenario InitiateBattle(boolean dark, boolean effectHere) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.AttachCardsTo(effectHere ? site : scn.GetLSStartingLocation(), scn.GetDSCard("scan"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("tagge"), scn.GetDSCard("trooper"), scn.GetLSCard("wedge"), scn.GetLSCard("ben"));
        if (dark)
            scn.SkipToPhase(Phase.CONTROL);
        else
            scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        int force = dark ? scn.GetDSForcePileCount() : scn.GetLSForcePileCount();
        if (dark)
            scn.DSInitiateBattle(site);
        else
            scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 6 && !scn.DSDecisionAvailable("initiated") && !scn.AwaitingDSWeaponsSegmentActions() && !scn.AwaitingLSWeaponsSegmentActions(); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(dark && effectHere ? force : force - 1, dark ? scn.GetDSForcePileCount() : scn.GetLSForcePileCount());
        return scn;
    }

    private boolean MayDrawTopCard(VirtualTableScenario scn) {
        return scn.DSDecisionAvailable("initiated") && scn.DSActionAvailable("Draw top card of Reserve Deck");
    }

    @Test
    public void HyperwaveScanLetsYouBattleHereForFreeAndDrawTopCardOfReserveDeck() {
        var scn = InitiateBattle(true, true);
        assertTrue(MayDrawTopCard(scn));
        var top = scn.GetTopOfDSReserveDeck();
        int hand = scn.GetDSHandCount();
        scn.DSUseCardAction(scn.GetDSCard("scan"), "Draw top card of Reserve Deck");
        scn.PassAllResponses();
        assertInHand(top);
        assertEquals(hand + 1, scn.GetDSHandCount());
    }

    @Test
    public void HyperwaveScanDrawIsOptional() {
        var scn = InitiateBattle(true, true);
        int hand = scn.GetDSHandCount();
        scn.DSPass();
        scn.PassAllResponses();
        assertEquals(hand, scn.GetDSHandCount());
    }

    @Test
    public void HyperwaveScanDoesNotHelpInBattleElsewhereOrInitiatedByOpponent() {
        assertFalse(MayDrawTopCard(InitiateBattle(true, false)));
        assertFalse(MayDrawTopCard(InitiateBattle(false, true)));
    }

    @Test
    public void HyperwaveScanKeepsForfeitValuesHereFromBeingIncreased() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var tagge = scn.GetDSCard("tagge");
        scn.StartGame();
        scn.MoveCardsToLocation(site, tagge, scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSStartingLocation(), scn.GetDSCard("scan"));
        assertEquals(5, scn.GetForfeit(tagge));
        scn.AttachCardsTo(site, scn.GetDSCard("scan"));
        assertEquals(4, scn.GetForfeit(tagge));
    }

    @Test
    public void HyperwaveScanKeepsTotalBattleDestinyOfBothPlayersHereFromBeingIncreased() {
        for (boolean here : new boolean[] {true, false}) {
            var scn = InitiateBattle(true, here);
            var query = scn.game().getModifiersQuerying();
            for (String player : new String[] {scn.DS, scn.LS}) {
                assertEquals(here, query.mayNotIncreaseTotalBattleDestiny(scn.gameState(), player, scn.DS));
                assertEquals(here, query.mayNotIncreaseTotalBattleDestiny(scn.gameState(), player, scn.LS));
            }
        }
    }
}
