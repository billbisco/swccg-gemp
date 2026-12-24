package com.gempukku.swccgo.cards.set1210.light;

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

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1210_142_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("undercover", "1210_142");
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
            add(Icon.LEGACY_BLOCK_1);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_1, card.getExpansionSet());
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

    private void FireAtLight(String shooter, String target, String spyAt, int destiny, boolean hit) {
        var scn = GetScenario();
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
    public void UndercoverMakesOpponentsPermanentWeaponDestinyMinusOneAtSameSite() {
        FireAtLight("fett", "trooper", "same", 1, false);
    }

    @Test
    public void UndercoverMakesOpponentsPermanentWeaponDestinyMinusOneAtRelatedSite() {
        FireAtLight("fett", "trooper", "related", 1, false);
    }

    @Test
    public void UndercoverStillLetsAHighEnoughPermanentWeaponDestinyHit() {
        FireAtLight("fett", "trooper", "related", 2, true);
    }

    @Test
    public void UndercoverDoesNotReducePermanentWeaponDestinyAtUnrelatedSite() {
        FireAtLight("fett", "trooper", "unrelated", 1, true);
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
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("spy"), scn.GetLSCard("trooper"));
        scn.MakeCardGoUndercover(scn.GetLSCard("spy"));
        scn.MoveCardsToLSHand(scn.GetLSCard("undercover"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("undercover")));
    }
}
