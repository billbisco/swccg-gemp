package com.gempukku.swccgo.cards.set1109.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1109_037_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("training", "1109_37");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("fett", "5_91");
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
    public void ImperialAcademyTrainingStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("training").getBlueprint();
        assertEquals("Imperial Academy Training", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_9, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ImperialAcademyTrainingAddsForfeitToImperialsArmedWithBlastersAtBattlegroundSites() {
        var scn = GetScenario();
        var training = scn.GetDSCard("training");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(training);
        scn.MoveCardsToLocation(site, trooper);
        scn.AttachCardsTo(trooper, blaster);
        assertEquals(4, scn.GetForfeit(trooper));
    }

    @Test
    public void ImperialAcademyTrainingNeedsAnArmedImperialAtABattlegroundSite() {
        var scn = GetScenario();
        var vader = scn.GetDSCard("vader");
        var fett = scn.GetDSCard("fett");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, scn.GetDSCard("trooper"), fett);
        int vaderForfeit = scn.GetForfeit(vader);
        int fettForfeit = scn.GetForfeit(fett);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("training"));
        scn.AttachCardsTo(vader, scn.GetDSCard("saber"));
        scn.AttachCardsTo(fett, scn.GetDSCard("rifle"));
        scn.SkipToDSTurn();
        assertEquals(vaderForfeit, scn.GetForfeit(vader));
        assertEquals(fettForfeit, scn.GetForfeit(fett));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper")));
    }

    /** A Stormtrooper or Boba Fett fires a blaster at Han (defense value 3). */
    private void fireAtHan(VirtualTableScenario scn, String shooterKey, int destiny) {
        var site = scn.GetDSStartingLocation();
        var shooter = scn.GetDSCard(shooterKey);
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("training"));
        scn.MoveCardsToLocation(site, shooter, scn.GetLSCard("han"));
        scn.AttachCardsTo(shooter, scn.GetDSCard("blaster"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("blaster"));
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
    }

    @Test
    public void ImperialAcademyTrainingAddsOneToWeaponDestinyDrawsOfArmedImperials() {
        var scn = GetScenario();
        fireAtHan(scn, "trooper", 3);
        assertTrue(scn.GetLSCard("han").isHit());
    }

    @Test
    public void ImperialAcademyTrainingDoesNotAddToAliensWeaponDestiny() {
        var scn = GetScenario();
        fireAtHan(scn, "fett", 3);
        assertFalse(scn.GetLSCard("han").isHit());
    }

    @Test
    public void ImperialAcademyTrainingAddsFourToTotalPowerOncePerBattleForTwoForce() {
        var scn = GetScenario();
        var training = scn.GetDSCard("training");
        fireAtHan(scn, "trooper", 0);
        int power = scn.GetDSTotalPower();
        int force = scn.GetDSForcePileCount();
        scn.LSPass();
        scn.DSUseCardAction(training, "Add 4");
        scn.PassAllResponses();
        assertEquals(power + 4, scn.GetDSTotalPower());
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(training, "Add 4"));
    }

    private boolean powerOffered(VirtualTableScenario scn, boolean lightsaber, int force) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("training"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard(lightsaber ? "saber" : "blaster"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(force + 1);
        scn.DrainDSForcePileTo(force + 1);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
        return scn.DSCardActionAvailable(scn.GetDSCard("training"), "Add 4");
    }

    @Test
    public void ImperialAcademyTrainingALightsaberIsNotEnoughToAddPower() {
        var scn = GetScenario();
        assertFalse(powerOffered(scn, true, 2));
    }

    @Test
    public void ImperialAcademyTrainingANonLightsaberWeaponLetsYouAddPower() {
        var scn = GetScenario();
        assertTrue(powerOffered(scn, false, 2));
    }

    @Test
    public void ImperialAcademyTrainingCannotAddPowerWithOneForce() {
        var scn = GetScenario();
        assertFalse(powerOffered(scn, false, 1));
    }
}
