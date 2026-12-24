package com.gempukku.swccgo.cards.set1109.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_009_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("solo", "1109_9");
                    put("xwing", "1_146");
                    put("system", "1_127");
                    put("bith", "1_115");
                    put("bith2", "1_115");
                    put("backdoor", "8_69");
                    put("portal", "6_66");
                    put("filler", "1_28");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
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
        var card = scn.GetLSCard("solo").getBlueprint();
        assertEquals("General Solo", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.LEADER);
            add(Keyword.GENERAL);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.HAN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("solo");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, card);
        assertTrue(card.getZone() == Zone.AT_LOCATION || card.getZone() == Zone.ATTACHED);
    }

    private VirtualTableScenario inBattle(int force) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("solo"), scn.GetDSCard("vader"));
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("bith"), scn.GetLSCard("backdoor"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(force + 1);
        scn.DrainLSForcePileTo(force + 1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void GeneralSoloPlaysAnInterruptFromReserveDeckAndPlacesItOutOfPlay() {
        var scn = inBattle(1);
        var bith = scn.GetLSCard("bith");
        scn.LSUseCardAction(scn.GetLSCard("solo"), "Play an Interrupt");
        scn.PassForceUseResponses();
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("backdoor")));
        scn.LSChooseCard(bith);
        scn.LSChooseCard(scn.GetTopOfLSReserveDeck());
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, bith);
        assertEquals(0, scn.GetLSForcePileCount());
    }

    @Test
    public void GeneralSoloNeedsOneForceToPlayAnInterrupt() {
        var scn = inBattle(0);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("solo"), "Play an Interrupt"));
    }

    @Test
    public void GeneralSoloPlaysNoInterruptOutsideBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("solo"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(1);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("solo"), "Play an Interrupt"));
    }

    @Test
    public void GeneralSoloTakesANonInterruptCardWithDoorInGameTextOncePerTurn() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), solo);
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("backdoor"), scn.GetLSCard("portal"), scn.GetLSCard("filler"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(solo, "Take card into hand");
        assertTrue(selectable(scn, scn.LS, scn.GetLSCard("backdoor")));
        //test1: an Interrupt with "door" in game text
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("portal")));
        //test2: no "door" in game text
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("filler")));
        scn.LSChooseCard(scn.GetLSCard("backdoor"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("backdoor"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(solo, "Take card into hand"));
    }

    @Test
    public void GeneralSoloAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var xwing = scn.GetLSCard("xwing");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("system"));
        scn.MoveCardsToLocation(scn.GetLSCard("system"), xwing);
        int before = scn.GetPower(xwing);
        scn.BoardAsPilot(xwing, scn.GetLSCard("solo"));
        assertEquals(before + 3, scn.GetPower(xwing));
    }
}
