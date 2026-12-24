package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_046_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("outflank", "1230_46");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("dagobah", "1_290");
                }},
                10, 10,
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
    public void OutflankStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("outflank").getBlueprint();
        assertEquals("Outflank", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.INTERRUPT); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void OutflankCardStaysInHandUntilPlayed() {
        var scn = GetScenario();
        var card = scn.GetDSCard("outflank");
        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToDSTurn();
        assertEquals(Zone.HAND, card.getZone());
        assertEquals(6, scn.GetDestiny(card), scn.epsilon);
    }

    private static final String RELOCATE = "Relocate character or vehicle to battle";

    /** Luke and Obi-Wan battle a Stormtrooper at Marketplace; Vader is at the named Dark or Light site. */
    private VirtualTableScenario battleInitiated(boolean byOpponent, boolean related, int yourForce, int theirForce) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dagobah"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(related ? scn.GetDSCard("dagobah") : scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("outflank"));
        if (byOpponent) {
            scn.SkipToLSTurn(Phase.CONTROL);
        } else {
            scn.SkipToDSTurn(Phase.CONTROL);
        }
        scn.EnsureDSForcePile(yourForce);
        scn.DrainDSForcePileTo(yourForce);
        scn.EnsureLSForcePile(theirForce);
        scn.DrainLSForcePileTo(theirForce);
        scn.SkipToPhase(Phase.BATTLE);
        if (byOpponent) {
            scn.LSUseCardAction(site, "Initiate battle");
            scn.PassForceUseResponses();
            scn.LSPass();
        } else {
            scn.DSUseCardAction(site, "Initiate battle");
            scn.PassForceUseResponses();
        }
        return scn;
    }

    /** Passes responses until you may play the card; false if that never comes. */
    private boolean mayPlay(VirtualTableScenario scn) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("response")
                && !(scn.DSDecisionAvailable("response") && scn.DSCardPlayAvailable(scn.GetDSCard("outflank"))); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn.DSDecisionAvailable("response") && scn.DSCardPlayAvailable(scn.GetDSCard("outflank"));
    }

    private void playOutflank(VirtualTableScenario scn) {
        scn.DSPlayCard(scn.GetDSCard("outflank"), RELOCATE);
        scn.DSChooseCard(scn.GetDSCard("vader"));
    }

    @Test
    public void OutflankYouMayUseOneForceToRelocateYourCharacterToTheBattle() {
        var scn = battleInitiated(true, true, 1, 2);
        playOutflank(scn);
        scn.DSChoose("You");
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("vader")));
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(1, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, scn.GetDSCard("outflank"));
    }

    @Test
    public void OutflankYouMayMakeOpponentUseOneForceInstead() {
        var scn = battleInitiated(true, true, 1, 2);
        playOutflank(scn);
        scn.DSChoose("Opponent");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(1, scn.GetDSForcePileCount());
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void OutflankOpponentUsesTheForceWhenYouHaveNone() {
        var scn = battleInitiated(true, true, 0, 2);
        playOutflank(scn);
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void OutflankCannotBePlayedWhenNeitherPlayerCanUseForce() {
        var scn = battleInitiated(true, true, 0, 1);
        assertFalse(mayPlay(scn));
    }

    @Test
    public void OutflankCannotRelocateFromAnUnrelatedLocation() {
        var scn = battleInitiated(true, false, 1, 2);
        assertFalse(mayPlay(scn));
    }

    @Test
    public void OutflankCannotBePlayedWhenYouInitiatedTheBattle() {
        var scn = battleInitiated(false, true, 2, 1);
        assertFalse(mayPlay(scn));
    }

    @Test
    public void OutflankNeedsOpponentToHaveMorePower() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dagobah"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetDSCard("dagobah"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("outflank"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(2);
        scn.EnsureDSForcePile(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        assertFalse(mayPlay(scn));
    }
}
