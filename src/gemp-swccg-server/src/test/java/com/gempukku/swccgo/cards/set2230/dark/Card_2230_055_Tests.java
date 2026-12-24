package com.gempukku.swccgo.cards.set2230.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filter;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Jabba's Space Cruiser (V) (Virtual Block 3 sheet, Dec 2009), a version of 1230_55. */
public class Card_2230_055_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("cruiser", "2230_55");
                    put("jabba", "6_109");
                    put("fett", "5_91"); // Boba Fett, alien
                    put("ds613", "1_174"); // DS-61-3, Imperial
                    put("trooper", "1_194");
                    put("independent", "10_49"); // Stinger
                    put("guri", "10_41");
                    put("tie", "1_304");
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
    public void JabbasSpaceCruiserStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("cruiser").getBlueprint();

        assertEquals("Jabba's Space Cruiser", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getHyperspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.INDEPENDENT);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_3);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CRUISER);
            add(Keyword.SHIP_DOCKING_CAPABILITY);
        }});
    }

    private VirtualTableScenario AtSystem() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("cruiser"));
        return scn;
    }

    @Test
    public void JabbasSpaceCruiserMayAddOneAlienPilot() {
        var scn = AtSystem();
        var cruiser = scn.GetDSCard("cruiser");
        Filter pilots = cruiser.getBlueprint().getValidPilotFilter(scn.DS, scn.game(), cruiser, false);
        assertFalse(pilots.accepts(scn.game(), scn.GetDSCard("ds613")));
        assertTrue(pilots.accepts(scn.game(), scn.GetDSCard("fett")));
        assertEquals(1, cruiser.getBlueprint().getPilotCapacity());
        assertTrue(Filters.hasAvailablePilotCapacity(scn.GetDSCard("fett")).accepts(scn.game(), cruiser));
        scn.BoardAsPilot(cruiser, scn.GetDSCard("fett"));
        assertFalse(Filters.hasAvailablePilotCapacity(scn.GetDSCard("fett")).accepts(scn.game(), cruiser));
    }

    @Test
    public void JabbasSpaceCruiserPermanentPilotProvidesAbilityOfTwo() {
        var scn = AtSystem();
        assertEquals(2, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetDSCard("cruiser"), true), scn.epsilon);
    }

    @Test
    public void JabbasSpaceCruiserDeploysAndMovesLikeAStarfighter() {
        var cruiser = GetScenario().GetDSCard("cruiser").getBlueprint();
        assertTrue(cruiser.isDeploysLikeStarfighter());
        assertTrue(cruiser.isMovesLikeStarfighter());
    }

    @Test
    public void JabbasSpaceCruiserIsImmuneToAttritionOnlyIfJabbaHere() {
        var scn = AtSystem();
        var cruiser = scn.GetDSCard("cruiser");
        assertFalse(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), cruiser));
        scn.BoardAsPassenger(cruiser, scn.GetDSCard("jabba"));
        assertTrue(scn.game().getModifiersQuerying().hasAnyImmunityToAttrition(scn.gameState(), cruiser));
    }

    @Test
    public void JabbasSpaceCruiserLetsYourIndependentStarshipsDeployHereAsAReact() {
        var scn = AtSystem();
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(scn.GetDSCard("independent"), scn.GetDSCard("guri"), scn.GetDSCard("tie"));
        scn.DSActivateForceCheat(12);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSCard("system"));
        scn.DSUseCardAction(scn.GetDSCard("cruiser"), "Deploy starship as a react");
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("system"), scn.GetDSCard("independent"));
        assertInHand(scn.GetDSCard("tie"));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2230_55");
                    put("current", "1230_55");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void JabbaSSpaceCruiserIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("current").getBlueprint(), scn.GetDSCard("version").getBlueprint(),
                "Deploys and moves like a starfighter. May add 1 alien pilot and 6 passengers. Permanent pilot provides ability of 2. Your [Independent] starships may deploy here as a 'react.' If Jabba here, immune to attrition.",
                "1230_55", "", LocalDate.of(2009, 12, 7), LocalDate.of(2009, 12, 9));
    }

    @Test
    public void JabbaSSpaceCruiserAndItsCurrentPrintingAreTheSameUniqueCard() {
        var scn = GetVersionScenario();
        var version = scn.GetDSCard("version");
        var current = scn.GetDSCard("current");
        scn.StartGame();
        assertFalse(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), version);
        assertTrue(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
    }
}
