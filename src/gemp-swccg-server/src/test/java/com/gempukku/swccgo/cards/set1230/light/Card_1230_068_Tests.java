package com.gempukku.swccgo.cards.set1230.light;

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

public class Card_1230_068_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("solo", "1230_68");
                    put("luke", "1_19");
                    put("cocky", "1_76");
                    put("trooper4", "7_51");
                    put("portal", "6_66");
                    put("ywing", "1_147");
                    put("system", "1_127");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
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
    public void GeneralSoloStatsIconsAndKeywordsAreCorrect() {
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
            add(Icon.ENDOR);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void GeneralSoloAddsThreeToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var system = scn.GetLSCard("system");
        var ywing = scn.GetLSCard("ywing");
        scn.StartGame();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(system, ywing);
        int power = scn.GetPower(ywing);
        scn.BoardAsPilot(ywing, scn.GetLSCard("solo"));
        scn.SkipToLSTurn();
        assertEquals(power + 3, scn.GetPower(ywing));
    }

    private void battleWithSolo(VirtualTableScenario scn, int force) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("solo"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(force + 1);
        scn.DrainLSForcePileTo(force + 1);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("cocky"));
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
    }

    @Test
    public void GeneralSoloPlaysAnInterruptFromReserveDeckDuringBattleThenPlacesItOutOfPlay() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var cocky = scn.GetLSCard("cocky");
        battleWithSolo(scn, 2);
        int destiny = scn.GetLSBattleDestinyCount();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(solo, "Play an Interrupt");
        scn.PassAllResponses();
        scn.LSChooseCard(cocky);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, cocky);
        assertEquals(destiny + 2, scn.GetLSBattleDestinyCount());
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void GeneralSoloNeedsOneForceToPlayAnInterrupt() {
        var scn = GetScenario();
        battleWithSolo(scn, 0);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("solo"), "Play an Interrupt"));
    }

    @Test
    public void GeneralSoloDoesNotPlayAnInterruptOutsideBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("solo"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("solo"), "Play an Interrupt"));
    }

    @Test
    public void GeneralSoloTakesANonInterruptCardWithDoorInGameTextOncePerTurn() {
        var scn = GetScenario();
        var solo = scn.GetLSCard("solo");
        var trooper = scn.GetLSCard("trooper4");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), solo);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("portal"), scn.GetLSCard("luke"), trooper);
        scn.LSUseCardAction(solo, "Take card into hand");
        scn.PassAllResponses();
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("portal")));
        assertFalse(selectable(scn, scn.LS, scn.GetLSCard("luke")));
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertInHand(trooper);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(solo, "Take card into hand"));
    }

    /** The card search shows the whole Reserve Deck; is this card one that may be chosen? */
    private boolean selectable(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        String[] shown = scn.GetADParam(player, "blueprintId");
        String[] selectable = scn.GetADParam(player, "selectable");
        for (int i = 0; i < shown.length; i++) {
            if (shown[i].equals(card.getBlueprintId(true)) && Boolean.parseBoolean(selectable[i])) {
                return true;
            }
        }
        return false;
    }
}
