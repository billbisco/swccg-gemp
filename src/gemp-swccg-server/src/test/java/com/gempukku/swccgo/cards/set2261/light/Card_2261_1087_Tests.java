package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.cards.LegacyVersionAssertions.assertLegacyVersion;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Strong Is Vader PC-E1 version of 1261_87. */
public class Card_2261_1087_Tests {
    @Test public void StrongIsVaderStrongIsVaderUsesTheExactLegacyEpicEventPrinting() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("strong", "2261_1087")), new HashMap<>(),
                40, 40, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "legacy");
        var b = scn.GetLSCard("strong").getBlueprint();
        assertEquals(Title.Strong_Is_Vader, b.getTitle()); assertEquals(0, b.getDestiny(), scn.epsilon);
        assertEquals(Uniqueness.UNIQUE, b.getUniqueness()); assertFalse(b.hasVirtualSuffix());
        assertEquals(Side.LIGHT, b.getSide()); assertEquals(Rarity.V, b.getRarity());
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_6_1, b.getExpansionSet());
        scn.BlueprintCardTypeCheck(b, new ArrayList<>(List.of(CardType.EPIC_EVENT)));
        scn.BlueprintIconCheck(b, new ArrayList<>(List.of(Icon.EPIC_EVENT, Icon.DEATH_STAR_II, Icon.LEGACY_BLOCK_6)));
        scn.BlueprintKeywordCheck(b, new ArrayList<>());
    }


    @Test public void StrongIsVaderADifferentPrintingOfTheObjectiveDoesNotAllowStrongToDeploy() {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("otherObjective", "7_138", "strong", "2261_1087")),
                new HashMap<>(), 40, 40, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "legacy");
        scn.StartGame();
        var other = scn.GetLSCard("otherObjective");
        scn.MoveCardsToLSSideOfTable(other);
        assertEquals(Title.Mind_What_You_Have_Learned, other.getBlueprint().getTitle());
        assertFalse(Filters.icon(Icon.LEGACY_BLOCK_6).accepts(scn.game(), other));
        var strong = scn.GetLSCard("strong");
        scn.MoveCardsToLSHand(strong); scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(strong));
        assertEquals(Zone.HAND, strong.getZone());
    }


    // GEMP offers Strong Is Vader through the objective's deployment rather than from hand, so these check the
    // printed deploy requirement ("If [Virtual Block 6] Mind What You Have Learned on table") directly.
    @Test public void StrongIsVaderTheSet25VirtualObjectiveDoesNotSatisfyTheDeployRequirement() { assertFalse(requirementWith("225_53")); }
    @Test public void StrongIsVaderTheLegacyVirtualObjectiveSatisfiesTheDeployRequirement() { assertTrue(requirementWith("1261_108")); }
    @Test public void StrongIsVaderTheOriginalSpecialEditionObjectiveDoesNotSatisfyTheDeployRequirement() { assertFalse(requirementWith("7_138")); }
    @Test public void StrongIsVaderNoObjectiveOnTableDoesNotSatisfyTheDeployRequirement() { assertFalse(requirementWith(null)); }

    private boolean requirementWith(String objective) {
        var ls = new HashMap<String, String>(Map.of("strong", "2261_1087"));
        if (objective != null) ls.put("objective", objective);
        var scn = new VirtualTableScenario(ls,
                new HashMap<>(), 40, 40, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "legacy");
        scn.StartGame();
        if (objective != null) {
            var card = scn.GetLSCard("objective");
            scn.MoveCardsToLSSideOfTable(card);
            assertEquals(Title.Mind_What_You_Have_Learned, card.getBlueprint().getTitle());
        }
        var strong = scn.GetLSCard("strong");
        return new PrintedDeployRequirement().isMet(scn, strong);
    }

    private VirtualTableScenario scenario() {
        return new VirtualTableScenario(new HashMap<>(Map.of("v", "2261_1087", "current", "1261_87")), new HashMap<>(Map.of()),
                10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void StrongIsVaderIdentityAndVersionInfo() {
        var scn = scenario();
        assertLegacyVersion(scn.GetLSCard("v").getBlueprint(), scn.GetLSCard("current").getBlueprint(), "1261_87", "PC-E1",
                LocalDate.of(2009, 9, 21), LocalDate.of(2012, 7, 21),
                "If [Virtual Block 6] Mind What You Have Learned on table, deploy on table with up to 6 Jedi Tests under here from outside your deck. You may not Force drain at Dagobah locations or deploy asteroid sectors, [Maintenance] cards, or [Permanent Weapon] cards. Whenever you draw training destiny, draw two and choose one. You may retrieve 3 Force whenever you complete a Jedi Test. Completed Jedi Tests are placed on table and are suspended (not lost) whenever character who completed them not on table.");
    }

    private static class PrintedDeployRequirement extends Card2261_1087 {
        boolean isMet(VirtualTableScenario scn, PhysicalCardImpl card) {
            return checkGameTextDeployRequirements(scn.LS, scn.game(), card, null, false);
        }
    }

}
