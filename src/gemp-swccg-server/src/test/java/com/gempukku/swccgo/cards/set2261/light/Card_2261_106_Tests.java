package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** Overseer original version of 1261_106. */
public class Card_2261_106_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("overseer", "2261_106");
                    put("harc", "7_20"); // Harc Seff
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("bespin", "5_76");
                    put("casino", "7_111"); // Cloud City: Casino
                    put("farm", "1_132"); // Tatooine: Lars Moisture Farm
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Dark Jedi
                    put("trooper", "1_194");
                    put("tie", "1_304");
                    put("ds613", "1_174");
                    put("system", "1_282");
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
    public void OverseerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("overseer").getBlueprint();

        assertEquals("Overseer", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PREMIUM);
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario AtBespin() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetLSCard("overseer"));
        scn.BoardAsPilot(scn.GetLSCard("overseer"), scn.GetLSCard("harc"));
        return scn;
    }

    @Test
    public void OverseerMayAddOnlyHarcAsAPilot() {
        var scn = GetScenario();
        var overseer = scn.GetLSCard("overseer");
        scn.StartGame();
        var pilots = overseer.getBlueprint().getValidPilotFilter(scn.LS, scn.game(), overseer, false);
        assertTrue(pilots.accepts(scn.game(), scn.GetLSCard("harc")));
        assertFalse(pilots.accepts(scn.game(), scn.GetLSCard("luke")));
        assertEquals(1, overseer.getBlueprint().getPilotCapacity());
    }

    @Test
    public void OverseerAddsOneDestinyToTotalPowerDuringBattle() {
        var scn = AtBespin();
        scn.MoveCardsToLocation(scn.GetLSCard("bespin"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("ds613"));
        assertEquals(0, scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.LS, false, false));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("bespin"));
        assertEquals(1, scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.LS, false, false));
    }

    @Test
    public void OverseerIsImmuneToAttritionLessThanFourOrLessThanSixAtBespin() {
        var scn = AtBespin();
        var overseer = scn.GetLSCard("overseer");
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), overseer), scn.epsilon);
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), overseer);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), overseer), scn.epsilon);
    }

    /** Opponent deploys the character to Cloud City: Chasm Walkway (related) or to their own site on Tatooine. */
    private VirtualTableScenario OpponentDeploys(String character, boolean relatedSite) {
        var scn = AtBespin();
        scn.MoveCardsToDSHand(scn.GetDSCard(character));
        scn.DSActivateForceCheat(10);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("casino"), scn.GetLSCard("farm"));
        scn.DSDeployCard(scn.GetDSCard(character));
        scn.DSChooseCard(relatedSite ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation());
        for (int i = 0; i < 10 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(scn.GetLSCard("overseer")))
                return scn;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return null;
    }

    @Test
    public void OverseerDeploysARelatedLocationWhenADarkJediWasJustDeployedToARelatedSite() {
        var scn = OpponentDeploys("vader", true);
        assertNotNull(scn);
        scn.LSUseCardAction(scn.GetLSCard("overseer"), "Deploy related location");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("casino"));
        scn.PassAllResponses();
        scn.LSChooseOption("Right");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, scn.GetLSCard("casino"));
    }

    @Test
    public void OverseerDoesNothingForAnotherCharacterOrAnUnrelatedSite() {
        assertNull(OpponentDeploys("trooper", true));
        assertNull(OpponentDeploys("vader", false));
    }

    private VirtualTableScenario versionScenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("v", "2261_106", "current", "1261_106")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OverseerIdentityAndVersionInfo() {
        var scn = versionScenario();
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1261_106", "",
                LocalDate.of(2009, 9, 4), LocalDate.of(2012, 7, 21),
                "May add Harc as a pilot. During battle, adds one destiny to total power. If a Dark Jedi or Sith was just deployed to a related site, may ▼ a related location. Immune to attrition < 4 (< 6 at Bespin).");
    }
}
