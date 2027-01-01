package com.gempukku.swccgo.cards.set2210.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original version of 1210_55 (Anything Goes only). */
public class Card_2210_055_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("collateral", "2210_55");
                    put("trooper", "1_194");
                    put("tarkin", "1_179");
                    put("dewback", "1210_80");
                    put("sergeant", "2_92"); // a trooper and a leader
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
    public void CollateralDamageStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("collateral").getBlueprint();

        assertEquals("Collateral Damage", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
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
    public void CollateralDamageAddsTwoBattleDestinyAndNoOpponentBattleDamageWhenInitiatingWithTrooperAndLeader() {
        var scn = GetScenario();
        var collateral = scn.GetDSCard("collateral");
        var trooper = scn.GetDSCard("trooper");
        var tarkin = scn.GetDSCard("tarkin");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper, tarkin, luke);
        scn.MoveCardsToDSHand(collateral);
        scn.SkipToDSTurn(Phase.BATTLE);

        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        assertTrue(scn.DSDecisionAvailable("Battle just initiated"));
        assertTrue(scn.DSCardPlayAvailable(collateral));
        scn.DSPlayCard(collateral);
        scn.PassAllResponses();

        assertEquals(3, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.DS, false, true));
        assertTrue(scn.game().getModifiersQuerying().isTakesNoBattleDamage(scn.gameState(), scn.LS));
        assertInZone(Zone.USED_PILE, collateral);
    }

    @Test
    public void CollateralDamageIsNotOfferedWithoutTrooperAndLeader() {
        var scn = GetScenario();
        var collateral = scn.GetDSCard("collateral");
        var trooper = scn.GetDSCard("trooper");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, trooper, luke);
        scn.MoveCardsToDSHand(collateral);
        scn.SkipToDSTurn(Phase.BATTLE);

        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(collateral));
    }

    @Test
    public void CollateralDamageIsNotOfferedForOneCharacterThatIsBothTrooperAndLeader() {
        var scn = GetScenario();
        var collateral = scn.GetDSCard("collateral");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("sergeant"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(collateral);
        scn.SkipToDSTurn(Phase.BATTLE);

        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(collateral));
    }

    @Test
    public void CollateralDamageIsNotOfferedWhenOpponentInitiatesTheBattle() {
        var scn = GetScenario();
        var collateral = scn.GetDSCard("collateral");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetDSCard("tarkin"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(collateral);
        scn.SkipToLSTurn(Phase.BATTLE);

        scn.LSUseCardAction(site, "Initiate battle");
        assertFalse(Offered(scn, scn.DS, collateral, null));
        assertTrue(scn.IsBattleStarted());
    }

    @Test
    public void CollateralDamageDeploysDewbackFromReserveDeck() {
        var scn = GetScenario();
        var collateral = scn.GetDSCard("collateral");
        var dewback = scn.GetDSCard("dewback");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSHand(collateral);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.MoveCardsToTopOfDSReserveDeck(dewback);

        assertTrue(scn.DSCardPlayAvailable(collateral, "Deploy Dewback"));
        scn.DSPlayCard(collateral, "Deploy Dewback");
        scn.PassAllResponses();
        scn.DSChooseCard(dewback);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, collateral);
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

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2210_55");
                    put("current", "1210_55");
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
    public void CollateralDamageVersionHasItsTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetDSCard("version").getBlueprint();
        var current = scn.GetDSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(icon.name(), current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("If you just initiated battle where you have at least two characters (one a trooper and the other a leader), add two battle destiny. Opponent takes no battle damage this battle. OR ▼ one Dewback",
                card.getGameText());
        assertEquals(current.getGameText(), card.getGameText()); // the Master List (2013-04-27, the current text) repeats it (batch R8)
        var version = card.getLegacyVersion();
        assertEquals("1210_55", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 7, 21), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }
}
