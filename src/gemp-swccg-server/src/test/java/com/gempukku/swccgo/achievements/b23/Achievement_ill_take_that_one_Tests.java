package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * I'll Take That One (ill-take-that-one), Plays, 3 points, Generic.
 * Catalog wording: "Your Caller steals a droid held by a Restraining Bolt."
 * <p>
 * Caller (Dark 1_200 on an Imperial or Jawa, Light 1_34 on a Rebel or Jawa): "During your control phase, may steal one
 * droid at same site if it is controlled by a Restraining Bolt. After droid is stolen, Restraining Bolt returns to
 * owner's hand." Restraining Bolt (Dark 1_205, Light 1_38): "Deploy on any droid at any site." Played at Jabba's
 * Palace: Droid Workshop. See {@link DeviceTable}.
 */
public class Achievement_ill_take_that_one_Tests {
    private static final String ID = "ill-take-that-one";

    @Test
    public void IllTakeThatOneCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I'll Take That One", row.name());
        assertEquals("Your Caller steals a droid held by a Restraining Bolt.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    /** Dark's Stormtrooper with a Caller and Light's R2-D2 (with Dark's Restraining Bolt if {@code bolted}) at the Droid Workshop. */
    static void darkCallerTable(VirtualTableScenario scn, boolean bolted) {
        var workshop = scn.GetDSCard("workshop");
        scn.MoveLocationToTable(workshop);
        scn.MoveCardsToLocation(workshop, scn.GetDSCard("stormtrooper"), scn.GetLSCard("r2"));
        scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("caller"));
        if (bolted)
            scn.AttachCardsTo(scn.GetLSCard("r2"), scn.GetDSCard("bolt"));
    }

    /** Dark's control phase: its Caller steals R2-D2. */
    static void darkCallerStealsR2(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(scn.GetDSCard("caller"), "Steal droid");
        scn.DSChooseCard(scn.GetLSCard("r2"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("r2").isStolen());
        assertEquals(scn.DS, scn.GetLSCard("r2").getOwner());
    }

    @Test
    public void DarkCallerStealsTheBoltedR2AndEarnsItForDarkOnly() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkCallerTable(scn, true);

        darkCallerStealsR2(scn);
        // "After droid is stolen, Restraining Bolt returns to owner's hand."
        assertInZone(Zone.HAND, scn.GetDSCard("bolt"));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void LightCallerStealsTheBoltedEv9d9AndEarnsItForLightOnly() {
        var scn = DeviceTable.table();
        var workshop = scn.GetDSCard("workshop");
        var ev9d9 = scn.GetDSCard("ev9d9");
        var caller = scn.GetLSCard("caller");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(workshop);
        scn.MoveCardsToLocation(workshop, scn.GetLSCard("trooper"), ev9d9);
        scn.AttachCardsTo(scn.GetLSCard("trooper"), caller);
        scn.AttachCardsTo(ev9d9, scn.GetLSCard("bolt"));
        scn.SkipToLSTurn(Phase.CONTROL);

        scn.LSUseCardAction(caller, "Steal droid");
        scn.LSChooseCard(ev9d9);
        scn.PassAllResponses();
        assertTrue(ev9d9.isStolen());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void ADroidWithoutARestrainingBoltCannotBeCalledAndEarnsNothing() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        darkCallerTable(scn, false);
        scn.SkipToPhase(Phase.CONTROL);

        // No bolt on R2-D2: the Caller has nothing to steal; Dark plays on to its deploy phase.
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("caller"), "Steal droid"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.GetLSCard("r2").isStolen());

        awards.AssertNobodyEarned(ID);
    }
}
