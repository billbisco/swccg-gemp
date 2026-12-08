package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** swccg-guild/work#1578 */
public class RecordedFactAwardsTests {
    @Test
    public void aWinnerAtAbilityZeroEarnsNoAbilityAndTheLoserEarnsTheyHadNone() {
        List<EarnedAchievement> awards = RecordedFactAwards.abilityZero("Luke", "Vader");

        assertTrue(ids(awards, "Luke").contains(RecordedFactAwards.NO_ABILITY));
        assertTrue(ids(awards, "Vader").contains(RecordedFactAwards.THEY_HAD_NONE));
    }

    @Test
    public void attritionNamesTheOwnerAndTheOpponent() {
        List<EarnedAchievement> awards = RecordedFactAwards.attrition("Vader", "Luke");

        assertTrue(ids(awards, "Vader").contains(RecordedFactAwards.EJECT));
        assertTrue(ids(awards, "Luke").contains(RecordedFactAwards.EXPENDABLE));
    }

    @Test
    public void aSubstituteAndHiddenWeaponsAndAHitThatIsLost() {
        assertEquals(RecordedFactAwards.THERE_IS_NO_LUCK, RecordedFactAwards.substitution("Luke").get(0).achievementId());
        assertEquals(RecordedFactAwards.HIDDEN_WEAPONS, RecordedFactAwards.hiddenWeapons("Vader").get(0).achievementId());
        assertEquals(RecordedFactAwards.OPERATE, RecordedFactAwards.operate("Luke").get(0).achievementId());
    }

    @Test
    public void darthMaulsDemisePlacingMaulIsTheChosenOne() {
        assertEquals(1, RecordedFactAwards.chosenOne("Luke", RecordedFactAwards.DARTH_MAULS_DEMISE, "Darth Maul").size());
        assertTrue(RecordedFactAwards.chosenOne("Luke", "Attack Run", "Darth Maul").isEmpty());
        assertTrue(RecordedFactAwards.chosenOne("Luke", RecordedFactAwards.DARTH_MAULS_DEMISE, "Battle Droid").isEmpty());
    }

    private static List<String> ids(List<EarnedAchievement> awards, String player) {
        return awards.stream().filter(award -> player.equals(award.playerId())).map(EarnedAchievement::achievementId).toList();
    }
}
