package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Wedge In Red Squadron 1 original version text of 1261_107 (plays the same as its neighbouring version). */
public class Card_2261_107_Tests {
    @Test
    public void IdentityAndVersionInfo() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("v", "2261_107", "current", "1261_107")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1261_107", "",
                LocalDate.of(2009, 9, 4), LocalDate.of(2013, 4, 27),
                "Permanent pilot is •Wedge, who provides ability of 3. During a battle with opponent's [Independent] starship, may add one destiny to attrition or total power. Immune to Come With Me, Tallon Roll, and attrition < 4.");
    }

    private VirtualTableScenario GetStarshipScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wedge", "2261_107");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("slave", "5_177");
                    put("boba", "5_91");
                    put("tie", "1_304");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void WedgeInRedSquadron1StatsIconsAndKeywordsAreCorrect() {
        var scn = GetStarshipScenario();
        var card = scn.GetLSCard("wedge").getBlueprint();

        assertEquals("Wedge In Red Squadron 1", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_6);
        }});
    }

    private VirtualTableScenario startBattleAgainst(String starship) {
        var scn = GetStarshipScenario();
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetLSCard("wedge"), scn.GetDSCard(starship));
        if (starship.equals("slave"))
            scn.BoardAsPilot(scn.GetDSCard("slave"), scn.GetDSCard("boba"));
        scn.LSStartBattleAndSkipToWeaponsSegment(system);
        return scn;
    }

    @Test
    public void WedgeInRedSquadron1PermanentPilotProvidesAbilityOfThree() {
        var scn = GetStarshipScenario();
        var system = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetLSCard("wedge"));
        assertEquals(3, scn.GetLSAbilityAtLocation(system));
    }

    @Test
    public void WedgeInRedSquadron1MayAddOneDestinyToAttritionOrTotalPowerButNotBoth() {
        var scn = startBattleAgainst("slave");
        var wedge = scn.GetLSCard("wedge");

        assertTrue(scn.LSCardActionAvailable(wedge, "Add one destiny to total power"));
        assertTrue(scn.LSCardActionAvailable(wedge, "Add one destiny to attrition"));
        scn.LSUseCardAction(wedge, "Add one destiny to attrition");
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(wedge, "Add one destiny to total power"));
        assertFalse(scn.LSCardActionAvailable(wedge, "Add one destiny to attrition"));
    }

    @Test
    public void WedgeInRedSquadron1DoesNotAddDestinyAgainstAnImperialStarship() {
        var scn = startBattleAgainst("tie");

        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("wedge"), "Add one destiny"));
    }

    @Test
    public void WedgeInRedSquadron1IsImmuneToAttritionLessThanFourComeWithMeAndTallonRoll() {
        var scn = GetStarshipScenario();
        var wedge = scn.GetLSCard("wedge");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), wedge);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), wedge), scn.epsilon);
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), wedge, Title.Come_With_Me));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), wedge, Title.Tallon_Roll));
    }

}
