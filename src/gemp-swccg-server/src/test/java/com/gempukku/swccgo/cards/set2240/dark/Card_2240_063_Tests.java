package com.gempukku.swccgo.cards.set2240.dark;

import com.gempukku.swccgo.cards.LegacyVersionAsserts;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Stinger (V) (Virtual Block 4 sheet, Dec 2009), a version of 1240_63. */
public class Card_2240_063_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "2_3"); // Chewbacca
                    put("leia", "1_17");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("stinger", "2240_63");
                    put("guri", "10_41");
                    put("pilot", "1_174"); // DS-61-3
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
    public void StingerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("stinger").getBlueprint();

        assertEquals("Stinger", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.REFLECTIONS_II);
            add(Icon.INDEPENDENT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.LEGACY_BLOCK_4);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario Aboard(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetDSCard("stinger"));
        if (pilot != null)
            scn.BoardAsPilot(scn.GetDSCard("stinger"), scn.GetDSCard(pilot));
        return scn;
    }

    @Test
    public void StingerGuriDeploysThreeLessAboard() {
        var scn = Aboard(null);
        var guri = scn.GetDSCard("guri");
        scn.MoveCardsToDSHand(guri);
        scn.DSActivateForceCheat(8);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(guri);
        scn.DSChooseCard(scn.GetDSCard("stinger"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("stinger"), guri));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void StingerIsImmuneToAttritionLessThanFiveOnlyWhileGuriPilots() {
        for (String pilot : new String[]{"guri", "pilot"}) {
            var scn = Aboard(pilot);
            assertEquals(pilot.equals("guri") ? 5 : 0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("stinger")), scn.epsilon);
        }
    }

    private void CheckDraw(VirtualTableScenario scn, String pile) {
        var stinger = scn.GetDSCard("stinger");
        var top = pile.equals("Reserve Deck") ? scn.GetTopOfDSReserveDeck() : scn.GetTopOfDSForcePile();
        scn.DSUseCardAction(stinger, "Draw top card of " + pile);
        scn.PassAllResponses();
        assertInHand(top);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(stinger));
    }

    @Test
    public void StingerDrawsTopCardOfReserveDeckOnceDuringYourControlPhase() {
        var scn = Aboard("guri");
        scn.SkipToDSTurn(Phase.CONTROL);
        CheckDraw(scn, "Reserve Deck");
    }

    @Test
    public void StingerDrawsDuringOpponentsControlPhaseToo() {
        var scn = Aboard("guri");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("stinger"), "Draw top card of Reserve Deck");
    }

    @Test
    public void StingerDrawsFromForcePileInsteadWithChewieOrLeiaOnTable() {
        for (String character : new String[]{"chewie", "leia"}) {
            var scn = Aboard("guri");
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard(character));
            scn.SkipToDSTurn(Phase.CONTROL);
            CheckDraw(scn, "Force Pile");
        }
    }

    @Test
    public void StingerDoesNotDrawWithAnotherPilotOrInAnotherPhase() {
        var scn = Aboard("pilot");
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("stinger")));
        scn = Aboard("guri");
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("stinger")));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("version", "2240_63");
                    put("current", "1240_63");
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
    public void StingerIsTheSameCardWithTheOldText() {
        var scn = GetVersionScenario();
        LegacyVersionAsserts.assertVersionOf(scn.GetDSCard("current").getBlueprint(), scn.GetDSCard("version").getBlueprint(),
                "May add 1 pilot. Guri deploys -3 aboard. While Guri piloting, during any control phase may draw top card of Reserve Deck (if Chewie or Leia on table, Force Pile instead) and immune to attrition < 5.",
                "1240_63", "", LocalDate.of(2009, 12, 7), LocalDate.of(2012, 7, 21));
    }

    @Test
    public void StingerAndItsCurrentPrintingAreTheSameUniqueCard() {
        var scn = GetVersionScenario();
        var version = scn.GetDSCard("version");
        var current = scn.GetDSCard("current");
        scn.StartGame();
        assertFalse(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), version);
        assertTrue(scn.game().getModifiersQuerying().isUniquenessOnTableLimitReached(scn.gameState(), current));
    }
}
