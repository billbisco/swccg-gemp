package com.gempukku.swccgo.cards.set1103.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1103_050_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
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
}
