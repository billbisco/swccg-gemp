package com.gempukku.swccgo.cards.set2220.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Maneuvering Flaps: original (pre-errata) version of 1220_128. */
public class Card_2220_128_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("flaps", "2220_128");
                    put("luke", "1_19"); // matching pilot of Rogue 1
                    put("rogue1", "3_66");
                    put("rogue2", "3_67");
                    put("leia", "1_17");
                    put("xwing", "1_146");
                    put("otherpilot", "1_28");
                }},
                new HashMap<>() {{
                    put("alter", "1_234");
                    put("vader", "1_168");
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
    public void ManeuveringFlapsStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("flaps").getBlueprint();

        assertEquals("Maneuvering Flaps", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.SPECIAL_EDITION);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String REVEAL = "Reveal pilot or unpiloted combat vehicle from hand";

    private VirtualTableScenario OnTable(String inHand, String... inReserve) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("flaps"));
        scn.MoveCardsToLSHand(scn.GetLSCard(inHand));
        scn.LSActivateForceCheat(10);
        scn.SkipToLSTurn(Phase.DEPLOY);
        for (String card : inReserve)
            scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard(card));
        return scn;
    }

    private void DeployBoth(String inHand, String inReserve) {
        var scn = OnTable(inHand, "leia", inReserve);
        scn.LSUseCardAction(scn.GetLSCard("flaps"), REVEAL);
        scn.LSChooseCard(scn.GetLSCard(inHand));
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard(inReserve));
        scn.PassAllResponses();
        // The only exterior site
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("rogue1"));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("rogue1"), scn.GetLSCard("luke")));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("flaps")));
    }

    @Test
    public void ManeuveringFlapsRevealsCombatVehicleToDeployItWithItsMatchingPilot() {
        DeployBoth("rogue1", "luke");
    }

    @Test
    public void ManeuveringFlapsRevealsPilotToDeployHimWithHisMatchingCombatVehicle() {
        DeployBoth("luke", "rogue1");
    }

    @Test
    public void ManeuveringFlapsNeedsAPilotOrCombatVehicleInHand() {
        for (String card : new String[]{"leia", "xwing"}) {
            var scn = OnTable(card, "luke");
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("flaps")));
        }
    }

    @Test
    public void ManeuveringFlapsIsForYourDeployPhaseOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("flaps"));
        scn.MoveCardsToLSHand(scn.GetLSCard("rogue1"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("flaps")));
    }

    protected VirtualTableScenario GetVersionScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("version", "2220_128");
                    put("current", "1220_128");
                }},
                new HashMap<>() {{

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
    public void ManeuveringFlapsVersionHasTheOldTextAndVersionInfo() {
        var scn = GetVersionScenario();
        var card = scn.GetLSCard("version").getBlueprint();
        var current = scn.GetLSCard("current").getBlueprint();

        assertEquals(current.getTitle(), card.getTitle());
        assertEquals(current.getUniqueness(), card.getUniqueness());
        assertEquals(current.getSide(), card.getSide());
        assertEquals(current.hasVirtualSuffix(), card.hasVirtualSuffix());
        assertEquals(current.getCardTypes(), card.getCardTypes());
        for (Icon icon : Icon.values())
            assertEquals(icon.name(), current.getIconCount(icon), card.getIconCount(icon));
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertTrue(card.isLegacy());
        assertEquals("Deploy on table. During your deploy phase, may reveal an unpiloted combat vehicle from hand to [upload] its matching pilot character (or vice versa) and deploy both simultaneously. (Immune to Alter.)",
                card.getGameText());
        var version = card.getLegacyVersion();
        assertEquals("1220_128", version.currentPrintingId());
        assertEquals("", version.label());
        assertEquals(LocalDate.of(2009, 12, 7), version.printedOn());
        assertEquals(LocalDate.of(2012, 2, 7), version.supersededOn());
        assertEquals(GameUtils.getFullName(current), GameUtils.getFullName(card));
    }

    @Test
    public void ManeuveringFlapsMayBeSuspended() {
        var scn = GetVersionScenario();
        var flaps = scn.GetLSCard("version");
        var current = scn.GetLSCard("current");

        //test1: the current card may not be suspended; the original may
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(flaps, current);
        assertTrue(scn.game().getModifiersQuerying().isProhibitedFromBeingSuspended(scn.gameState(), current));
        assertFalse(scn.game().getModifiersQuerying().isProhibitedFromBeingSuspended(scn.gameState(), flaps)); //test1
    }
}
