package com.gempukku.swccgo.achievements.b32;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Cut Them Loose (cut-them-loose), People, 3 points, Light Side.
 * Catalog wording: "Your Arc Welder or 8D8 releases a captive."
 * <p>
 * Played with real cards in {@link CaptureTable}: Arc Welder on R5-D4 releases a Rebel Trooper a Stormtrooper escorts at
 * the Marketplace; 8D8 at Jabba's Palace: Dungeon draws destiny to release the imprisoned Leia.
 */
public class Achievement_cut_them_loose_Tests {
    private static final String ID = "cut-them-loose";

    @Test
    public void CutThemLooseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Cut Them Loose", row.name());
        assertEquals("Your Arc Welder or 8D8 releases a captive.", row.description());
        assertEquals(3, row.points());
        assertEquals("Captives & Creatures", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void ArcWelderReleasingTheEscortedTrooperEarnsItForLightOnly() {
        var scn = CaptureTable.table();
        var r5d4 = scn.GetLSCard("r5d4");
        var trooper = scn.GetLSCard("trooper");
        scn.MoveCardsToLocation(CaptureTable.market(scn), r5d4, scn.GetDSCard("storm"));
        scn.AttachCardsTo(r5d4, scn.GetLSCard("welder"));
        scn.CaptureCardWith(scn.GetDSCard("storm"), trooper);
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(2);
        // 2 Force: release the escorted captive present.
        scn.LSUseCardAction(scn.GetLSCard("welder"), "Release");
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        scn.LSChooseOption("Rally");
        scn.PassAllResponses();

        assertFalse(trooper.isCaptive());
        awards.AssertEarned(scn.LS, ID);
        assertEquals("Rebel Trooper", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void EightD8DrawingFourReleasesLeiaAndEarnsItForLightOnly() {
        var scn = CaptureTable.table();
        var leia = eightD8WithLeiaImprisoned(scn);
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.CONTROL);
        // Destiny 4 > 3: Leia, the only captive there, is released.
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard("eightD8"), "Release");
        scn.PassAllResponses();

        assertFalse(leia.isCaptive());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void EightD8DrawingThreeReleasesNobodyAndEarnsNothing() {
        var scn = CaptureTable.table();
        var leia = eightD8WithLeiaImprisoned(scn);
        var awards = AchievementRecorder.attach(scn);

        scn.SkipToLSTurn(Phase.CONTROL);
        // Destiny 3 is not more than 3: failed.
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("eightD8"), "Release");
        scn.PassAllResponses();

        assertTrue(leia.isCaptive());
        awards.AssertNobodyEarned(ID);
    }

    /** Jabba's Palace: Dungeon on table, Leia imprisoned there (put in place) and 8D8 with her. */
    private static com.gempukku.swccgo.game.PhysicalCardImpl eightD8WithLeiaImprisoned(com.gempukku.swccgo.framework.VirtualTableScenario scn) {
        var dungeon = scn.GetDSCard("dungeon");
        var leia = scn.GetLSCard("leia");
        scn.MoveLocationToTable(dungeon);
        scn.MoveCardsToLocation(dungeon, scn.GetLSCard("eightD8"));
        scn.gameState().imprisonCharacter(scn.game(), leia, dungeon);
        assertTrue(leia.isImprisoned());
        return leia;
    }
}
