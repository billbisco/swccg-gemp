package com.gempukku.swccgo.achievements.b21;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

/**
 * He Will Be A Jedi, I Promise (he-will-be-a-jedi-i-promise), Plays group, 3 points, Generic.
 * Catalog wording: "Your character takes up the lightsaber of a lost character."
 * Counted: Weapon Of A Fallen Mentor deployed, a lightsaber deployed on your character from your Lost Pile
 * (Qui-Gon Jinn, Jedi Master), or a lightsaber stolen out of a pile onto your character (Aurra Sing).
 * Cards and table: see {@link SaberTable}.
 */
public class Achievement_he_will_be_a_jedi_i_promise_Tests {
    private static final String ID = "he-will-be-a-jedi-i-promise";

    @Test
    public void HeWillBeAJediIPromiseCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("He Will Be A Jedi, I Promise", row.name());
        assertEquals("Your character takes up the lightsaber of a lost character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Weapons & Devices", row.group());
        assertEquals("Generic", row.side());
    }

    @Test
    public void QuiGonDeploysHisLightsaberFromTheLostPileEarningItForLightOnly() {
        var scn = SaberTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SaberTable.quiGonTakesUpTheLostSaber(scn);

        assertEquals(scn.GetLSCard("quigon"), scn.GetLSCard("quigonSaber").getAttachedTo());
        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void QuiGonsLightsaberDeployedFromHandEarnsNothing() {
        var scn = SaberTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SaberTable.quiGonsSaberDeploysFromHand(scn);

        assertEquals(scn.GetLSCard("quigon"), scn.GetLSCard("quigonSaber").getAttachedTo());
        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void AurraSingStealsLukesLightsaberEarningItForDarkOnly() {
        var scn = SaberTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SaberTable.lukeIsLostWhereAurraIsPresent(scn);
        SaberTable.aurraStealsTheSaber(scn);

        assertEquals(scn.GetDSCard("aurra"), scn.GetLSCard("lukeSaber").getAttachedTo());
        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void AurraSingLeavingTheLightsaberInTheLostPileEarnsNothing() {
        var scn = SaberTable.table();
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        SaberTable.lukeIsLostWhereAurraIsPresent(scn);
        scn.PassAllResponsesUntil("Choose Battle action");

        assertInZone(Zone.LOST_PILE, scn.GetLSCard("lukeSaber"));
        awards.AssertNobodyEarned(ID);
    }
}
