package com.gempukku.swccgo.cards.set2220.dark;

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
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

/** PC-E1 version of 1220_64 (Anything Goes only). */
public class Card_2220_1064_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("anger", "2220_1064");
                    put("powers", "1_280");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("trooper", "1_194");
                    put("rifle", "1_312");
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
    public void ReleaseYourAngerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("anger").getBlueprint();

        assertEquals("Release Your Anger", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
    add(Icon.LEGACY_BLOCK_2);
}});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ReleaseYourAngerTakesYourPowersAreWeakOldManIntoHand() {
        var scn = GetScenario();
        var anger = scn.GetDSCard("anger");
        var powers = scn.GetDSCard("powers");

        scn.StartGame();
        scn.MoveCardsToDSHand(anger);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(powers);

        assertTrue(scn.DSCardPlayAvailable(anger, "Take Your Powers Are Weak, Old Man into hand"));
        scn.DSPlayCard(anger, "Take Your Powers Are Weak, Old Man into hand");
        scn.PassAllResponses();
        scn.PassCardAndForceUseResponses();
        scn.DSChooseCard(powers);
        scn.PassAllResponses();
        assertInHand(powers);
        assertInZone(Zone.USED_PILE, anger);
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
    public void ReleaseYourAngerIsDestinyPlusTwoForWeaponDestinyOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var anger = scn.GetDSCard("anger");
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("trooper"), scn.GetLSCard("obiwan"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("rifle"));
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.MoveCardsToTopOfDSReserveDeck(anger);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("obiwan"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("obiwan").isHit());
        scn.MoveCardsToTopOfDSReserveDeck(anger);
        scn.SkipToEndOfPowerSegment(true);
        // Vader adds 1 to battle destiny
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    private VirtualTableScenario VaderForfeited(boolean armed) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"), scn.GetLSCard("obiwan"));
        if (armed)
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("anger"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard("vader"));
        if (armed)
            scn.DSChooseCard(scn.GetDSCard("vader"));
        return scn;
    }

    private void TakeBack(String card) {
        var scn = VaderForfeited(true);
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("anger")));
        scn.DSPlayCard(scn.GetDSCard("anger"), "character or lightsaber");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard(card));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard(card));
        assertEquals(card.equals("vader") ? Zone.LOST_PILE : Zone.HAND, scn.GetDSCard("saber").getZone());
    }

    @Test
    public void ReleaseYourAngerTakesLostCharacterBackIntoHand() {
        TakeBack("vader");
    }

    @Test
    public void ReleaseYourAngerTakesLostCharactersLightsaberBackIntoHand() {
        TakeBack("saber");
    }

    @Test
    public void ReleaseYourAngerLostNeedsNoUsableForce() {
        var scn = VaderForfeited(true);
        scn.MoveCardsToTopOfDSUsedPile(scn.GetDSForcePile().toArray(new PhysicalCardImpl[0]));
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("anger")));
    }

    @Test
    public void ReleaseYourAngerNeedsTheLostCharacterToHaveBeenArmed() {
        var scn = VaderForfeited(false);
        assertFalse(Offered(scn, scn.DS, scn.GetDSCard("anger")));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2220_1064");
                    put("current", "1220_64");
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
    public void ReleaseYourAngerVersionHasItsTextAndVersionInfo() {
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
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Destiny +2 when drawn for weapon or lightsaber combat destiny. USED: Take Your Powers Are Weak, Old Man into hand from Reserve Deck; reshuffle. LOST: If you just lost a character armed with a non-[Permanent Weapon] lightsaber, lose 1 Force to take that character (or lightsaber) into hand.",
                card.getGameText());
        assertNotEquals(current.getGameText(), card.getGameText());
        var version = card.getLegacyVersion();
        assertEquals("1220_64", version.currentPrintingId());
        assertEquals("PC-E1", version.label());
        assertEquals(LocalDate.of(2012, 7, 21), version.printedOn());
        assertEquals(LocalDate.of(2013, 4, 27), version.supersededOn());
        assertEquals(GameUtils.getFullName(current) + " [PC-E1]", GameUtils.getFullName(card));
    }
}
