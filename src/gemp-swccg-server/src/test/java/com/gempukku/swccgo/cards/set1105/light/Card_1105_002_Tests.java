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

    /** The Dark Side card fires at Luke (defense value 4) with the given destiny on each draw; stops when Light Side may respond to a draw. */
    private VirtualTableScenario Fire(String shooter, String weapon, int... destinies) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard(shooter), scn.GetLSCard("luke"));
        if (!weapon.equals(shooter)) {
            scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard(weapon));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("away"));
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        for (int destiny : destinies) {
            scn.PrepareDSDestiny(destiny);
        }
        scn.DSUseCardAction(scn.GetDSCard(weapon), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        return scn;
    }

    private boolean Offered(VirtualTableScenario scn) {
        while (scn.GetCurrentDecision().getText().toLowerCase().contains("optional response")) {
            if (scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardPlayAvailable(scn.GetLSCard("away"), "Subtract 3")) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void AwayPutYourWeaponSubtractsThreeFromPermanentWeaponDestiny() {
        var scn = Fire("destroyer", "destroyer", 7);
        assertTrue(Offered(scn));
        scn.LSPlayCard(scn.GetLSCard("away"), "Subtract 3");
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("luke").isHit());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("away"));
    }

    @Test
    public void AwayPutYourWeaponMayBeKept() {
        var scn = Fire("destroyer", "destroyer", 7);
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isHit());
        assertInHand(scn.GetLSCard("away"));
    }

    @Test
    public void AwayPutYourWeaponDoesNotAffectAWeaponCard() {
        assertFalse(Offered(Fire("vader", "dsSaber", 4, 4)));
    }

    /** Blaster on Luke and Jedi Lightsaber in Lost Pile, Away Put Your Weapon in hand. */
    private VirtualTableScenario Weapons(String... moreInLostPile) {
        var scn = GetScenario();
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
    public void AwayPutYourWeaponLostPlacesWeaponsFromLostPileAndTableInUsedPileOncePerGame() {
        var scn = Weapons();
        scn.LSChooseOption("Lost Pile and table");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("saber"), scn.GetLSCard("blaster"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("away"));

        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("away"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("away")));
    }

    @Test
    public void AwayPutYourWeaponLostMayPlaceOnlyWeaponsFromLostPile() {
        var scn = Weapons();
        scn.LSChooseOption("Lost Pile only");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("saber"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster")));
    }

    @Test
    public void AwayPutYourWeaponLostMayPlaceOnlyWeaponsOnTable() {
        var scn = Weapons();
        scn.LSChooseOption("Table only");
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("blaster"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("saber"));
    }

    @Test
    public void AwayPutYourWeaponLostPlacesFiveWeaponsOfYourChoice() {
        var scn = Weapons("w1", "w2", "w3", "w4");
        scn.LSChooseOption("Lost Pile and table");
        assertEquals(5, scn.LSGetChoiceMin());
        assertEquals(5, scn.LSGetChoiceMax());
        scn.ChooseCardBPFromSelection(scn.LS, scn.GetLSCard("saber"), scn.GetLSCard("w1"), scn.GetLSCard("w2"), scn.GetLSCard("w3"), scn.GetLSCard("w4"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("saber"), scn.GetLSCard("w1"), scn.GetLSCard("w2"), scn.GetLSCard("w3"), scn.GetLSCard("w4"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster")));
    }
}
