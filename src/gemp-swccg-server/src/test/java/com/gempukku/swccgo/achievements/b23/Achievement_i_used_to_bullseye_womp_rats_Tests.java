package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/**
 * I Used To Bullseye Womp Rats (i-used-to-bullseye-womp-rats), People, 3 points, Light Side.
 * Catalog wording: "Your Luke's T-16 Skyhopper bullseyes a Womp Rat."
 * <p>
 * Luke's T-16 Skyhopper (102_4): "May 'bullseye' one Womp Rat per turn." Womp Rat (7_215): "Lost if 'bullseyed' by
 * Luke's T-16 Skyhopper present." Both at Tatooine: Desert, Luke piloting.
 */
public class Achievement_i_used_to_bullseye_womp_rats_Tests {
    private static final String ID = "i-used-to-bullseye-womp-rats";

    @Test
    public void IUsedToBullseyeWompRatsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("I Used To Bullseye Womp Rats", row.name());
        assertEquals("Your Luke's T-16 Skyhopper bullseyes a Womp Rat.", row.description());
        assertEquals(3, row.points());
        assertEquals("People", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void LukesSkyhopperBullseyesTheWompRatAndEarnsItForLightOnly() {
        var scn = CreatureTable.table();
        var desert = scn.GetDSCard("desert");
        var t16 = scn.GetLSCard("t16");
        var rat = scn.GetDSCard("rat");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, t16, rat);
        scn.BoardAsPilot(t16, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);

        scn.LSUseCardAction(t16, "'Bullseye' a Womp Rat");
        scn.LSChooseCard(rat);
        // The bullseye is what the row rewards. (GEMP's Womp Rat looks for Luke's X-34 Landspeeder, not the T-16,
        // so the rat is not made lost here; that is a card bug noted in batch-b23.md.)
        scn.PassAllResponses();

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
        assertEquals(1, awards.Count(scn.LS, ID));
    }

    @Test
    public void ThePlainIncomSkyhopperHasNoBullseyeAndEarnsNothing() {
        var scn = CreatureTable.table();
        var desert = scn.GetDSCard("desert");
        var incom = scn.GetLSCard("incom");
        var rat = scn.GetDSCard("rat");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, incom, rat);
        scn.BoardAsPilot(incom, scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);

        // Incom T-16 Skyhopper (2_75) has no 'bullseye'; Light plays on to its battle phase.
        assertFalse(scn.LSCardActionAvailable(incom, "'Bullseye'"));
        scn.SkipToPhase(Phase.BATTLE);

        awards.AssertNobodyEarned(ID);
    }

    @Test
    public void BullseyeingInTwoTurnsStillEarnsItOnce() {
        var scn = CreatureTable.table();
        var desert = scn.GetDSCard("desert");
        var t16 = scn.GetLSCard("t16");
        var rat = scn.GetDSCard("rat");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, t16, rat);
        scn.BoardAsPilot(t16, scn.GetLSCard("luke"));

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(t16, "'Bullseye' a Womp Rat");
        scn.LSChooseCard(rat);
        scn.PassAllResponses();
        // The rat stays (see the first test), so it can be 'bullseyed' again next turn.
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(t16, "'Bullseye' a Womp Rat");
        scn.LSChooseCard(rat);
        scn.PassAllResponses();

        assertEquals(1, awards.Count(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }
}
