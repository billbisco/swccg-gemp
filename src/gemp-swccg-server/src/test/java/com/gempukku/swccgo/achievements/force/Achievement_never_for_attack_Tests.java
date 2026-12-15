package com.gempukku.swccgo.achievements.force;

import com.gempukku.swccgo.achievements.AchievementCatalog;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.AchievementRecorder;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Never For Attack (never-for-attack), Force group, 5 points.
 * Catalog wording: "Your Knowledge And Defense resolves."
 */
public class Achievement_never_for_attack_Tests {
    private static final String ID = "never-for-attack";

    private VirtualTableScenario open() {
        return Inserts.open(
                new HashMap<>(),
                new HashMap<>() {{
                    put("knowledge", "4_125");
                }}
        );
    }

    @Test
    public void NeverForAttackCatalogRowIsCorrect() {
        var row = AchievementCatalog.entries().stream().filter(e -> e.id().equals(ID)).findFirst().orElseThrow();

        assertEquals("Never For Attack", row.name());
        assertEquals("Your Knowledge And Defense resolves.", row.description());
        assertEquals(5, row.points());
        assertEquals("Force", row.group());
    }

    @Test
    public void KnowledgeAndDefenseResolvingEarnsItForDarkSide() {
        var scn = open();
        var knowledge = scn.GetDSCard("knowledge");

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        Inserts.darkResolves(scn, knowledge);

        awards.AssertEarned(scn.DS, ID);
        awards.AssertNotEarned(scn.LS, ID);
        assertEquals(1, awards.Count(scn.DS, ID));
    }

    @Test
    public void LeavingKnowledgeAndDefenseInHandEarnsNothing() {
        var scn = open();

        scn.StartGame();
        var awards = AchievementRecorder.attach(scn);
        scn.MoveCardsToHand(scn.GetDSCard("knowledge"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.PassAllResponses();

        awards.AssertNobodyEarned(ID);
    }
}
