package com.gempukku.swccgo.cards.set1230.dark;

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

public class Card_1230_033_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("training", "1230_33");
                    put("trooper", "1_194");
                    put("blaster", "1_317");
                    put("vader", "1_168");
                    put("saber", "1_324");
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
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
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

    /** Battle at Chasm Walkway: your Stormtrooper with a blaster (and Vader) against Luke. */
    private VirtualTableScenario inBattle(boolean withTraining, boolean blaster) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        if (withTraining) {
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("training"));
        }
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        if (blaster) {
            scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        }
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    private boolean blasterHitsLukeWithDestinyFour(boolean withTraining) {
        var scn = inBattle(withTraining, true);
        scn.PrepareDSDestiny(4);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        return scn.GetLSCard("luke").isHit();
    }

    @Test
    public void ImperialAcademyTrainingAddsOneToWeaponDestinyDrawsOfArmedImperials() {
        assertFalse(blasterHitsLukeWithDestinyFour(false));
        assertTrue(blasterHitsLukeWithDestinyFour(true));
    }

    @Test
    public void ImperialAcademyTrainingAddsFourToYourTotalPowerForTwoForceOncePerBattle() {
        var scn = inBattle(true, true);
        var training = scn.GetDSCard("training");
        int power = scn.GetDSTotalPower();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(training, "Add 4 to total power");
        scn.PassAllResponses();
        assertEquals(power + 4, scn.GetDSTotalPower());
        assertEquals(force - 2, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(training, "Add 4 to total power"));
    }

    @Test
    public void ImperialAcademyTrainingAddsNoPowerWithOnlyALightsaberThere() {
        var scn = inBattle(true, false);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("training"), "Add 4 to total power"));
    }

    @Test
    public void ImperialAcademyTrainingDoesNotRaiseForfeitOfAnImperialWithoutABlaster() {
        var scn = inBattle(true, false);
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper")));
        assertEquals(scn.GetDSCard("vader").getBlueprint().getForfeit(), scn.GetForfeit(scn.GetDSCard("vader")), scn.epsilon);
    }
}
