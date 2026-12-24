package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_13_045B_Tests {
    protected VirtualTableScenario GetScenario() {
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
    public void WeaponOfAFallenMentorStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("woafm").getBlueprint();

        assertEquals("Weapon Of A Fallen Mentor", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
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
    public void WeaponOfAFallenMentorMovesALightsaberJustLostToYourCharacterOfAbilityOverFour() {
        var scn = GetScenario();
        var woafm = scn.GetLSCard("woafm");
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        loseLuke(scn, saber, obi);
        scn.DSPass();
        scn.LSPlayCard(woafm);
        scn.LSChooseCard(obi);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(obi, woafm));
        assertTrue(scn.IsAttachedTo(obi, saber));
        assertInZone(Zone.LOST_PILE, luke);
    }

    @Test
    public void WeaponOfAFallenMentorCannotDeployOnACharacterOfAbilityFour() {
        var scn = GetScenario();
        var woafm = scn.GetLSCard("woafm");
        var rebel = scn.GetLSCard("rebel");
        var saber = scn.GetLSCard("saber");
        loseLuke(scn, saber, rebel);
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardPlayAvailable(woafm));
    }

    @Test
    public void WeaponOfAFallenMentorIgnoresAWeaponThatIsNotALightsaber() {
        var scn = GetScenario();
        var woafm = scn.GetLSCard("woafm");
        var obi = scn.GetLSCard("obi");
        var blaster = scn.GetLSCard("blaster");
        loseLuke(scn, blaster, obi);
        assertFalse(scn.LSAnyActionsAvailable() && scn.LSCardPlayAvailable(woafm));
    }

    @Test
    public void WeaponOfAFallenMentorTakesBackALightsaberJustStolen() {
        var scn = GetScenario();
        var woafm = scn.GetLSCard("woafm");
        var obi = scn.GetLSCard("obi");
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var vader = scn.GetDSCard("vader");
        var levitation = scn.GetDSCard("levitation");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(woafm);
        scn.MoveCardsToDSHand(levitation);
        scn.MoveCardsToLocation(site, luke, obi, vader);
        scn.AttachCardsTo(luke, saber);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.LSPass();
        scn.DSPlayCard(levitation);
        scn.DSChooseCard(saber);
        scn.DSChooseCard(vader);
        scn.PassResponses("LEVITATION");
        scn.PassResponses("ABOUT_TO");
        scn.LSPlayCard(woafm);
        scn.LSChooseCard(obi);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(obi, saber));
        assertEquals(scn.LS, saber.getOwner());
    }

    @Test
    public void WeaponOfAFallenMentorKeepsTheLightsaberFromBeingStolenAndLetsItsCharacterUseIt() {
        var scn = GetScenario();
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
