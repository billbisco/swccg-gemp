package com.gempukku.swccgo.cards.set1103.light;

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
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import com.gempukku.swccgo.logic.modifiers.querying.ModifiersLogic;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1103_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("undercover", "1103_24");
                    put("spy", "1_020");
                    put("sabotage", "2_056");
                    put("ownGunner", "200_10");
                    put("related", "5_81");
                }},
                new HashMap<>() {{
                    put("gunner", "200_79");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                    put("opponentsSpy", "1_163");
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
    public void UndercoverStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("undercover").getBlueprint();

        assertEquals("Undercover", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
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
        var undercover = scn.GetLSCard("undercover");
        var spy = scn.GetLSCard("spy");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, spy);
        scn.MoveCardsToLSHand(undercover);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertTrue(scn.LSCardPlayAvailable(undercover) || scn.LSDeployAvailable(undercover));
        scn.LSPlayCard(undercover);
        scn.LSChooseCard(spy);
        scn.PassAllResponses();

        assertEquals(spy, undercover.getAttachedTo());
        assertTrue(spy.isUndercover());
    }

    @Test
    public void UndercoverTakesSabotageDuringControlPhase() {
        var scn = GetScenario();
        var undercover = scn.GetLSCard("undercover");
        var spy = scn.GetLSCard("spy");
        var sabotage = scn.GetLSCard("sabotage");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, spy);
        scn.AttachCardsTo(spy, undercover);
        scn.MakeCardGoUndercover(spy);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(sabotage);

        assertTrue(scn.LSCardActionAvailable(undercover, "Take Sabotage into hand"));
        scn.LSUseCardAction(undercover, "Take Sabotage into hand");
        scn.PassAllResponses();
        scn.LSChooseCard(sabotage);
        scn.PassAllResponses();

        assertEquals(Zone.HAND, sabotage.getZone());
    }

    @Test
    public void UndercoverReducesOnlyPermanentWeaponDestiniesOfTheOpponentAtSameAndRelatedSites() {
        var scn = GetScenario();
        var undercover = scn.GetLSCard("undercover");
        var spy = scn.GetLSCard("spy");
        var ally = scn.GetLSFiller(1);
        var gunner = scn.GetDSCard("gunner");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var ownGunner = scn.GetLSCard("ownGunner");
        var site = scn.GetLSStartingLocation();
        var related = scn.GetLSCard("related");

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
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), gunner);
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
    public void UndercoverMakesDengarMissByOneInBattleThere() {
        for (boolean undercoverThere : List.of(false, true)) {
            var scn = GetScenario();
            var undercover = scn.GetLSCard("undercover");
            var spy = scn.GetLSCard("spy");
            var target = scn.GetLSFiller(1);
            var gunner = scn.GetDSCard("gunner");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, spy, target, gunner);
            scn.AttachCardsTo(spy, undercover);
            if (undercoverThere)
                scn.MakeCardGoUndercover(spy);
            else
                scn.MoveCardsToTopOfLSLostPile(undercover);
            scn.SkipToDSTurn(Phase.BATTLE);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.PrepareDSDestiny(1);
            scn.DSUseCardAction(gunner, "Fire");
            scn.DSChooseCard(target);
            scn.PassAllResponses();
            assertEquals(!undercoverThere, target.isHit());
        }
    }

    @Test
    public void UndercoverDeploysOnlyOnYourSpyAtASite() {
        var scn = GetScenario();
        var undercover = scn.GetLSCard("undercover");
        var ally = scn.GetLSFiller(1);
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ally, scn.GetDSCard("opponentsSpy"));
        scn.MoveCardsToLSHand(undercover);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(undercover));
    }

    @Test
    public void UndercoverTakesSabotageOnlyOncePerControlPhase() {
        var scn = GetScenario();
        var undercover = scn.GetLSCard("undercover");
        var spy = scn.GetLSCard("spy");
        var sabotage = scn.GetLSCard("sabotage");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), spy);
        scn.AttachCardsTo(spy, undercover);
        scn.MakeCardGoUndercover(spy);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(sabotage);
        scn.LSUseCardAction(undercover, "Take Sabotage into hand");
        scn.PassAllResponses();
        scn.LSChooseCard(sabotage);
        scn.PassAllResponses();
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(undercover, "Take Sabotage into hand"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(undercover, "Take Sabotage into hand"));
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("undercover", "1103_24");
                    put("spy", "1_020");
                    put("sabotage", "2_056");
                    put("trooper", "1_28");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("fett", "108_5");
                    put("saber", "1_324");
                    put("cantina", "1_290");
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

    private void FireAtLight(String shooter, String target, String spyAt, int destiny, boolean hit) {
        var scn = GetScenarioWithOtherCards();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var spy = scn.GetLSCard("spy");
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        scn.MoveCardsToLocation(spyAt.equals("same") ? site : spyAt.equals("related") ? scn.GetDSCard("cantina") : scn.GetLSStartingLocation(), spy);
        scn.MoveCardsToLocation(site, scn.GetDSCard(shooter), scn.GetLSCard("trooper"), scn.GetLSCard("obi"));
        scn.AttachCardsTo(spy, scn.GetLSCard("undercover"));
        if (!target.equals("spy"))
            scn.MakeCardGoUndercover(spy);
        if (shooter.equals("vader"))
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        if (shooter.equals("vader"))
            scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(shooter.equals("vader") ? scn.GetDSCard("saber") : scn.GetDSCard(shooter), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(hit, scn.GetLSCard(target).isHit());
    }

    @Test
    public void UndercoverStillLetsAHighEnoughPermanentWeaponDestinyHit() {
        FireAtLight("fett", "trooper", "related", 2, true);
    }

    @Test
    public void UndercoverDoesNotReduceDestinyOfLightsaberCard() {
        FireAtLight("vader", "trooper", "related", 2, true);
    }

    @Test
    public void UndercoverMakesDestinyMinusTwoWhenTargetingThisCharacter() {
        // Defense value 3 (ability): 4 - 2 + 1 is not enough, 5 - 2 + 1 is
        FireAtLight("fett", "spy", "same", 4, false);
        FireAtLight("fett", "spy", "same", 5, true);
    }

    @Test
    public void UndercoverMayNotDeployOnSpyWhoIsAlreadyUndercoverOrOnNonSpy() {
        var scn = GetScenarioWithOtherCards();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("spy"), scn.GetLSCard("trooper"));
        scn.MakeCardGoUndercover(scn.GetLSCard("spy"));
        scn.MoveCardsToLSHand(scn.GetLSCard("undercover"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("undercover")));
    }
}
