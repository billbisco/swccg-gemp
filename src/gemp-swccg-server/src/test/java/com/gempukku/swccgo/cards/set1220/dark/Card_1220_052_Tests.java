package com.gempukku.swccgo.cards.set1220.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("dodonna", "1_10");
                    put("trap", "5_55");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper2", "1_194");
                    put("trooper", "1_194");
                    put("rack", "1_211");
                    put("vane", "5_127");
                    put("bait", "1220_52");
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
    public void WereTheBaitStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bait").getBlueprint();

        assertEquals("We're The Bait", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(7, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void WereTheBaitDeploysOnTable() {
        var scn = GetScenario();
        var bait = scn.GetDSCard("bait");

        scn.StartGame();
        scn.MoveCardsToDSHand(bait);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(bait));
        scn.DSPlayCard(bait);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, bait);
    }

    private static final String DEPLOY = "Deploy Effect from Reserve Deck";

    private VirtualTableScenario withBait(int force) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bait"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSCard("vane"), scn.GetDSCard("rack"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(force);
        scn.DrainDSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void WereTheBaitDeploysABespinOrCloudCityEffectForOneForceOncePerGame() {
        var scn = withBait(3);
        var bait = scn.GetDSCard("bait");
        scn.DSUseCardAction(bait, DEPLOY);
        scn.PassForceUseResponses();
        assertTrue(selectable(scn, scn.DS, scn.GetDSCard("vane")));
        assertFalse(selectable(scn, scn.DS, scn.GetDSCard("rack")));
        scn.DSChooseCard(scn.GetDSCard("vane"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("vane"));
        assertEquals(2, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(bait, DEPLOY));
    }

    @Test
    public void WereTheBaitNeedsOneForceToDeployAnEffect() {
        var scn = withBait(0);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("bait"), DEPLOY));
    }

    /** Dark side initiates a battle at Chasm Walkway; Light side holds It's A Trap! and 3 Force. */
    private boolean opponentMayPlayItsATrap(boolean withBait) {
        var scn = GetScenario();
        scn.StartGame();
        if (withBait) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bait"));
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"));
        scn.MoveCardsToLSHand(scn.GetLSCard("trap"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetLSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSPass();
        return scn.LSCardPlayAvailable(scn.GetLSCard("trap"));
    }

    @Test
    public void WereTheBaitStopsItsATrap() {
        assertTrue(opponentMayPlayItsATrap(false));
        assertFalse(opponentMayPlayItsATrap(true));
    }

    /** Your trooper loses a battle against the named Rebel at Cloud City or at Marketplace. */
    private VirtualTableScenario afterBattleWonBy(String rebel, boolean onCloudCity) {
        var scn = GetScenario();
        var site = onCloudCity ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bait"));
        scn.MoveCardsToLocation(site, scn.GetLSCard(rebel), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassForceUseResponses();
        scn.PassAllResponses();
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void WereTheBaitGoesToUsedPileWhenLukeWinsABattleOnCloudCity() {
        var scn = afterBattleWonBy("luke", true);
        assertTrue(scn.LSWonBattle());
        assertTrue(scn.GetDSUsedPile().contains(scn.GetDSCard("bait")));
    }

    @Test
    public void WereTheBaitStaysWhenLukeWinsElsewhere() {
        var scn = afterBattleWonBy("luke", false);
        assertTrue(scn.LSWonBattle());
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("bait"));
    }

    @Test
    public void WereTheBaitStaysWhenAnotherRebelWinsOnCloudCity() {
        var scn = afterBattleWonBy("dodonna", true);
        assertTrue(scn.LSWonBattle());
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("bait"));
    }

    /** Whether the player may choose the card in the current decision; a searched pile also displays cards that may not be chosen. */
    private boolean selectable(VirtualTableScenario scn, String playerId, PhysicalCardImpl card) {
        String[] displayed = scn.GetADParam(playerId, "blueprintId");
        String[] selectable = scn.GetADParam(playerId, "selectable");
        if (displayed == null || selectable == null) {
            return scn.HasCardChoiceAvailable(playerId, card);
        }
        for (int i = 0; i < displayed.length; i++) {
            if (displayed[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }
}
