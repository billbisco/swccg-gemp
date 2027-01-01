package com.gempukku.swccgo.cards.set2220.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2220_139_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("away", "2220_139");
                    put("rifle", "1_152");
                    put("luke", "1_19");
                    put("leia", "108_2");
                    put("rifle2", "1_153");
                    put("rifle3", "1_154");
                    put("rifle4", "1_155");
                    put("rifle5", "1_156");
                    put("rifle6", "1_157");
                }},
                new HashMap<>() {{
                    put("fett", "108_5");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("sense", "1_267");
                    put("trooper", "1_194");
                    put("darkrifle", "1_317");
                }},
                30, 30,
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
    public void AwayPutYourWeaponStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("away").getBlueprint();

        assertEquals("Away Put Your Weapon", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.INTERRUPT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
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

    private VirtualTableScenario DarkFires(String shooter, String weapon) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(scn.GetLSCard("away"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard(shooter));
        if (!weapon.equals(shooter))
            scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard(weapon));
        scn.DSActivateForceCheat(5);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard(weapon), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void AwayPutYourWeaponUsedSubtractsThreeFromOpponentsPermanentWeaponDestiny() {
        var scn = DarkFires("fett", "fett");
        assertTrue(Offered(scn, scn.LS, scn.GetLSCard("away")));
        scn.LSPlayCard(scn.GetLSCard("away"), "Subtract 3 from weapon destiny");
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("sense")));
        scn.PassAllResponses();
        // 6 - 3 + 1 is not more than Luke's defense value of 4
        assertFalse(scn.GetLSCard("luke").isHit());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("away"));
    }

    @Test
    public void AwayPutYourWeaponUsedMayBeDeclined() {
        var scn = DarkFires("fett", "fett");
        assertTrue(Offered(scn, scn.LS, scn.GetLSCard("away")));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isHit());
        assertInHand(scn.GetLSCard("away"));
    }

    @Test
    public void AwayPutYourWeaponUsedIgnoresDestinyOfLightsaberCard() {
        var scn = DarkFires("vader", "saber");
        assertFalse(Offered(scn, scn.LS, scn.GetLSCard("away")));
        assertTrue(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void AwayPutYourWeaponUsedIgnoresYourOwnPermanentWeapon() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(scn.GetLSCard("away"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetDSCard("trooper"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(scn.GetLSCard("leia"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        assertFalse(Offered(scn, scn.LS, scn.GetLSCard("away")));
        assertTrue(scn.GetDSCard("trooper").isHit());
    }

    /** The first rifles of yours in Lost Pile, with one other card. */
    private VirtualTableScenario RiflesInLostPile(int count) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("away"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("luke"));
        for (int i = 1; i <= count; i++)
            scn.MoveCardsToTopOfLSLostPile(Rifle(scn, i));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    private PhysicalCardImpl Rifle(VirtualTableScenario scn, int number) {
        return scn.GetLSCard(number == 1 ? "rifle" : "rifle" + number);
    }

    /** Plays the Lost function for the given number of weapons; stops where the first of them is retrieved to. */
    private void PlayLost(VirtualTableScenario scn, int amount) {
        scn.LSPlayCard(scn.GetLSCard("away"), "Retrieve up to 5 weapons");
        scn.PassAllResponses();
        scn.LSDecided("");
        scn.LSDecided(amount);
        scn.PassAllResponses();
    }

    private void Retrieve(VirtualTableScenario scn, int rifle) {
        scn.LSChooseCard(Rifle(scn, rifle));
        scn.PassAllResponses();
    }

    @Test
    public void AwayPutYourWeaponLostRetrievesFiveWeaponsAndNoOtherCard() {
        var scn = RiflesInLostPile(6);
        PlayLost(scn, 5);
        assertEquals(6, scn.LSGetSelectableCount());
        for (int i = 1; i <= 5; i++) {
            Retrieve(scn, i);
            scn.LSChooseOption("Used Pile");
            scn.PassAllResponses();
        }
        assertInZone(Zone.USED_PILE, Rifle(scn, 1), Rifle(scn, 2), Rifle(scn, 3), Rifle(scn, 4), Rifle(scn, 5));
        assertInZone(Zone.LOST_PILE, Rifle(scn, 6), scn.GetLSCard("luke"), scn.GetLSCard("away"));
    }

    @Test
    public void AwayPutYourWeaponLostTakesOnlyOneRetrievedCardIntoHand() {
        var scn = RiflesInLostPile(3);
        PlayLost(scn, 3);
        Retrieve(scn, 1);
        scn.LSChooseOption("Used Pile");
        scn.PassAllResponses();
        Retrieve(scn, 2);
        scn.LSChooseOption("Hand");
        scn.PassAllResponses();
        Retrieve(scn, 3);
        assertInZone(Zone.USED_PILE, Rifle(scn, 1), Rifle(scn, 3));
        assertInHand(Rifle(scn, 2));
    }

    @Test
    public void AwayPutYourWeaponLostMayRetrieveFewerWeapons() {
        var scn = RiflesInLostPile(3);
        PlayLost(scn, 1);
        Retrieve(scn, 2);
        scn.LSChooseOption("Hand");
        scn.PassAllResponses();
        assertInHand(Rifle(scn, 2));
        assertInZone(Zone.LOST_PILE, Rifle(scn, 1), Rifle(scn, 3));
    }

    @Test
    public void AwayPutYourWeaponLostIsNotImmuneToSense() {
        var scn = RiflesInLostPile(1);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.DSActivateForceCheat(3);
        scn.LSPlayCard(scn.GetLSCard("away"), "Retrieve up to 5 weapons");
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("sense")));
    }

    @Test
    public void AwayPutYourWeaponLostIsOncePerGame() {
        var scn = RiflesInLostPile(2);
        PlayLost(scn, 1);
        Retrieve(scn, 1);
        scn.LSChooseOption("Used Pile");
        scn.PassAllResponses();
        scn.MoveCardsToLSHand(scn.GetLSCard("away"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("away")));
    }
}
