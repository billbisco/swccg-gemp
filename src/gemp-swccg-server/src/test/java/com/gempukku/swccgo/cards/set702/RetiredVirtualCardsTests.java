package com.gempukku.swccgo.cards.set702;

import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.Test;

import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Current-set Virtual cards the Players Committee blanked between 2017 and 2026 and took out of GEMP. Decks of the time
 * use them, so GEMP has them again, for Anything Goes and dated formats: 702_&lt;set&gt;&lt;number&gt;, from their former id.
 */
public class RetiredVirtualCardsTests {
    private VirtualTableScenario Scenario(HashMap<String, String> light, HashMap<String, String> dark) {
        light.putIfAbsent("lightFiller", "1_28");  // Rebel Trooper
        dark.putIfAbsent("darkFiller", "1_194");  // Stormtrooper
        return new VirtualTableScenario(light, dark, 20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, "anything_goes");
    }

    private static HashMap<String, String> Cards(String... keysAndIds) {
        var cards = new HashMap<String, String>();
        for (int i = 0; i < keysAndIds.length; i += 2)
            cards.put(keysAndIds[i], keysAndIds[i + 1]);
        return cards;
    }

    @Test
    public void EachCardHasItsPrintedTitleSideDestinyUniquenessAndSetIcon() {
        var library = new SwccgCardBlueprintLibrary();
        Object[][] cards = {
                {"702_200030", "Weapons Display", Side.LIGHT, 0, Uniqueness.UNIQUE, Icon.VIRTUAL_DEFENSIVE_SHIELD},
                {"702_200037", "Civil Disorder", Side.LIGHT, 3, Uniqueness.UNIQUE, Icon.VIRTUAL_SET_0},
                {"702_200068", "Anakin's Lightsaber", Side.LIGHT, 1, Uniqueness.UNIQUE, Icon.VIRTUAL_SET_0},
                {"702_200096", "Firepower", Side.DARK, 0, Uniqueness.UNIQUE, Icon.VIRTUAL_DEFENSIVE_SHIELD},
                {"702_200102", "Ability, Ability, Ability", Side.DARK, 3, Uniqueness.UNIQUE, Icon.VIRTUAL_SET_0},
                {"702_203016", "Thrown Back", Side.LIGHT, 3, Uniqueness.UNIQUE, Icon.VIRTUAL_SET_3},
                {"702_203030", "Drop!", Side.DARK, 3, Uniqueness.UNIQUE, Icon.VIRTUAL_SET_3},
                {"702_208012", "Young Skywalker", Side.LIGHT, 1, Uniqueness.UNIQUE, Icon.VIRTUAL_SET_8},
                {"702_210037", "Macroscan", Side.DARK, 3, Uniqueness.UNRESTRICTED, Icon.VIRTUAL_SET_10},
                {"702_213048", "Twilight Is Upon Me", Side.LIGHT, 5, Uniqueness.UNIQUE, Icon.VIRTUAL_SET_13},
                {"702_213052", "Help Me Obi-Wan Kenobi & Quite A Mercenary", Side.LIGHT, 4, Uniqueness.UNRESTRICTED, Icon.VIRTUAL_SET_13},
                {"702_218014", "A Good Blaster At Your Side & Restricted Deployment", Side.LIGHT, 3, Uniqueness.UNIQUE, Icon.VIRTUAL_SET_18},
                {"702_225004", "No Bargain", Side.DARK, 4, Uniqueness.UNIQUE, Icon.VIRTUAL_SET_25}};
        for (Object[] c : cards) {
            var card = library.getSwccgoCardBlueprint((String) c[0]);
            assertNotNull((String) c[0], card);
            assertEquals(c[1], card.getTitle());
            assertEquals(c[2], card.getSide());
            assertEquals((String) c[0], (int) c[3], card.getDestiny(), 0.001);
            assertEquals((String) c[0], c[4], card.getUniqueness());
            assertEquals(ExpansionSet.VIRTUAL_MODERN_BLANKED, card.getExpansionSet());
            assertTrue((String) c[0], card.hasIcon((Icon) c[5]));
        }
    }

