package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Express Delivery (express-delivery), Plays group, 3 points, Generic.
 * Catalog wording: "Your Elis Helrot, Nabrun Leids, Lana Dobreed or Odin Nesloor transports 3 or more of your characters at once."
 * <p>
 * One 'transport' moves the characters together (see TransportTable).
 */
public class Achievement_express_delivery_Tests {
    private static final String ID = "express-delivery";

    @Test
    public void ExpressDeliveryCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Express Delivery", row.name());
        assertEquals("Your Elis Helrot, Nabrun Leids, Lana Dobreed or Odin Nesloor transports 3 or more of your characters at once.", row.description());
        assertEquals(3, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void ElisHelrotTransportingThreeEarnsItForDarkOnly() {
        var scn = TransportTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        TransportTable.darkTransports(scn, 3);

        awards.AssertEarned(scn.DS, ID);
        assertEquals("3", awards.Detail(scn.DS, ID));
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void NabrunLeidsTransportingThreeEarnsItForLightOnly() {
        var scn = TransportTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        TransportTable.lightTransports(scn, 3);

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TransportingTwoOfThreeDoesNotEarnIt() {
        var scn = TransportTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        TransportTable.darkTransports(scn, 2);

        awards.AssertNobodyEarned(ID);
    }
}
