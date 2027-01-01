package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Often Tries To Lick Passersby (often-tries-to-lick-passersby), People, 3 points, Light Side.
 * Catalog wording: "Your Ghoel stops an opponent's character from applying ability toward drawing battle destiny."
 * <p>
 * Ghoel (6_16, Jabba's Palace): "Deploys only at interior sites. Cannot move. During a battle at same site, may target
 * one character present. Draw destiny. If destiny +3 &gt; ability, target may not use ability toward drawing battle
 * destiny this turn." Hook: Ghoel reports the card fact ghoel with the target on success. Light's Ghoel and Luke
 * Skywalker (1_19, ability 4) battle Dark's Stormtrooper (1_194, ability 1) at Jabba's Palace: Audience Chamber
 * (6_81). The near miss targets Light's own Luke (destiny 2 + 3 = 5 &gt; 4: it works, but on Light's own card).
 */
public class Achievement_often_tries_to_lick_passersby_Tests {
    private static final String ID = "often-tries-to-lick-passersby";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("ghoel", "6_16");
                    put("luke", "1_19");
                    put("chamber", "6_81");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        var chamber = scn.GetLSCard("chamber");
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("ghoel"), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.LSInitiateBattle(chamber);
        scn.PassAllResponsesUntil("Choose weapons segment action");
        return scn;
    }

    /** In the weapons segment, Ghoel targets {@code target}; Light's destiny is 2. */
    private static void ghoelTargets(VirtualTableScenario scn, PhysicalCardImpl target) {
        scn.PrepareLSDestiny(2);
        scn.LSUseCardAction(scn.GetLSCard("ghoel"));
        scn.LSChooseCard(target);
        scn.PassAllResponsesUntil("Choose weapons segment action");
        // Destiny 2 + 3 = 5 beats both ability 1 and ability 4.
        assertEquals(0, scn.GetBattleDestinyAbility(target));
    }

    @Test
    public void OftenTriesToLickPassersbyCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Often Tries To Lick Passersby", row.name());
        assertEquals("Your Ghoel stops an opponent's character from applying ability toward drawing battle destiny.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void GhoelStoppingTheStormtrooperEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        ghoelTargets(scn, scn.GetDSCard("trooper"));

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Stormtrooper", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void GhoelStoppingLightsOwnLukeEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        ghoelTargets(scn, scn.GetLSCard("luke"));

        awards.AssertNobodyEarned(ID);
    }
}
