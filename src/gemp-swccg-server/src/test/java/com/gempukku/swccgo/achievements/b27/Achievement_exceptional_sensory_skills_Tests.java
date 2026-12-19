package com.gempukku.swccgo.achievements.b27;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Exceptional Sensory Skills (exceptional-sensory-skills), People, 3 points, Light Side.
 * Catalog wording: "Your Plo Koon at the Jedi Council Chamber cancels a battle or weapon destiny and causes a re-draw."
 * <p>
 * Plo Koon (12_21, Coruscant): "Deploys only to Jedi Council Chamber. While at Jedi Council Chamber, immune to
 * attrition and, once per turn if a weapon or battle destiny was just drawn, may cancel and cause a re-draw." Hook: Plo
 * Koon reports the card fact plo-koon-redraw after the cancel. Light's Plo Koon (power 6, ability 5) battles a
 * Stormtrooper (1_194) at Coruscant: Jedi Council Chamber (12_76); Light's battle destiny 1 is canceled and re-drawn as
 * 5. The near miss keeps the 1.
 */
public class Achievement_exceptional_sensory_skills_Tests {
    private static final String ID = "exceptional-sensory-skills";

    private static VirtualTableScenario table() {
        var scn = B27Table.open(
                new HashMap<>() {{
                    put("plo", "12_21");
                    put("chamber", "12_76");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }});
        scn.StartGame();
        var chamber = scn.GetLSCard("chamber");
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, scn.GetLSCard("plo"), scn.GetDSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(2);
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(1);
        scn.LSInitiateBattle(chamber);
        scn.SkipToPowerSegment();
        scn.LSExpectDecision("battle destiny?");
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSExpectDecision("DESTINY_DRAWN");
        scn.DSPass();
        scn.LSExpectDecision("for battle destiny");
        return scn;
    }

    @Test
    public void ExceptionalSensorySkillsCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Exceptional Sensory Skills", row.name());
        assertEquals("Your Plo Koon at the Jedi Council Chamber cancels a battle or weapon destiny and causes a re-draw.", row.description());
        assertEquals(3, row.points());
        assertEquals("Characters", row.group());
        assertEquals("Light Side", row.side());
    }

    @Test
    public void PloKoonRedrawingABattleDestinyEarnsItForLightOnly() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        scn.LSUseCardAction(scn.GetLSCard("plo"), "Cancel destiny and cause re-draw");
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        // The re-drawn destiny is 5.
        assertEquals(5, scn.GetLSTotalDestiny());

        awards.AssertEarned(scn.LS, ID);
        assertEquals("Plo Koon", awards.Detail(scn.LS, ID));
        awards.AssertNotEarned(scn.DS, ID);
    }

    @Test
    public void KeepingTheBattleDestinyEarnsNothing() {
        var scn = table();
        var awards = AchievementRecorder.attach(scn);

        scn.LSPass();
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        assertEquals(1, scn.GetLSTotalDestiny());

        awards.AssertNobodyEarned(ID);
    }
}
