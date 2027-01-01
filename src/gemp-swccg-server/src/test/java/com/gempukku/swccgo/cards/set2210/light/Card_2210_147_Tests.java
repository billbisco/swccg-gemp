package com.gempukku.swccgo.cards.set2210.light;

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
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1210_147 (Anything Goes only). */
public class Card_2210_147_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("stew", "2210_147");
                    put("owen", "1_22");
                    put("cliegg", "217_32"); // Cliegg Lars
                    put("farm", "1_132");
                    put("hydro", "1210_117");
                    put("crop", "1_12");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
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

    @Test
    public void BeruStewStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("stew").getBlueprint();

        assertEquals("Beru Stew", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void BeruStewUsedActivatesOneForceWithoutALars() {
        var scn = GetScenario();
        var stew = scn.GetLSCard("stew");

        scn.StartGame();
        scn.MoveCardsToLSHand(stew);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSFiller(1), scn.GetLSFiller(2));
        scn.SkipToPhase(Phase.DEPLOY);

        int force = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardPlayAvailable(stew, "Activate 1"));
        scn.LSPlayCard(stew, "Activate 1");
        scn.PassAllResponses();

        assertEquals(force + 1, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, stew);
    }

    @Test
    public void BeruStewUsedCountsClieggAsALars() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("cliegg"));
        scn.MoveCardsToLSHand(scn.GetLSCard("stew"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("stew"), "Activate 2"));
    }

    @Test
    public void BeruStewUsedActivatesTwoForceWhenALarsIsOnTable() {
        var scn = GetScenario();
        var stew = scn.GetLSCard("stew");
        var owen = scn.GetLSCard("owen");
        var farm = scn.GetLSCard("farm");

        scn.StartGame();
        scn.MoveLocationToTable(farm);
        scn.MoveCardsToLocation(farm, owen);
        scn.MoveCardsToLSHand(stew);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3));
        scn.SkipToPhase(Phase.DEPLOY);

        int force = scn.GetLSForcePileCount();
        assertTrue(scn.LSCardPlayAvailable(stew, "Activate 2"));
        scn.LSPlayCard(stew, "Activate 2");
        scn.PassAllResponses();

        assertEquals(force + 2, scn.GetLSForcePileCount());
        assertInZone(Zone.USED_PILE, stew);
    }



    @Test
    public void BeruStewUsedAddsDeviceDestinyToTotalPowerDuringBattleAtAFarm() {
        var scn = BattleAtTheFarm(true, false);
        var stew = scn.GetLSCard("stew");
        scn.LSInitiateBattle(scn.GetLSCard("farm"));
        float power = scn.GetLSTotalPower();
        scn.LSPlayCard(stew, "Add device destiny");
        scn.LSChooseCard(scn.GetLSCard("hydro"));
        scn.PassAllResponses();
        assertEquals(power + scn.GetLSCard("hydro").getBlueprint().getDestiny(), scn.GetLSTotalPower(), scn.epsilon);
        assertInZone(Zone.USED_PILE, stew);
    }

    @Test
    public void BeruStewUsedNeedsADeviceOnTheFarmOfTheBattle() {
        var scn = BattleAtTheFarm(false, false);
        scn.LSInitiateBattle(scn.GetLSCard("farm"));
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("stew"), "Activate"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("stew"), "Add device destiny"));
    }

    private VirtualTableScenario BattleAtTheFarm(boolean hydroponics, boolean crop) {
        var scn = GetScenario();
        var farm = scn.GetLSCard("farm");
        scn.StartGame();
        scn.MoveLocationToTable(farm);
        if (hydroponics)
            scn.AttachCardsTo(farm, scn.GetLSCard("hydro"));
        if (crop)
            scn.StackCardsOn(scn.GetLSCard("hydro"), scn.GetLSCard("crop"));
        scn.MoveCardsToLocation(farm, scn.GetLSCard("luke"), scn.GetLSCard("owen"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("stew"));
        scn.SkipToLSTurn(Phase.BATTLE);
        return scn;
    }

    /** Passes optional responses until the card has one to offer the player. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card, String text) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, text))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    /** Both players draw battle destiny: opponent's destiny 5 becomes attrition against you. */
    private void DrawBattleDestinies(VirtualTableScenario scn) {
        scn.LSInitiateBattle(scn.GetLSCard("farm"));
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(4);
        scn.PrepareDSDestiny(5);
        scn.LSChooseYes();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.DSChooseYes();
    }

    @Test
    public void BeruStewLostPlacesACropOutOfPlayToMakeAttritionAgainstYouZero() {
        var scn = BattleAtTheFarm(true, true);
        var stew = scn.GetLSCard("stew");
        DrawBattleDestinies(scn);
        assertTrue(Offered(scn, scn.LS, stew, "Place 'crop' out of play"));
        scn.LSPlayCard(stew, "Place 'crop' out of play");
        scn.PassAllResponses();
        assertEquals(Zone.OUT_OF_PLAY, scn.GetLSCard("crop").getZone());
        assertInZone(Zone.LOST_PILE, stew);
        assertEquals(0, scn.GetUnpaidLSAttrition(), scn.epsilon);
    }

    @Test
    public void BeruStewLostNotPlayedLeavesTheAttrition() {
        var scn = BattleAtTheFarm(true, true);
        DrawBattleDestinies(scn);
        scn.PassAllResponses();
        assertTrue(scn.GetUnpaidLSAttrition() > 0);
        assertInHand(scn.GetLSCard("stew"));
    }

    @Test
    public void BeruStewLostNeedsACrop() {
        var scn = BattleAtTheFarm(true, false);
        DrawBattleDestinies(scn);
        assertFalse(Offered(scn, scn.LS, scn.GetLSCard("stew"), "crop"));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("version", "2210_147");
                    put("current", "1210_147");
                }},
                new HashMap<>() {{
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
    public void BeruStewVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetLSCard("version").getBlueprint();
        var current = scn.GetLSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(icon.name(), current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("USED: Activate 1 Force (2 if a Lars on table). OR During battle at a farm, add the destiny number of your device on this farm to your total power. LOST: During battle at a farm, after battle destiny is drawn, place a 'crop' out of play to make attrition against you = 0.",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1210_147", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }
}
