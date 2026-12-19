package com.gempukku.swccgo.achievements.b04;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.GameUtils;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Marksman (marksman), People, 3 points, Dark Side.
 * Catalog wording: "Your Weequay Marksman or your IG-88 'assassinates' an opponent's character."
 * <p>
 * Weequay Marksman (Jabba's Palace): may use 2 Force to 'assassinate' any character just 'hit' by him (the victim is
 * immediately lost). Dark battles at Tatooine: Marketplace and the Marksman fires his Blaster Rifle (destiny + 1 >
 * defense value hits) at a Rebel Trooper (defense value 1).
 */
public class Achievement_marksman_Tests {
    private static final String ID = "marksman";

    private static VirtualTableScenario table() {
        return B04Table.open(
                new HashMap<>() {{
                    put("rebel", "1_028");     // Rebel Trooper (Premiere), defense value 1
                    put("rebel2", "1_028");
                }},
                new HashMap<>() {{
                    put("marksman", "6_132");     // Weequay Marksman (Jabba's Palace)
                    put("rifle", "1_312");     // Blaster Rifle (Premiere)
                }});
    }

    @Test
    public void MarksmanCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Marksman", row.name());
        assertEquals("Your Weequay Marksman or your IG-88 'assassinates' an opponent's character.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Dark Side", row.side());
    }

    /** Dark battles at the Marketplace; the Marksman's Blaster Rifle hits the Rebel Trooper (destiny 1 + 1 = 2 > 1). */
    private static void marksmanHitsTheRebelTrooper(VirtualTableScenario scn) {
        var site = B04Table.marketplace(scn);
        var marksman = scn.GetDSCard("marksman");
        var rifle = scn.GetDSCard("rifle");
        var rebel = scn.GetLSCard("rebel");
        scn.MoveCardsToLocation(site, marksman, rebel, scn.GetLSCard("rebel2"));
        scn.AttachCardsTo(marksman, rifle);
        scn.DSActivateForceCheat(5);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(1);
        scn.DSUseCardAction(rifle, "Fire");
        scn.DSChooseCard(rebel);
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassResponses("ABOUT_TO_BE_HIT");
        assertTrue(rebel.isHit());
    }

    @Test
    public void MarksmanAssassinatingTheCharacterHeHitEarnsItForDarkOnly() {
        var scn = table();
        var rebel = scn.GetLSCard("rebel");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        marksmanHitsTheRebelTrooper(scn);

        // "Hit" responses: Light is asked first and passes; the Marksman uses 2 Force to 'assassinate' the Rebel Trooper.
        scn.LSPass();
        scn.DSUseCardAction(scn.GetDSCard("marksman"), "assassinate");
        scn.DSChooseCard(rebel);
        scn.PassAllResponses();
        assertEquals(Zone.LOST_PILE, GameUtils.getZoneFromZoneTop(rebel.getZone()));

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
    }

    @Test
    public void MarksmanHittingWithoutAssassinatingDoesNotEarnIt() {
        var scn = table();
        var rebel = scn.GetLSCard("rebel");
        B04Table.start(scn);
        var awards = AchievementRecorder.attach(scn);
        marksmanHitsTheRebelTrooper(scn);

        // Dark lets the hit stand without 'assassinating': the Rebel Trooper stays on table, 'hit'.
        scn.PassAllResponses();
        assertTrue(rebel.getZone().isInPlay());

        awards.AssertNobodyEarned(ID);
    }
}
