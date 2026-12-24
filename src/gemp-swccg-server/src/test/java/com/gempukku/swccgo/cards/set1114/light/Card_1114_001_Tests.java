package com.gempukku.swccgo.cards.set1114.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1114_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ackbar", "1114_1");
                    put("homeone", "9_74");
                    put("trap", "5_55");
                    put("redemption", "5_87");
                    put("corvette", "1_140");
                    put("xwing", "1_146");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("star", "1_302");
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

    @Test
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ackbar").getBlueprint();
        assertEquals("Admiral Ackbar", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ADMIRAL);
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.ACKBAR);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.DEATH_STAR_II);
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_14, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ackbar");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, card);
        assertTrue(card.getZone() == Zone.AT_LOCATION || card.getZone() == Zone.ATTACHED);
    }

    private static final String REACT = "Deploy capital starship as 'react' from Reserve Deck";
    private static final String DEPLOY = "Deploy capital starship from Reserve Deck";

    private VirtualTableScenario withSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        return scn;
    }

    @Test
    public void AdmiralAckbarRaisesDestinyOfItsATrapByTwo() {
        var scn = withSystem();
        var trap = scn.GetLSCard("trap");
        int before = scn.GetDestiny(trap);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ackbar"));
        assertEquals(before + 2, scn.GetDestiny(trap));
    }

    /** Destinies you draw in a battle at the system with Ackbar piloting the named capital starship. */
    private int destiniesDrawn(String ship) {
        var scn = withSystem();
        var system = scn.GetLSCard("system");
        scn.MoveCardsToLocation(system, scn.GetLSCard(ship), scn.GetDSCard("star"));
        int before = scn.GetPower(scn.GetLSCard(ship));
        scn.BoardAsPilot(scn.GetLSCard(ship), scn.GetLSCard("ackbar"));
        assertEquals(before + 3, scn.GetPower(scn.GetLSCard(ship)));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassAllResponses();
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void AdmiralAckbarAddsOneBattleDestinyOnlyWhilePilotingAStarCruiser() {
        assertEquals(2, destiniesDrawn("homeone"));
        assertEquals(1, destiniesDrawn("corvette"));
    }

    @Test
    public void AdmiralAckbarDeploysACapitalStarshipToASystemOncePerGame() {
        var scn = withSystem();
        var ackbar = scn.GetLSCard("ackbar");
        var redemption = scn.GetLSCard("redemption");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ackbar);
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToBottomOfLSReserveDeck(redemption, scn.GetLSCard("xwing"));
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(ackbar, DEPLOY);
        assertTrue(selectable(scn, scn.LS, redemption));
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("xwing")));
        scn.LSChooseCard(redemption);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("system"), redemption);
        //for its normal deploy cost
        assertEquals(force - 6, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(ackbar, DEPLOY));
    }

    /** Dark initiates a battle or a Force drain at the system against (or without) your X-wing. */
    private VirtualTableScenario darkActsAtSystem(boolean battle) {
        var scn = withSystem();
        var system = scn.GetLSCard("system");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("ackbar"));
        scn.MoveCardsToLocation(system, scn.GetDSCard("star"));
        if (battle) {
            scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"));
        }
        scn.SkipToDSTurn(Phase.ACTIVATE);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(battle ? Phase.BATTLE : Phase.CONTROL);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("redemption"));
        if (battle) {
            scn.DSUseCardAction(system, "Initiate battle");
        } else {
            scn.DSForceDrainAt(system);
        }
        scn.PassForceUseResponses();
        scn.DSPass();
        return scn;
    }

    private void reactsWithRedemption(VirtualTableScenario scn) {
        scn.LSUseCardAction(scn.GetLSCard("ackbar"), REACT);
        scn.LSChooseCard(scn.GetLSCard("redemption"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("system"), scn.GetLSCard("redemption"));
    }

    @Test
    public void AdmiralAckbarDeploysACapitalStarshipAsAReactToABattle() {
        var scn = darkActsAtSystem(true);
        reactsWithRedemption(scn);
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("redemption")));
    }

    @Test
    public void AdmiralAckbarDeploysACapitalStarshipAsAReactToAForceDrain() {
        reactsWithRedemption(darkActsAtSystem(false));
    }
}