    @Test
    public void FirepowerHasTheTextOfMarch2017AndKeepsTheTextOf2014AsItsOlderVersion() {
        var library = new SwccgCardBlueprintLibrary();
        assertTrue(library.getSwccgoCardBlueprint("702_200096").getGameText().contains("(unless 'moving through' the location)"));
        assertFalse(library.getSwccgoCardBlueprint("702_200096o").getGameText().contains("moving through"));
    }

    @Test
    public void DropGrabsAnInterruptAndTheOpponentMayBuyItBack() {
        var scn = Scenario(Cards("alter", "1_97"), Cards("drop", "702_203030", "hand", "1_194")); // Nabrun Leids, Stormtrooper
        var drop = scn.GetDSCard("drop");
        var interrupt = scn.GetLSCard("alter");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(drop);
        scn.StackCardsOn(drop, interrupt);
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(drop, "Place stacked Interrupt in Used Pile"));
        scn.LSUseCardAction(drop, "Place stacked Interrupt in Used Pile");
        if (scn.LSHasCardChoiceAvailable(interrupt))
            scn.LSChooseCard(interrupt);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, interrupt);
    }

    @Test
    public void DropPlacesACardFromHandUnderTheUsedPileOncePerTurn() {
        var scn = Scenario(Cards(), Cards("drop", "702_203030", "hand", "1_194", "droid", "2_107")); // Stormtrooper
        var drop = scn.GetDSCard("drop");
        var hand = scn.GetDSCard("hand");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(drop);
        scn.MoveCardsToDSHand(hand);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(drop, "Place card from hand on bottom of Used Pile"));
        scn.DSUseCardAction(drop, "Place card from hand on bottom of Used Pile");
        if (scn.DSHasCardChoiceAvailable(hand))
            scn.DSChooseCard(hand);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, hand);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(drop, "Place card from hand on bottom of Used Pile"));
    }

    @Test
    public void DropPlacesNoCardFromHandWhileYourProtocolDroidIsOnTable() {
        var scn = Scenario(Cards(), Cards("drop", "702_203030", "hand", "1_194", "droid", "2_107"));
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("drop"));
        scn.MoveCardsToDSHand(scn.GetDSCard("hand"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"));
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("drop"), "Place card from hand on bottom of Used Pile"));
    }

    @Test
    public void CivilDisorderMakesSenatorsDeployPlusTwo() {
        var scn = Scenario(Cards("civil", "702_200037", "senator", "12_29"), Cards());
        scn.StartGame();
        int printed = scn.GetDeployCost(scn.GetLSCard("senator"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("civil"));
        scn.MoveCardsToLSHand(scn.GetLSCard("senator"));
        assertEquals(printed + 2, scn.GetDeployCost(scn.GetLSCard("senator")));
    }

    @Test
    public void YoungSkywalkerIsPowerPlusOneForEachDarkJediHereAndRetrievesOnlyWithoutADarkJediAtABattleground() {
        var scn = Scenario(Cards("luke", "702_208012", "lost", "1_28"), Cards("vader", "1_168")); // Rebel Trooper, Darth Vader
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSCard("lost"));
        assertEquals(6, scn.GetPower(luke));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(luke, "Retrieve 1 Force"));
        int lost = scn.GetLSLostPileCount();
        scn.LSUseCardAction(luke, "Retrieve 1 Force");
        scn.PassAllResponses();
        assertEquals(lost - 1, scn.GetLSLostPileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(luke, "Retrieve 1 Force"));

        var other = Scenario(Cards("luke", "702_208012", "lost", "1_28"), Cards("vader", "1_168"));
        other.StartGame();
        other.MoveCardsToLocation(other.GetLSStartingLocation(), other.GetLSCard("luke"), other.GetDSCard("vader"));
        other.MoveCardsToTopOfLSLostPile(other.GetLSCard("lost"));
        assertEquals(7, other.GetPower(other.GetLSCard("luke")));
        other.SkipToLSTurn(Phase.CONTROL);
        assertFalse(other.LSCardActionAvailable(other.GetLSCard("luke"), "Retrieve 1 Force"));
    }

    @Test
    public void MacroscanRecirculatesOncePerGame() {
        var scn = Scenario(Cards(), Cards("macro", "702_210037", "used", "1_194"));
        var macro = scn.GetDSCard("macro");
        scn.StartGame();
        scn.MoveCardsToDSHand(macro);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSDeployAvailable(macro));
        scn.DSDeployCardAndPassResponses(macro, scn.GetDSStartingLocation());
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), macro));
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(macro, "Once per game, re-circulate"));
        scn.DSUseCardAction(macro, "Once per game, re-circulate");
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSUsedPileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(macro, "Once per game, re-circulate"));
    }

    @Test
    public void NoBargainDeploysOnlyOnTheAudienceChamber() {
        var scn = Scenario(Cards(), Cards("bargain", "702_225004", "chamber", "6_162")); // Jabba's Palace: Audience Chamber
        var bargain = scn.GetDSCard("bargain");
        scn.StartGame();
        scn.MoveCardsToDSHand(bargain);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(bargain));

        var with = Scenario(Cards(), Cards("bargain", "702_225004", "chamber", "6_162"));
        with.StartGame();
        with.MoveLocationToTable(with.GetDSCard("chamber"));
        with.MoveCardsToDSHand(with.GetDSCard("bargain"));
        with.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(with.DSDeployAvailable(with.GetDSCard("bargain")));
    }

    @Test
    public void HelpMeObiWanKenobiAndQuiteAMercenaryCancelsASmugglersGameText() {
        var scn = Scenario(Cards("combo", "702_213052", "han", "1_11"), Cards());
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("han"));
        scn.MoveCardsToLSHand(scn.GetLSCard("combo"));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("combo"), "Cancel smuggler's game text"));
        scn.LSPlayCard(scn.GetLSCard("combo"), "Cancel smuggler's game text");
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("han")))
            scn.LSChooseCard(scn.GetLSCard("han"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("han").isGameTextCanceled());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("combo"));
    }

    @Test
    public void AGoodBlasterAtYourSideCostsOneForceWhenYouControlABattlegroundSiteWithABlaster() {
        var scn = Scenario(Cards("combo", "702_218014", "trooper", "1_28", "blaster", "1_152"), Cards()); // Rebel Trooper, Blaster
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("combo"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("blaster"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("combo"), "Make opponent lose 1 Force"));
        scn.LSUseCardAction(scn.GetLSCard("combo"), "Make opponent lose 1 Force");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost + 1, scn.GetDSLostPileCount());
    }

    @Test
    public void ThrownBackPlacesACardFromHandUnderTheUsedPile() {
        var scn = Scenario(Cards("thrown", "702_203016", "hand", "1_28"), Cards());
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("thrown"));
        scn.MoveCardsToLSHand(scn.GetLSCard("hand"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("thrown"), "Place card from hand on bottom of Used Pile");
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("hand")))
            scn.LSChooseCard(scn.GetLSCard("hand"));
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, scn.GetLSCard("hand"));
    }

    @Test
    public void AbilityAbilityAbilityMakesSenatorsDeployPlusTwo() {
        var scn = Scenario(Cards("senator", "12_29"), Cards("ability", "702_200102"));
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("senator"));
        int printed = scn.GetDeployCost(scn.GetLSCard("senator"));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("ability"));
        assertEquals(printed + 2, scn.GetDeployCost(scn.GetLSCard("senator")));
    }

    @Test
    public void TwilightIsUponMeDeploysOnlyWithHeIsTheChosenOne() {
        var scn = Scenario(Cards("twilight", "702_213048"), Cards());
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("twilight"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(scn.GetLSCard("twilight")));
    }
}
