package com.gempukku.swccgo.achievements;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertTrue;

/** The batch module and catalog-file mechanism used to build achievements in parallel batches. */
public class AchievementModulesTests {
    @Test
    public void everyModuleIsABatchModuleAndCatalogIdsAreUnique() {
        for (String name : AchievementModules.moduleNames())
            assertTrue(name, name.matches("com\\.gempukku\\.swccgo\\.achievements\\.modules\\.Batch\\d\\dModule"));
        Set<String> ids = new HashSet<>();
        for (AchievementCatalog.Entry entry : AchievementCatalog.allEntries())
            assertTrue("duplicate id " + entry.id(), ids.add(entry.id()));
    }
}
