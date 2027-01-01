package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * Lobot's Implant (lobots-implant), Plays, 3 points, Light Side.
 * Catalog wording: "You play or deploy a card stored on your Cyborg Construct."
 * <p>
 * Cyborg Construct (5_13, on Kabe, an alien of ability 1): "Each turn, you may 'store' one card from hand face-down
 * here. ... You may play or deploy cards from here as if from hand." Light stores a Rebel Trooper in its deploy phase,
 * the opponent passes, and Light deploys it from the Construct. See {@link DeviceTable}.
 */
public class Achievement_lobots_implant_Tests {
    private static final String ID = "lobots-implant";

    @Test
    public void LobotsImplantCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Lobot's Implant", row.name());
        assertEquals("You play or deploy a card stored on your Cyborg Construct.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Light Side", row.side());
    }

    private static final String STORE = "'Store'";

    /** Kabe carries the Cyborg Construct at Light's site; the troopers are in Light's hand; Light's deploy phase. */
    private static void construct(VirtualTableScenario scn) {
        var kabe = scn.GetLSCard("kabe");
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), kabe);
        scn.AttachCardsTo(kabe, scn.GetLSCard("construct"));
        scn.MoveCardsToLSHand(scn.GetLSCard("trooper"), scn.GetLSCard("trooper2"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(4);
    }

    /** Light stores {@code card} on the Construct; Dark passes the next action window. */
    private static void store(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl card) {
        scn.LSUseCardAction(scn.GetLSCard("construct"), STORE);
        scn.LSChooseCard(card);
        scn.PassAllResponses();
        assertInZone(Zone.STACKED_FACE_DOWN, card);
        scn.DSPass();
    }

    /** Light deploys {@code trooper} to its site (from wherever it is). */
    private static void deployTrooper(VirtualTableScenario scn, com.gempukku.swccgo.game.PhysicalCardImpl trooper) {
        scn.LSDeployCard(trooper);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertInZone(Zone.AT_LOCATION, trooper);
    }

    @Test
    public void DeployingTheStoredTrooperEarnsItForLightOnly() {
        var scn = DeviceTable.table();
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        construct(scn);

        store(scn, trooper);
        deployTrooper(scn, trooper);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void DeployingTheOtherTrooperFromHandEarnsNothing() {
        var scn = DeviceTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        construct(scn);

        // The first trooper is stored; the second one deploys from hand.
        store(scn, scn.GetLSCard("trooper"));
        deployTrooper(scn, scn.GetLSCard("trooper2"));

        awards.AssertNobodyEarned(ID);
    }
}
