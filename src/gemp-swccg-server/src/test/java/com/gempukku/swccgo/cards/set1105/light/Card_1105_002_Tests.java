package com.gempukku.swccgo.cards.set1105.light;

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

public class Card_1105_002_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("away", "1105_2");
                    put("rifle", "1_152");
                    put("luke", "1_19");
                    put("leia", "108_2");
                    put("rifle2", "1_153");
                    put("rifle3", "1_153");
                    put("rifle4", "1_153");
                    put("rifle5", "1_153");
                    put("rifle6", "1_153");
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
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void AwayPutYourWeaponLostPlacesWeaponsFromLostPileInUsedPile() {
        var scn = GetScenario();
        var away = scn.GetLSCard("away");
        var rifle = scn.GetLSCard("rifle");

        scn.StartGame();
        scn.MoveCardsToLSHand(away);
        scn.MoveCardsToTopOfLSLostPile(rifle);
        scn.SkipToLSTurn(Phase.CONTROL);

        assertTrue(scn.LSCardPlayAvailable(away, "Place weapons in Used Pile"));
        scn.LSPlayCard(away, "Place weapons in Used Pile");
        scn.PassAllResponses();
        scn.PassCardAndForceUseResponses();
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, rifle);
        assertInZone(Zone.LOST_PILE, away);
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

    /** Your rifles 1 to inLostPile in Lost Pile, the next ones carried by Luke and Leia; opponent has a rifle in both places. */
    private VirtualTableScenario Weapons(int inLostPile, int onTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("away"));
        scn.MoveCardsToDSHand(scn.GetDSCard("sense"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("darkrifle"));
        for (int i = 1; i <= inLostPile + onTable; i++) {
            if (i <= inLostPile)
                scn.MoveCardsToTopOfLSLostPile(Rifle(scn, i));
            else
                scn.AttachCardsTo(scn.GetLSCard(i % 2 == 0 ? "luke" : "leia"), Rifle(scn, i));
        }
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    private PhysicalCardImpl Rifle(VirtualTableScenario scn, int number) {
        return scn.GetLSCard(number == 1 ? "rifle" : "rifle" + number);
    }

    @Test
    public void AwayPutYourWeaponLostPlacesAllYourWeaponsFromLostPileAndTable() {
        var scn = Weapons(2, 2);
        scn.LSPlayCard(scn.GetLSCard("away"), "Place weapons in Used Pile");
        scn.PassAllResponses();
        scn.LSChooseOption("Lost Pile and table");
        scn.PassAllResponses();
        scn.LSChooseCard(Rifle(scn, 3));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, Rifle(scn, 1), Rifle(scn, 2), Rifle(scn, 3), Rifle(scn, 4));
        assertInZone(Zone.ATTACHED, scn.GetDSCard("darkrifle"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("away"));
    }

    @Test
    public void AwayPutYourWeaponLostMayLeaveWeaponsOnTable() {
        var scn = Weapons(2, 2);
        scn.LSPlayCard(scn.GetLSCard("away"), "Place weapons in Used Pile");
        scn.PassAllResponses();
        scn.LSChooseOption("Lost Pile");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, Rifle(scn, 1), Rifle(scn, 2));
        assertInZone(Zone.ATTACHED, Rifle(scn, 3), Rifle(scn, 4));
    }

    @Test
    public void AwayPutYourWeaponLostLetsYouChooseFiveWhenYouHaveMore() {
        var scn = Weapons(4, 2);
        scn.LSPlayCard(scn.GetLSCard("away"), "Place weapons in Used Pile");
        scn.PassAllResponses();
        scn.LSChooseOption("Lost Pile and table");
        assertEquals(5, scn.LSGetChoiceMin());
        assertEquals(5, scn.LSGetChoiceMax());
        scn.LSChooseCards(Rifle(scn, 2), Rifle(scn, 3), Rifle(scn, 4), Rifle(scn, 5), Rifle(scn, 6));
        scn.PassAllResponsesUntil("Choose card to place");
        scn.LSChooseCard(Rifle(scn, 5));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, Rifle(scn, 2), Rifle(scn, 3), Rifle(scn, 4), Rifle(scn, 5), Rifle(scn, 6));
        assertInZone(Zone.LOST_PILE, Rifle(scn, 1));
    }

    @Test
    public void AwayPutYourWeaponLostIsNotImmuneToSense() {
        var scn = Weapons(1, 0);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.DSActivateForceCheat(3);
        scn.LSPlayCard(scn.GetLSCard("away"), "Place weapons in Used Pile");
        assertTrue(scn.DSCardPlayAvailable(scn.GetDSCard("sense")));
    }

    @Test
    public void AwayPutYourWeaponLostIsOncePerGame() {
        var scn = Weapons(1, 0);
        scn.LSPlayCard(scn.GetLSCard("away"), "Place weapons in Used Pile");
        scn.PassAllResponses();
        scn.MoveCardsToTopOfLSLostPile(Rifle(scn, 2));
        scn.MoveCardsToLSHand(scn.GetLSCard("away"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("away")));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("away", "1105_2");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("saber", "1_155");
                    put("w1", "1_153");
                    put("w2", "1_153");
                    put("w3", "1_153");
                    put("w4", "1_153");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("destroyer", "12_104");
                    put("dsSaber", "1_314");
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

    /** Blaster on Luke and Jedi Lightsaber in Lost Pile, Away Put Your Weapon in hand. */
    private VirtualTableScenario WeaponsInOtherSetup(String... moreInLostPile) {
        var scn = GetScenarioWithOtherCards();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("saber"));
        for (String weapon : moreInLostPile) {
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard(weapon));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("away"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("away"), "Place weapons in Used Pile");
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void AwayPutYourWeaponLostMayPlaceOnlyWeaponsOnTable() {
        var scn = WeaponsInOtherSetup();
        scn.LSChooseOption("Table only");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("blaster"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("saber"));
    }
}
