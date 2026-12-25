package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1106_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("bounty", "1106_48");
                    put("boba", "5_91");
                    put("vader", "1_168");
                    put("djas", "1_171");
                    put("fett3", "13_59");
                    put("slave", "5_177");
                    put("blaster", "1_317");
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
    public void VadersBountyStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bounty").getBlueprint();

        assertEquals("Vader's Bounty", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.BOUNTY)));
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void VadersBountyDeploysOnTable() {
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");

        scn.StartGame();
        scn.MoveCardsToDSHand(bounty);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(bounty));
        scn.DSPlayCard(bounty);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, bounty);
    }

    @Test
    public void VadersBountyMayPlaceInLostPileToAddThreeToBobaFettsWeaponDestinyOutsideBattle() {
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");
        var boba = scn.GetDSCard("boba");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(bounty);
        scn.MoveCardsToLocation(site, boba);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(bounty, "Place in Lost Pile to add 3 to Boba Fett's total weapon destiny"));
        scn.DSUseCardAction(bounty, "Place in Lost Pile to add 3 to Boba Fett's total weapon destiny");
        scn.PassAllResponses();
        assertTrue(bounty.getZone() == Zone.LOST_PILE || bounty.getZone() == Zone.TOP_OF_LOST_PILE);
    }

    @Test
    public void VadersBountyKeepsBobaFettAndVaderFromBeingLostOrExcludedBeforeTheDamageSegment() {
        var scn = GetScenario();
        var bounty = scn.GetDSCard("bounty");
        var boba = scn.GetDSCard("boba");
        var vader = scn.GetDSCard("vader");
        var djas = scn.GetDSCard("djas");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(bounty);
        scn.MoveCardsToLocation(site, boba, vader, djas, luke);
        scn.SkipToLSTurn(Phase.BATTLE);
        assertTrue(mayBeLost(scn, boba));
        scn.LSInitiateBattle(site);
        assertFalse(mayBeLost(scn, boba));
        assertFalse(mayBeLost(scn, vader));
        assertTrue(mayBeLost(scn, djas));
        assertTrue(Filters.mayNotBeExcludedFromBattle.accepts(scn.game(), boba));
        assertTrue(Filters.mayNotBeExcludedFromBattle.accepts(scn.game(), vader));
        assertFalse(Filters.mayNotBeExcludedFromBattle.accepts(scn.game(), djas));
        scn.SkipToDamageSegment(false);
        assertTrue(mayBeLost(scn, boba));
        assertTrue(mayBeLost(scn, vader));
    }

    private boolean mayBeLost(VirtualTableScenario scn, PhysicalCardImpl card) {
        return Filters.canBeTargetedBy(scn.GetLSCard("luke"), TargetingReason.TO_BE_LOST).accepts(scn.game(), card);
    }

    @Test
    public void VadersBountyDoesNotProtectReflectionsBobaFettOrEitherAlone() {
        for (String partner : List.of("fett3", "djas")) {
            var scn = GetScenario();
            var vader = scn.GetDSCard("vader");
            var other = scn.GetDSCard(partner);
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bounty"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.MoveCardsToLocation(site, vader, other, scn.GetLSCard("luke"));
            scn.SkipToPhase(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            assertTrue(mayBeLost(scn, vader));
            assertTrue(mayBeLost(scn, other));
        }
    }

    @Test
    public void VadersBountyMakesSlaveIDestinyPlusTwoWhenDrawnForBattleDestiny() {
        for (boolean onTable : List.of(true, false)) {
            var scn = GetScenario();
            var slave = scn.GetDSCard("slave");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            if (onTable)
                scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bounty"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetDSCard("djas"), scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSInitiateBattle(site);
            scn.SkipToPowerSegment();
            scn.MoveCardsToTopOfDSReserveDeck(slave);
            scn.SkipToDamageSegment(true);
            assertEquals(onTable ? 3 : 1, scn.GetDSTotalDestiny());
        }
    }

    @Test
    public void VadersBountyLetsBobaFettHitWithThreeMoreWeaponDestiny() {
        for (boolean place : List.of(true, false)) {
            var scn = GetScenario();
            var bounty = scn.GetDSCard("bounty");
            var boba = scn.GetDSCard("boba");
            var luke = scn.GetLSCard("luke");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(bounty);
            scn.MoveCardsToLocation(site, boba, luke);
            scn.AttachCardsTo(boba, scn.GetDSCard("blaster"));
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.EnsureDSForcePile(6);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            if (place) {
                scn.DSUseCardAction(bounty, "Place in Lost Pile");
                scn.PassAllResponses();
                assertTrue(scn.GetDSLostPile().contains(bounty));
                scn.LSPass();
            }
            scn.PrepareDSDestiny(2);
            scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
            scn.DSChooseCard(luke);
            scn.PassAllResponses();
            assertEquals(place, luke.isHit());
        }
    }

    @Test
    public void VadersBountyIsNotOfferedWithoutBobaFett() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("bounty"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("bounty")));
    }
}
