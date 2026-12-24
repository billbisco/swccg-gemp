package com.gempukku.swccgo.cards.set1105.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1105_035_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("tattoo", "1105_35");
                    put("boba", "5_91");
                    put("bobaPermanent", "108_5");
                    put("rifle", "1_312");
                    put("trooper", "1_194");
                    put("stinger", "10_49");
                    put("tie", "1_304");
                    put("system", "1_282");
                    put("rifle2", "1_312");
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
    public void DesilijicTattooStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("tattoo").getBlueprint();

        assertEquals("Desilijic Tattoo", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DesilijicTattooDeploysOnTable() {
        var scn = GetScenario();
        var tattoo = scn.GetDSCard("tattoo");

        scn.StartGame();
        scn.MoveCardsToDSHand(tattoo);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(tattoo));
        scn.DSDeployCard(tattoo);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, tattoo);
    }

    @Test
    public void DesilijicTattooMakesBountyHuntersDefenseValuePlusOneAndForfeitPlusTwo() {
        var scn = GetScenario();
        var tattoo = scn.GetDSCard("tattoo");
        var boba = scn.GetDSCard("boba");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, boba);
        int defense = scn.GetDefense(boba);
        int forfeit = scn.GetForfeit(boba);
        scn.MoveCardsToDSSideOfTable(tattoo);
        assertEquals(defense + 1, scn.GetDefense(boba));
        assertEquals(forfeit + 2, scn.GetForfeit(boba));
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
    public void DesilijicTattooRaisesYourIndependentStarships() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("stinger"), scn.GetDSCard("tie"));
        int defense = scn.GetDefense(scn.GetDSCard("stinger"));
        int tieDefense = scn.GetDefense(scn.GetDSCard("tie"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("tattoo"));
        assertEquals(defense + 1, scn.GetDefense(scn.GetDSCard("stinger")));
        assertEquals(6, scn.GetForfeit(scn.GetDSCard("stinger")));
        assertEquals(tieDefense, scn.GetDefense(scn.GetDSCard("tie")));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("tie")));
    }

    private VirtualTableScenario HitLuke(String shooter, boolean weaponCard) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("tattoo"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard(shooter));
        if (weaponCard)
            scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard("rifle"));
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(weaponCard ? scn.GetDSCard("rifle") : scn.GetDSCard(shooter), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void DesilijicTattooPunishesCharacterHitByBountyHuntersWeapon() {
        var scn = HitLuke("boba", true);
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("tattoo")));
        var top = scn.GetTopOfLSReserveDeck();
        int forfeit = scn.GetForfeit(scn.GetLSCard("luke"));
        scn.DSUseCardAction(scn.GetDSCard("tattoo"));
        scn.PassAllResponses();
        assertEquals(Math.max(0, forfeit - 2), scn.GetForfeit(scn.GetLSCard("luke")));
        assertInZone(Zone.LOST_PILE, top);
    }

    @Test
    public void DesilijicTattooIgnoresHitByPermanentWeapon() {
        var scn = HitLuke("bobaPermanent", false);
        assertFalse(Offered(scn, scn.DS, scn.GetDSCard("tattoo")));
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void DesilijicTattooIgnoresHitByCharacterWhoIsNotBountyHunter() {
        var scn = HitLuke("trooper", true);
        assertFalse(Offered(scn, scn.DS, scn.GetDSCard("tattoo")));
        assertTrue(scn.GetLSCard("luke").isHit());
    }
}
