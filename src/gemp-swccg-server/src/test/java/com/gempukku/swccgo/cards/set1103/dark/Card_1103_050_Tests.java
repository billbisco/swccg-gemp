package com.gempukku.swccgo.cards.set1103.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersLogic;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1103_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "108_2");
                    put("obiSaber", "1_157");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("undercover", "1103_50");
                    put("spy", "1_163");
                    put("informant", "2_134");
                    put("cantina", "1_290");
                    put("trooper", "1_194");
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
    public void UndercoverStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("undercover").getBlueprint();

        assertEquals("Undercover", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void UndercoverPutsSpyUndercover() {
        var scn = GetScenario();
        var undercover = scn.GetDSCard("undercover");
        var spy = scn.GetDSCard("spy");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, spy);
        scn.MoveCardsToDSHand(undercover);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);

        assertTrue(scn.DSCardPlayAvailable(undercover));
        scn.DSPlayCard(undercover);
        scn.DSChooseCard(spy);
        scn.PassAllResponses();

        assertEquals(spy, undercover.getAttachedTo());
        assertTrue(spy.isUndercover());
    }

    @Test
    public void UndercoverTakesInformantDuringControlPhase() {
        var scn = GetScenario();
        var undercover = scn.GetDSCard("undercover");
        var spy = scn.GetDSCard("spy");
        var informant = scn.GetDSCard("informant");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, spy);
        scn.AttachCardsTo(spy, undercover);
        scn.MakeCardGoUndercover(spy);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(informant);

        assertTrue(scn.DSCardActionAvailable(undercover, "Take Informant into hand"));
        scn.DSUseCardAction(undercover, "Take Informant into hand");
        scn.PassAllResponses();
        scn.DSChooseCard(informant);
        scn.PassAllResponses();

        assertEquals(Zone.HAND, informant.getZone());
    }

    private void FireAtDark(String shooter, String target, boolean related, int destiny, boolean hit) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var spy = scn.GetDSCard("spy");
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(related ? scn.GetDSCard("cantina") : scn.GetLSStartingLocation(), spy);
        scn.MoveCardsToLocation(site, scn.GetLSCard(shooter), scn.GetDSCard(target));
        scn.AttachCardsTo(spy, scn.GetDSCard("undercover"));
        scn.MakeCardGoUndercover(spy);
        if (shooter.equals("obi"))
            scn.AttachCardsTo(scn.GetLSCard("obi"), scn.GetLSCard("obiSaber"));
        scn.LSActivateForceCheat(3);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(0);
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(shooter.equals("obi") ? scn.GetLSCard("obiSaber") : scn.GetLSCard(shooter), "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassAllResponses();
        assertEquals(hit, scn.GetDSCard(target).isHit());
    }

    @Test
    public void UndercoverMakesOpponentsPermanentWeaponDestinyMinusOneAtRelatedSite() {
        FireAtDark("leia", "trooper", true, 1, false);
    }

    @Test
    public void UndercoverDoesNotReducePermanentWeaponDestinyAtUnrelatedSite() {
        FireAtDark("leia", "trooper", false, 1, true);
    }

    @Test
    public void UndercoverDoesNotReduceDestinyOfLightsaberCard() {
        FireAtDark("obi", "trooper", true, 2, true);
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("gunner", "200_10");
                    put("trooper", "1_28");
                    put("blaster", "1_152");
                    put("opponentsSpy", "1_20");
                }},
                new HashMap<>() {{
                    put("undercover", "1103_50");
                    put("spy", "1_163");
                    put("informant", "2_134");
                    put("ownGunner", "200_79");
                    put("related", "1_290");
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
    public void UndercoverReducesOnlyPermanentWeaponDestiniesOfTheOpponentAtSameAndRelatedSites() {
        var scn = GetScenarioWithOtherCards();
        var undercover = scn.GetDSCard("undercover");
        var spy = scn.GetDSCard("spy");
        var ally = scn.GetDSFiller(1);
        var gunner = scn.GetLSCard("gunner");
        var trooper = scn.GetLSCard("trooper");
        var blaster = scn.GetLSCard("blaster");
        var ownGunner = scn.GetDSCard("ownGunner");
        var site = scn.GetDSStartingLocation();
        var related = scn.GetDSCard("related");

        scn.StartGame();
        scn.MoveLocationToTable(related);
        scn.MoveCardsToLocation(site, spy, gunner, trooper, ally, ownGunner);
        scn.AttachCardsTo(trooper, blaster);
        assertEquals(0, weaponDestinyChange(scn, gunner, true, spy), scn.epsilon);
        scn.AttachCardsTo(spy, undercover);
        scn.MakeCardGoUndercover(spy);
        // same site, then a related site
        for (var here : List.of(site, related)) {
            scn.MoveCardsToLocation(here, gunner);
            assertEquals(-1, weaponDestinyChange(scn, gunner, true, ally), scn.epsilon);
            assertEquals(-2, weaponDestinyChange(scn, gunner, true, spy), scn.epsilon);
        }
        // a weapon card is not a permanent weapon, nor is the opponent firing with own gunner
        assertEquals(0, weaponDestinyChange(scn, blaster, false, ally), scn.epsilon);
        assertEquals(0, weaponDestinyChange(scn, blaster, false, spy), scn.epsilon);
        assertEquals(0, weaponDestinyChange(scn, ownGunner, true, trooper), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), gunner);
        assertEquals(0, weaponDestinyChange(scn, gunner, true, ally), scn.epsilon);
    }

    /** What the modifiers in play add to a weapon destiny draw while the weapon fires at the target. */
    private float weaponDestinyChange(VirtualTableScenario scn, PhysicalCardImpl weapon, boolean permanentWeapon, PhysicalCardImpl target) {
        var mods = (ModifiersLogic) scn.game().getModifiersQuerying();
        var firedBy = weapon.getAttachedTo() != null ? weapon.getAttachedTo() : weapon;
        float change = 0;
        for (var modifier : mods.getModifiers(scn.gameState(), ModifierType.EACH_WEAPON_DESTINY))
            change += modifier.getWeaponDestinyModifier(scn.gameState(), mods, firedBy, permanentWeapon ? null : weapon,
                    permanentWeapon ? weapon.getBlueprint().getPermanentWeapon(weapon) : null, List.of(target));
        return change;
    }

    @Test
    public void UndercoverMakesHobbieMissByOneInBattleThere() {
        for (boolean undercoverThere : List.of(false, true)) {
            var scn = GetScenarioWithOtherCards();
            var undercover = scn.GetDSCard("undercover");
            var spy = scn.GetDSCard("spy");
            var target = scn.GetDSFiller(1);
            var gunner = scn.GetLSCard("gunner");
            var site = scn.GetDSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, spy, target, gunner);
            scn.AttachCardsTo(spy, undercover);
            if (undercoverThere)
                scn.MakeCardGoUndercover(spy);
            else
                scn.MoveCardsToTopOfDSLostPile(undercover);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            scn.PrepareLSDestiny(1);
            scn.LSUseCardAction(gunner, "Fire");
            scn.LSChooseCard(target);
            scn.PassAllResponses();
            assertEquals(!undercoverThere, target.isHit());
        }
    }

    @Test
    public void UndercoverDeploysOnlyOnYourSpyAtASite() {
        var scn = GetScenarioWithOtherCards();
        var undercover = scn.GetDSCard("undercover");
        var ally = scn.GetDSFiller(1);
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ally, scn.GetLSCard("opponentsSpy"));
        scn.MoveCardsToDSHand(undercover);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(undercover));
    }

    @Test
    public void UndercoverTakesInformantOnlyOncePerControlPhase() {
        var scn = GetScenarioWithOtherCards();
        var undercover = scn.GetDSCard("undercover");
        var spy = scn.GetDSCard("spy");
        var informant = scn.GetDSCard("informant");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), spy);
        scn.AttachCardsTo(spy, undercover);
        scn.MakeCardGoUndercover(spy);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(informant);
        scn.DSUseCardAction(undercover, "Take Informant into hand");
        scn.PassAllResponses();
        scn.DSChooseCard(informant);
        scn.PassAllResponses();
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(undercover, "Take Informant into hand"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(undercover, "Take Informant into hand"));
    }
}
