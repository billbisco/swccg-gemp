package com.gempukku.swccgo.cards.set8.dark;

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

/** Imperial Academy Training */
public class Card_8_125_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("target", "1_17"); // Leia Organa
                    put("theirBlaster", "1_152"); // Blaster
                    put("alter", "1_71"); // Alter
                }},
                new HashMap<>() {{
                    put("card", "8_125"); // Imperial Academy Training
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("trooper3", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
                    put("blaster2", "1_317"); // Imperial Blaster
                    put("blaster3", "1_317"); // Imperial Blaster
                    put("unique", "1_178"); // General Tagge
                    put("strong", "1_168"); // Darth Vader
                    put("alien", "6_132"); // Weequay Marksman
                    put("uniqueBlaster", "7_320"); // Dr. Evazan's Sawed-off Blaster
                    put("saber", "1_314"); // Dark Jedi Lightsaber
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ImperialAcademyTrainingStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Imperial Academy Training", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** The Effect is on your side of table. */
    private VirtualTableScenario GetEffectOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        return scn;
    }

    @Test
    public void ImperialAcademyTrainingDeploysOnYourSideOfTableForFree() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(card);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, card);
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void ImperialAcademyTrainingAddsTwoToForfeitOfNonUniqueImperialArmedWithNonUniqueBlaster() {
        var scn = GetEffectOnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        assertEquals(2 + 2, scn.GetForfeit(scn.GetDSCard("trooper")));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper2")));
    }

    @Test
    public void ImperialAcademyTrainingDoesNotAddToForfeitOfUniqueImperial() {
        var scn = GetEffectOnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("unique"));
        scn.AttachCardsTo(scn.GetDSCard("unique"), scn.GetDSCard("blaster"));
        assertEquals(4, scn.GetForfeit(scn.GetDSCard("unique")));
    }

    @Test
    public void ImperialAcademyTrainingDoesNotAddToForfeitOfNonUniqueAlien() {
        var scn = GetEffectOnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("alien"));
        scn.AttachCardsTo(scn.GetDSCard("alien"), scn.GetDSCard("blaster"));
        assertEquals(3, scn.GetForfeit(scn.GetDSCard("alien")));
    }

    @Test
    public void ImperialAcademyTrainingDoesNotAddToForfeitOfImperialArmedWithUniqueBlasterOrLightsaber() {
        var scn = GetEffectOnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("uniqueBlaster"));
        scn.AttachCardsTo(scn.GetDSCard("trooper2"), scn.GetDSCard("saber"));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper")));
        assertEquals(2, scn.GetForfeit(scn.GetDSCard("trooper2")));
    }

    /** Your trooper fires the non-unique blaster in battle at a character of defense value 3, drawing destiny 3. */
    private boolean IsTargetHit(boolean withEffect, String shooter) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var target = scn.GetLSCard("target");
        scn.StartGame();
        if (withEffect)
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetDSCard(shooter), scn.GetDSCard("strong"), target);
        scn.AttachCardsTo(scn.GetDSCard(shooter), scn.GetDSCard("blaster"));
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(3, scn.GetDefense(target));
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return target.isHit();
    }

    @Test
    public void ImperialAcademyTrainingAddsOneToTotalWeaponDestinyOfNonUniqueImperialArmedWithNonUniqueBlaster() {
        assertFalse(IsTargetHit(false, "trooper"));
        assertTrue(IsTargetHit(true, "trooper"));
    }

    @Test
    public void ImperialAcademyTrainingDoesNotAddToTotalWeaponDestinyOfUniqueImperial() {
        assertFalse(IsTargetHit(true, "unique"));
    }

    /** Your total battle destiny with one battle destiny of 2 drawn, with the given number of armed troopers in battle and one more armed trooper at another site. */
    private int GetTotalBattleDestiny(int armedTroopers) {
        var scn = GetEffectOnTable();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("strong"), scn.GetLSCard("target"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper3"));
        scn.AttachCardsTo(scn.GetDSCard("trooper3"), scn.GetDSCard("blaster3"));
        if (armedTroopers > 0) {
            scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
            scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        }
        if (armedTroopers > 1) {
            scn.MoveCardsToLocation(site, scn.GetDSCard("trooper2"));
            scn.AttachCardsTo(scn.GetDSCard("trooper2"), scn.GetDSCard("blaster2"));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(2);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void ImperialAcademyTrainingAddsOneToTotalBattleDestinyForEachArmedImperialInBattle() {
        assertEquals(3, GetTotalBattleDestiny(0));
        assertEquals(3 + 1, GetTotalBattleDestiny(1));
        assertEquals(3 + 2, GetTotalBattleDestiny(2));
    }

    /** The opponent holds Alter and has a character of ability 3 on table; may the Effect be targeted? */
    private boolean AlterMayTargetEffect(boolean yourBlaster, boolean opponentsBlaster) {
        var scn = GetEffectOnTable();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("target"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("alien"));
        scn.AttachCardsTo(scn.GetDSCard("alien"), scn.GetDSCard(yourBlaster ? "blaster" : "uniqueBlaster"));
        if (opponentsBlaster)
            scn.AttachCardsTo(scn.GetLSCard("target"), scn.GetLSCard("theirBlaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("alter"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn.LSCardPlayAvailable(scn.GetLSCard("alter"));
    }

    @Test
    public void ImperialAcademyTrainingIsImmuneToAlterOnlyWhileYourNonUniqueBlasterIsOnTable() {
        assertTrue(AlterMayTargetEffect(false, false));
        assertTrue(AlterMayTargetEffect(false, true));
        assertFalse(AlterMayTargetEffect(true, false));
    }
}
