package com.gempukku.swccgo.sabacc.campaign;

import com.gempukku.swccgo.logic.sabacc.SabaccHandHook;
import com.gempukku.swccgo.logic.sabacc.SabaccVariant;
import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/** The Test-only lucky shoe (swccg-guild/work#1802) is never on for Play or for accounts that aren't listed. */
public class LuckyShoeTests {
    @Test
    public void offWithoutTestAccounts() {
        // Play: testAccounts.enabled is never set there
        assertFalse(LuckyShoe.isLucky("claudecampaign2", null, "claudecampaign2"));
        assertFalse(LuckyShoe.isLucky("claudecampaign2", "false", "claudecampaign2"));
    }

    @Test
    public void offForAccountsNotListed() {
        assertFalse(LuckyShoe.isLucky("bill", "true", "claudecampaign2"));
        assertFalse(LuckyShoe.isLucky("claudecampaign2", "true", null));
        assertFalse(LuckyShoe.isLucky("claudecampaign2", "true", " "));
        assertFalse(LuckyShoe.isLucky(null, "true", "claudecampaign2"));
    }

    @Test
    public void onForListedAccountsOnTest() {
        assertTrue(LuckyShoe.isLucky("claudecampaign2", "true", "claudecampaign1, claudecampaign2"));
        assertTrue(LuckyShoe.isLucky("ClaudeCampaign2", " true ", "claudecampaign2"));
    }

    @Test
    public void tablesKeepTheirOwnHookWhenNotLucky() {
        // No properties in the unit-test run: the hook passed in comes back unchanged
        SabaccHandHook hook = (game, dealer, punter) -> { };
        assertSame(hook, LuckyShoe.wrapFor("claudecampaign2", hook, SabaccVariant.CLOUD_CITY));
        assertSame(null, LuckyShoe.wrapFor("claudecampaign2", null, SabaccVariant.CLOUD_CITY));
    }
}
