package com.gempukku.swccgo.achievements.b10;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * This May Smell Bad, Kid (this-may-smell-bad-kid), Plays, 1 point, Light Side.
 * Catalog wording: "You play I Thought They Smelled Bad On The Outside."
 * <p>
 * I Thought They Smelled Bad On The Outside (3_43): "Sacrifice (lose) your creature vehicle to protect one character
 * present from Exposure, Ice Storm, Frostbite and Gravel Storm for remainder of turn. ... OR Double Tzizvvt's power
 * until he moves." Played in Light's control phase at Tatooine: Marketplace. The near miss sacrifices a Tauntaun
 * (3_70) through the Tauntaun's own text instead.
 */
public class Achievement_this_may_smell_bad_kid_Tests {
    private static final String ID = "this-may-smell-bad-kid";

    private static VirtualTableScenario table() {
        return B10Table.open(
                new HashMap<>() {{
                    put("smelled", "3_43");
                    put("ronto", "7_155");
                    put("tauntaun", "3_70");
                    put("luke", "1_19");
                    put("tzizvvt", "2_22");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
    }

    @Test
    public void ThisMaySmellBadKidCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("This May Smell Bad, Kid", row.name());
        assertEquals("You play I Thought They Smelled Bad On The Outside.", row.description());
        assertEquals(1, row.points());
        assertEquals("Interrupts & Effects", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void SacrificingARontoForLukeEarnsItForLightOnly() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var ronto = scn.GetLSCard("ronto");
        var smelled = scn.GetLSCard("smelled");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, ronto, scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(smelled);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(smelled, "Sacrifice");
        scn.LSChooseCard(ronto);
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertEquals(Zone.TOP_OF_LOST_PILE, ronto.getZone());

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void DoublingTzizvvtEarnsIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var tzizvvt = scn.GetLSCard("tzizvvt");
        var smelled = scn.GetLSCard("smelled");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, tzizvvt);
        scn.MoveCardsToLSHand(smelled);

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(smelled, "Double");
        scn.LSChooseCard(tzizvvt);
        scn.PassAllResponses();
        // Tzizvvt's power 2, doubled.
        assertEquals(4, scn.GetPower(tzizvvt));

        awards.AssertEarned(scn.LS, ID);
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void TheTauntaunSacrificingItselfDoesNotEarnIt() {
        var scn = table();
        var site = scn.GetDSStartingLocation();
        var tauntaun = scn.GetLSCard("tauntaun");
        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToLocation(site, tauntaun);
        scn.BoardAsPassenger(tauntaun, scn.GetLSCard("luke"));

        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(tauntaun);
        scn.PassAllResponses();
        // Luke is lost with his mount: Light picks the order the two go to the Lost Pile.
        scn.LSChooseCard(tauntaun);
        scn.PassAllResponses();
        assertTrue(scn.GetLSLostPile().contains(tauntaun));

        awards.AssertNobodyEarned(ID);
    }
}
