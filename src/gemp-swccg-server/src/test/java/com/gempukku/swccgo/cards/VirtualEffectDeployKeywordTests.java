package com.gempukku.swccgo.cards;

import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

/** Virtual Effects whose text begins "Deploy on" a location or character carry the keyword other cards look for. */
public class VirtualEffectDeployKeywordTests {
    private void Check(Keyword keyword, String... blueprintIds) {
        for (String blueprintId : blueprintIds) {
            assertTrue(VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(blueprintId).hasKeyword(keyword));
        }
    }

    @Test
    public void VirtualEffectsThatDeployOnLocationsHaveTheKeyword() {
        Check(Keyword.DEPLOYS_ON_LOCATION, "200_113", "207_26", "213_14", "213_46", "223_9");
    }

    @Test
    public void VirtualEffectsThatDeployOnSitesHaveTheKeyword() {
        Check(Keyword.DEPLOYS_ON_SITE, "200_107", "207_25", "208_14", "209_18", "213_16", "216_46", "217_41", "217_52");
    }

    @Test
    public void VirtualEffectsThatDeployOnCharactersHaveTheKeyword() {
        Check(Keyword.DEPLOYS_ON_CHARACTERS, "211_9", "225_6");
    }
}
