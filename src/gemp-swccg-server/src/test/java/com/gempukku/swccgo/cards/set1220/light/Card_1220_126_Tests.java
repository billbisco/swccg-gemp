package com.gempukku.swccgo.cards.set1220.light;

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
import com.gempukku.swccgo.logic.modifiers.ModifierFlag;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1220_126_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("maneuver", "1220_126");
                    put("s1", "1100_2");
                    put("s2", "1100_3");
                    put("s3", "1100_7");
                    put("s4", "1100_8");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("pwVader", "108_6");
                    put("pwBoba", "108_5");
                    put("saber", "1_324");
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
    public void IneffectiveManeuverStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("maneuver").getBlueprint();

        assertEquals("Ineffective Maneuver", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARTING, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
            add(Icon.LEGACY_BLOCK_2);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_2, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void IneffectiveManeuverOnTableSetsPermanentWeaponForfeitFlag() {
        var scn = GetScenario();
        var maneuver = scn.GetLSCard("maneuver");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(maneuver);
        assertInZone(Zone.SIDE_OF_TABLE, maneuver);
        assertTrue(scn.game().getModifiersQuerying().hasFlagActive(
                scn.gameState(), ModifierFlag.PERMANENT_WEAPONS_MAY_NOT_RESET_FORFEIT_TO_ZERO));
    }

    @Test
    public void IneffectiveManeuverPlaysADefensiveShieldFromHereThreeTimesPerGame() {
        var scn = GetScenario();
        var maneuver = scn.GetLSCard("maneuver");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(maneuver);
        scn.StackCardsFaceDownOn(maneuver, scn.GetLSCard("s1"), scn.GetLSCard("s2"), scn.GetLSCard("s3"), scn.GetLSCard("s4"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        for (String key : new String[]{"s1", "s2", "s3"}) {
            scn.LSUseCardAction(maneuver, "Defensive Shield");
            assertFalse(scn.LSHasCardChoiceAvailable(scn.GetLSCard("trooper")));
            scn.LSChooseCard(scn.GetLSCard(key));
            scn.PassAllResponses();
            assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard(key));
            scn.DSPass();
        }
        assertFalse(scn.LSCardActionAvailable(maneuver, "Defensive Shield"));
    }

    /** This Dark Side character hits Luke (printed forfeit 7) during a battle. */
    private int forfeitOfHitLuke(VirtualTableScenario scn, boolean withManeuver, String shooterKey, String weaponKey) {
        var site = scn.GetDSStartingLocation();
        var luke = scn.GetLSCard("luke");
        var shooter = scn.GetDSCard(shooterKey);
        scn.StartGame();
        if (withManeuver) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard("maneuver"));
        } else {
            scn.MoveOutOfPlay(scn.GetLSCard("maneuver"));
        }
        scn.MoveCardsToLocation(site, luke, shooter);
        if (weaponKey != null) {
            scn.AttachCardsTo(shooter, scn.GetDSCard(weaponKey));
        }
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PrepareDSDestiny(7);
        scn.PrepareDSDestiny(7);
        scn.DSUseCardAction(weaponKey != null ? scn.GetDSCard(weaponKey) : shooter, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertTrue(luke.isHit());
        return scn.GetForfeit(luke);
    }

    @Test
    public void IneffectiveManeuverCharacterHitByAPermanentLightsaberIsForfeitPrintedMinusThree() {
        var scn = GetScenario();
        assertEquals(4, forfeitOfHitLuke(scn, true, "pwVader", null));
    }

    @Test
    public void IneffectiveManeuverCharacterHitByAPermanentBlasterIsForfeitPrintedMinusThree() {
        var scn = GetScenario();
        assertEquals(4, forfeitOfHitLuke(scn, true, "pwBoba", null));
    }

    @Test
    public void IneffectiveManeuverDoesNotChangeAnOrdinaryLightsabersForfeitZero() {
        var scn = GetScenario();
        assertEquals(0, forfeitOfHitLuke(scn, true, "vader", "saber"));
    }

    @Test
    public void IneffectiveManeuverPermanentLightsaberResetsForfeitToZeroWithoutIt() {
        var scn = GetScenario();
        assertEquals(0, forfeitOfHitLuke(scn, false, "pwVader", null));
    }
}
