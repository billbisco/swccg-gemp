package com.gempukku.swccgo.cards.set13.light;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.filters.Filters;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_13_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("woafm", "13_045");
                    put("luke", "1_019");
                    put("obiwan", "1_021");
                    put("saber", "9_090"); //Luke's Lightsaber
                    put("leia", "1_17");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("levitation", "5_160");
                }},
                10,
                10,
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
    public void WeaponOfAFallenMentorStatsAndKeywordsAreCorrect() {
        /**
         * Title: Weapon Of A Fallen Mentor
         * Uniqueness: Unique
         * Side: Light
         * Type: Effect
         * Subtype: Immediate
         * Destiny: 6
         * Icons: Reflections III, Episode I
         * Game Text: If your non-[Permanent Weapon] lightsaber was just lost (or stolen) from a site, deploy on your
         *         character of ability > 4 at same site. Relocate that lightsaber to this character, who may use that
         *         lightsaber, and it may not be stolen. (Immune to Control.)
         * Set: Reflections III
         * Rarity: PM
         */

        var scn = GetScenario();

        var card = scn.GetLSCard("woafm").getBlueprint();

        assertEquals("Weapon Of A Fallen Mentor", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
        assertTrue(card.isImmuneToCardTitle("Control"));
    }

    @Test
    public void WeaponOfAFallenMentorRelocatedStolenLightsaberMayBeUsedSameBattle() {
        var scn = GetScenario();

        var woafm = scn.GetLSCard("woafm");
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");
        var saber = scn.GetLSCard("saber");
        var vader = scn.GetDSCard("vader");
        var levitation = scn.GetDSCard("levitation");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLSHand(woafm);
        scn.MoveCardsToDSHand(levitation);
        scn.MoveCardsToLocation(site, luke, obiwan, vader);
        scn.AttachCardsTo(luke, saber);

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSPlayLostInterrupt(levitation);
        scn.DSChooseCard(saber);
        scn.DSChooseCard(vader);
        scn.PassCardPlayResponses();
        scn.PassResponses("ABOUT_TO_BE_STOLEN");
        assertTrue(scn.IsAttachedTo(vader, saber));
        assertEquals(scn.DS, saber.getOwner());

        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(woafm));
        scn.LSPlayCard(woafm);
        scn.LSChooseCard(obiwan);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(obiwan, woafm));
        assertTrue(scn.IsAttachedTo(obiwan, saber));
        assertEquals(scn.LS, saber.getOwner());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.DSCardActionAvailable(saber));
        scn.DSPass();
        assertTrue(scn.LSCardActionAvailable(saber, "Fire"));
    }

    @Test
    public void WeaponOfAFallenMentorRelocatesJustLostLightsaber() {
        var scn = GetScenario();

        var woafm = scn.GetLSCard("woafm");
        var luke = scn.GetLSCard("luke");
        var obiwan = scn.GetLSCard("obiwan");
        var saber = scn.GetLSCard("saber");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();

        scn.MoveCardsToLSHand(woafm);
        scn.MoveCardsToLocation(site, luke, obiwan, vader);
        scn.AttachCardsTo(luke, saber);

        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareLSDestiny(0);
        scn.PrepareDSDestiny(7);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        assertTrue(scn.AwaitingLSAttritionPayment());
        scn.LSChooseCard(luke);
        scn.PassResponses("ABOUT_TO_BE_LOST_FROM_TABLE");
        scn.LSChooseCard(luke); //saber is placed on Lost Pile last
        scn.DSPass();

        assertInZone(Zone.LOST_PILE, saber);
        assertTrue(scn.LSCardPlayAvailable(woafm));
        scn.LSPlayCard(woafm);
        scn.LSChooseCard(obiwan);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(obiwan, woafm));
        assertTrue(scn.IsAttachedTo(obiwan, saber));
    }

    /** Luke is forfeited with his lightsaber while the given character stands at the given site. */
    private void ForfeitLukeWithHisLightsaber(VirtualTableScenario scn, PhysicalCardImpl other, PhysicalCardImpl otherSite) {
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLSHand(scn.GetLSCard("woafm"));
        scn.MoveCardsToLocation(site, luke, scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(otherSite, other);
        scn.AttachCardsTo(luke, saber);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareLSDestiny(0);
        scn.PrepareDSDestiny(7);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(true);
        scn.LSChooseCard(luke);
        scn.PassResponses("ABOUT_TO_BE_LOST_FROM_TABLE");
        scn.LSChooseCard(luke);
        scn.DSPass();
        assertInZone(Zone.LOST_PILE, saber);
    }

    @Test
    public void WeaponOfAFallenMentorMayBeDeclined() {
        var scn = GetScenario();
        var obiwan = scn.GetLSCard("obiwan");

        scn.StartGame();
        ForfeitLukeWithHisLightsaber(scn, obiwan, scn.GetLSStartingLocation());
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("woafm")));
        scn.LSPass();
        scn.PassAllResponses();

        assertInHand(scn.GetLSCard("woafm"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("saber"));
    }

    @Test
    public void WeaponOfAFallenMentorNeedsACharacterOfAbilityMoreThanFourAtTheSameSite() {
        //test1: Leia (ability 3) at the same site is not enough
        //test2: Obi-Wan at another site is not either
        var scn = GetScenario();
        scn.StartGame();
        ForfeitLukeWithHisLightsaber(scn, scn.GetLSCard("leia"), scn.GetLSStartingLocation());
        assertFalse(scn.LSDecisionAvailable("Optional responses") && scn.LSCardPlayAvailable(scn.GetLSCard("woafm"))); //test1

        scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        ForfeitLukeWithHisLightsaber(scn, scn.GetLSCard("obiwan"), scn.GetLSCard("cantina"));
        assertFalse(scn.LSDecisionAvailable("Optional responses") && scn.LSCardPlayAvailable(scn.GetLSCard("woafm"))); //test2
    }

    protected VirtualTableScenario GetScenarioWithOtherCards() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("woafm", "13_045");
                    put("obi", "13_33");
                    put("luke", "1_19");
                    put("saber", "1_155");
                    put("rebel", "1_28");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("levitation", "5_160");
                }},
                40, 40,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private void loseLuke(VirtualTableScenario scn, PhysicalCardImpl weapon, PhysicalCardImpl friend) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("woafm"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), friend, scn.GetDSCard("vader"), scn.GetDSCard("tarkin"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), weapon);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        scn.LSChooseCard(weapon);
    }

    @Test
    public void WeaponOfAFallenMentorIgnoresAWeaponThatIsNotALightsaber() {
        var scn = GetScenarioWithOtherCards();
        var woafm = scn.GetLSCard("woafm");
        var obi = scn.GetLSCard("obi");
        var blaster = scn.GetLSCard("blaster");
        loseLuke(scn, blaster, obi);
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardPlayAvailable(woafm));
    }

    @Test
    public void WeaponOfAFallenMentorKeepsTheLightsaberFromBeingStolenAndLetsItsCharacterUseIt() {
        var scn = GetScenarioWithOtherCards();
        var woafm = scn.GetLSCard("woafm");
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var vader = scn.GetDSCard("vader");
        var levitation = scn.GetDSCard("levitation");
        loseLuke(scn, saber, obi);
        scn.DSPass();
        scn.LSPlayCard(woafm);
        scn.LSChooseCard(obi);
        scn.PassAllResponses();
        assertFalse(Filters.canBeStolenBy(vader, Filters.sameCardId(vader)).accepts(scn.game(), saber));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), woafm, Title.Control));
    }
}
