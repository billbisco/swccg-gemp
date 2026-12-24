package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Swing-And-A-Miss */
public class Card_5_072_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_72"); // Swing-And-A-Miss
                    put("han", "1_11"); // Han Solo
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("obiSaber", "1_157"); // Obi-Wan's Lightsaber
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                    put("saber", "1_324"); // Vader's Lightsaber
                    put("blaster", "1_317"); // Imperial Blaster
                    put("armless", "5_121"); // Mostly Armless
                    put("strike", "5_135"); // Dark Strike
                    put("end", "5_139"); // End This Destructive Conflict
                    put("focused", "5_141"); // Focused Attack
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SwingAndAMissStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Swing-And-A-Miss", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Vader, with this weapon, and a stormtrooper battle Han and Obi-Wan on the Dark Side turn. */
    private VirtualTableScenario GetBattleScenario(String weapon) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetLSCard("obi"), scn.GetDSCard("vader"), scn.GetDSFiller(1));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard(weapon));
        scn.AttachCardsTo(scn.GetLSCard("obi"), scn.GetLSCard("obiSaber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("strike"), scn.GetDSCard("end"), scn.GetDSCard("focused"), scn.GetDSCard("armless"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(5);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        return scn;
    }

    private void SwingAtHan(VirtualTableScenario scn, String weapon) {
        scn.DSUseCardAction(scn.GetDSCard(weapon), "Fire");
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.PassForceUseResponses();
    }

    /** Total weapon destiny of 5 against Han's defense value of 3, less this destiny. */
    private boolean IsHanHitAfterSubtracting(int destiny) {
        var scn = GetBattleScenario("saber");
        scn.PrepareDSDestiny(3);
        scn.PrepareDSDestiny(2);
        scn.PrepareLSDestiny(destiny);
        SwingAtHan(scn, "saber");
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
        return scn.GetLSCard("han").isHit();
    }

    @Test
    public void SwingAndAMissSubtractsOneDestinyFromTotalLightsaberDestiny() {
        assertTrue(IsHanHitAfterSubtracting(1)); // 5 - 1 > 3
        assertFalse(IsHanHitAfterSubtracting(2)); // 5 - 2 = 3
    }

    @Test
    public void SwingAndAMissDoesNotRespondToAnotherWeapon() {
        var scn = GetBattleScenario("blaster");
        scn.PrepareDSDestiny(4);
        SwingAtHan(scn, "blaster");
        scn.DSPass();
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void SwingAndAMissDoesNotRespondToYourOwnLightsaber() {
        var scn = GetBattleScenario("saber");
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("obiSaber"), "Fire");
        scn.LSChooseCard(scn.GetDSFiller(1));
        scn.DSPass();
        assertFalse(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void SwingAndAMissCancelsDarkStrike() {
        var scn = GetBattleScenario("saber");
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(1); // 1 + 1 + 3 > 3 with Dark Strike
        SwingAtHan(scn, "saber");
        scn.LSPass();
        scn.DSPlayCard(scn.GetDSCard("strike"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("strike"));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
        assertFalse(scn.GetLSCard("han").isHit());
    }

    @Test
    public void SwingAndAMissCancelsEndThisDestructiveConflict() {
        var scn = GetBattleScenario("saber");
        scn.DSPlayCard(scn.GetDSCard("end"));
        scn.DSChooseCard(scn.GetDSCard("saber"));
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertEquals(3, scn.GetPower(scn.GetLSCard("han")));
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void SwingAndAMissCancelsFocusedAttack() {
        var scn = GetBattleScenario("saber");
        int power = scn.GetPower(scn.GetDSCard("vader"));
        scn.DSPlayCard(scn.GetDSCard("focused"));
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertEquals(power, scn.GetPower(scn.GetDSCard("vader")));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("focused"));
    }

    @Test
    public void SwingAndAMissCancelsMostlyArmlessJustPlayed() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        var armless = scn.GetDSCard("armless");
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("han"), scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(armless);
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.DSPlayCard(armless);
        scn.DSChooseCard(scn.GetLSCard("han"));
        scn.LSPlayCard(scn.GetLSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, armless);
        assertInZone(Zone.USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void SwingAndAMissDoesNotCancelMostlyArmlessAlreadyOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.AttachCardsTo(scn.GetLSCard("han"), scn.GetDSCard("armless"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
