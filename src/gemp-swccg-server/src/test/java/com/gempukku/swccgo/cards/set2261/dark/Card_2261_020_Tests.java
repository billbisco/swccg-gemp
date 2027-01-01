package com.gempukku.swccgo.cards.set2261.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.MayNotBeGrabbedModifier;
import com.gempukku.swccgo.logic.modifiers.ModifierType;

import org.junit.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Pre-errata A Useless Gesture (V) (Sep 2009 sheet), a version of 1261_20: no "(if possible)". */
public class Card_2261_020_Tests {
    private VirtualTableScenario scenario() {
        var light = new HashMap<String, String>();
        light.put("revolution", "1_62");
        var dark = new HashMap<String, String>();
        dark.put("gesture", "2261_20");
        return new VirtualTableScenario(light, dark, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }


    @Test
    public void AUselessGestureVDoesNotCancelRevolution() {
        var scn = scenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("gesture"));
        var revolution = scn.GetLSCard("revolution");
        scn.MoveCardsToLSHand(revolution);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(5);
        assertTrue(scn.LSDeployAvailable(revolution));
        scn.LSDeployCard(revolution);
        if (scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()))
            scn.LSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.ATTACHED, revolution);
        scn.SkipToPhase(Phase.BATTLE);
        assertInZone(Zone.ATTACHED, revolution);
    }

    private VirtualTableScenario versionScenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("grabbable", "1_72", "copy", "1_73")),
                new HashMap<>(Map.of("gesture", "2261_20", "current", "1261_20")), 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void AUselessGestureOriginalIdentity() {
        var scn = versionScenario();
        assertLegacyVersion(scn.GetDSCard("gesture").getBlueprint(), scn.GetDSCard("current").getBlueprint(), "1261_20", "",
                LocalDate.of(2009, 9, 4), LocalDate.of(2012, 7, 21),
                "Plays on table. In order to play an Interrupt from Lost Pile, opponent must first stack it here and use +1 Force for each card here, even if Interrupt is normally free.");
    }

    private boolean mayNotPlay(VirtualTableScenario scn, String name) {
        return !scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.gameState(), ModifierType.MAY_NOT_PLAY,
                scn.GetLSCard(name)).isEmpty();
    }

    @Test
    public void AUselessGestureOriginalStopsInterruptsFromLostPileThatCannotBeStackedHere() {
        for (boolean original : java.util.List.of(true, false)) {
            var scn = versionScenario();
            var gesture = scn.GetDSCard(original ? "gesture" : "current");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(gesture);
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("grabbable"), scn.GetLSCard("copy"));
            assertEquals(false, mayNotPlay(scn, "grabbable"));
            assertEquals(false, mayNotPlay(scn, "copy"));
            // an Interrupt that may not be 'grabbed' cannot be stacked here
            scn.ApplyAdHocModifier(new MayNotBeGrabbedModifier(gesture, Filters.sameCardId(scn.GetLSCard("copy"))));
            assertEquals(original, mayNotPlay(scn, "copy"));
            assertEquals(false, mayNotPlay(scn, "grabbable"));
        }
    }

    private VirtualTableScenario GetPrintedScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                }},
                new HashMap<>() {{
                    put("gesture", "2261_20");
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
    public void AUselessGestureStatsIconsAndKeywordsAreCorrect() {
        var scn = GetPrintedScenario();
        var card = scn.GetDSCard("gesture").getBlueprint();

        assertEquals("A Useless Gesture", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.GRABBER);
            add(Icon.REFLECTIONS_III);
            add(Icon.LEGACY_BLOCK_D);
        }});
    }

}
