package com.gempukku.swccgo.cards.set2261.light;

import com.gempukku.swccgo.cards.set1261.light.Card1261_087;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Strong Is Vader: which Mind What You Have Learned each published text asks for. The first sheet, the PC card list and
 * the PC card image print [Virtual]; the revised sheet and the Master List print the Virtual Block 6 mark.
 */
public class StrongIsVaderObjectiveVersionsTests {

    private void check(String version, boolean set25, boolean virtualBlock6) {
        assertEquals(set25, requirementWith(version, "225_53"));
        assertEquals(virtualBlock6, requirementWith(version, "1261_108"));
        assertFalse(requirementWith(version, "7_138"));
    }

    private boolean requirementWith(String version, String objective) {
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("strong", version, "objective", objective)),
                new HashMap<>(), 40, 40, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "legacy");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("objective"));
        var strong = scn.GetLSCard("strong");
        boolean virtualBlock6Text = version.equals("1261_87") || version.equals("2261_1087");
        assertTrue(strong.getBlueprint().getGameText().startsWith(virtualBlock6Text ? "If [Virtual Block 6] Mind" : "If [Virtual] Mind"));
        return switch (version) {
            case "2261_87" -> new Card2261_087() { boolean met() { return checkGameTextDeployRequirements(scn.LS, scn.game(), strong, null, false); } }.met();
            case "2261_1087" -> new Card2261_1087() { boolean met() { return checkGameTextDeployRequirements(scn.LS, scn.game(), strong, null, false); } }.met();
            case "2261_2087" -> new Card2261_2087() { boolean met() { return checkGameTextDeployRequirements(scn.LS, scn.game(), strong, null, false); } }.met();
            case "2261_3087" -> new Card2261_3087() { boolean met() { return checkGameTextDeployRequirements(scn.LS, scn.game(), strong, null, false); } }.met();
            default -> new Card1261_087() { boolean met() { return checkGameTextDeployRequirements(scn.LS, scn.game(), strong, null, false); } }.met();
        };
    }

    @Test public void FirstSheetTakesAnyVirtualObjective() { check("2261_87", true, true); }
    @Test public void RevisedSheetTakesOnlyTheVirtualBlock6Objective() { check("2261_1087", false, true); }
    @Test public void CardListTakesAnyVirtualObjective() { check("2261_2087", true, true); }
    @Test public void CardImageTakesAnyVirtualObjective() { check("2261_3087", true, true); }
    @Test public void MasterListTakesOnlyTheVirtualBlock6Objective() { check("1261_87", false, true); }
}
