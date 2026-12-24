package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1109_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alien", "1_4");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("tyranny", "1109_38");
                    put("thrawn", "10_40");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("order", "8_123");
                    put("dsalien", "1_177");
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                    put("filler", "1_227");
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tyranny").getBlueprint();
        assertEquals("Imperial Tyranny", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{ add(CardType.INTERRUPT); }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** Passes optional responses until the card has one to offer the player. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void ImperialTyrannyDeploysEmpiresNewOrderFromReserveDeck() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("tyranny"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("filler"), scn.GetDSCard("order"));
        scn.DSPlayCard(scn.GetDSCard("tyranny"), "Deploy Empire's New Order");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("order"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("order"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("tyranny"));
    }

    private VirtualTableScenario DarkWinsBattle(String winner) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard(winner), scn.GetDSCard("dsalien"), scn.GetDSCard("trooper"), scn.GetLSCard("alien"), scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tyranny"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToEndOfPowerSegment(false);
        return scn;
    }

    @Test
    public void ImperialTyrannyPlacesAlienOutOfPlayWhenVaderWinsBattleAtSameSite() {
        var scn = DarkWinsBattle("vader");
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("tyranny")));
        scn.DSPlayCard(scn.GetDSCard("tyranny"), "alien out of play");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("alien"), scn.GetDSCard("dsalien")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetLSCard("rebel"), scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetLSCard("alien"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("alien"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("tyranny"));
    }

    @Test
    public void ImperialTyrannyNeedsVaderToWinTheBattle() {
        var scn = DarkWinsBattle("thrawn");
        assertFalse(Offered(scn, scn.DS, scn.GetDSCard("tyranny")));
    }

    private VirtualTableScenario BattleInitiated(boolean weaponThere) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard(weaponThere ? "vader" : "trooper"), scn.GetDSCard(weaponThere ? "saber" : "rifle"));
        scn.MoveCardsToDSHand(scn.GetDSCard("tyranny"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSCard("filler"), scn.GetDSCard("order"));
        scn.DSInitiateBattle(site);
        return scn;
    }

    @Test
    public void ImperialTyrannyPlacesTopLostCardOnReserveDeckWhenBattleInitiatedWithYourCharacterWeapon() {
        var scn = BattleInitiated(true);
        scn.DSPlayCard(scn.GetDSCard("tyranny"), "top Lost Pile card");
        scn.PassAllResponses();
        assertEquals(scn.GetDSCard("order"), scn.GetTopOfDSReserveDeck());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("filler"), scn.GetDSCard("tyranny"));
    }

    @Test
    public void ImperialTyrannyNeedsCharacterWeaponWhereBattleWasInitiated() {
        var scn = BattleInitiated(false);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("tyranny")));
    }
}
