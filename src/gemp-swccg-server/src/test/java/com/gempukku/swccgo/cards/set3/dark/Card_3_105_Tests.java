package com.gempukku.swccgo.cards.set3.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_3_105_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hut", "1_134");
                    put("jungle", "1_137");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("image", "3_105");
                    put("vader", "1_168");
                    put("ancient", "8_158");
                    put("dark", "8_161");
                    put("clearing", "8_164");
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ImageOfTheDarkLordStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("image").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    /** Obi-Wan's Hut gives Light Side 2 more, the Jungle 1 more. */
    private void GiveLightSideThreeMoreForceGeneration(VirtualTableScenario scn, boolean three) {
        var hut = scn.GetLSCard("hut");
        var jungle = scn.GetLSCard("jungle");
        scn.MoveLocationToTable(hut);
        if (three) {
            scn.MoveLocationToTable(jungle);
        }
    }

    @Test
    public void ImageOfTheDarkLordDeploysAtAnySiteForFourForceWhenOpponentGeneratesThreeMore() {
        var scn = GetScenario();
        var hut = scn.GetLSCard("hut");
        var image = scn.GetDSCard("image");

        scn.StartGame();
        GiveLightSideThreeMoreForceGeneration(scn, true);
        scn.MoveCardsToDSHand(image);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(image);
        assertTrue(scn.DSHasCardChoicesAvailable(hut, scn.GetDSStartingLocation(), scn.GetLSStartingLocation()));
        scn.DSChooseCard(hut);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(hut, image));
        assertEquals(force - 4, scn.GetDSForcePileCount());
    }

    @Test
    public void ImageOfTheDarkLordCannotDeployWhenOpponentGeneratesOnlyTwoMore() {
        var scn = GetScenario();
        var image = scn.GetDSCard("image");

        scn.StartGame();
        GiveLightSideThreeMoreForceGeneration(scn, false);
        scn.MoveCardsToDSHand(image);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(image));
    }

    private float Generated(VirtualTableScenario scn, String player, PhysicalCardImpl location) {
        return scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), location, player);
    }

    @Test
    public void ImageOfTheDarkLordPlayersGenerateForceAtThatSiteAndAdjacentSitesOnlyWithPresence() {
        var scn = GetScenario();
        //test1: 1 Force each at three neighbouring forest sites
        //test2: at the Effect's site and the next site nobody generates without presence, two sites away nothing changes
        //test3: a player with presence generates, the other still does not
        var luke = scn.GetLSCard("luke");
        var image = scn.GetDSCard("image");
        var ancient = scn.GetDSCard("ancient");
        var dark = scn.GetDSCard("dark");
        var trooper = scn.GetDSCard("trooper");
        var clearing = scn.GetDSCard("clearing");

        scn.StartGame();
        scn.MoveLocationToTable(ancient);
        scn.MoveLocationToTable(dark);
        scn.MoveLocationToTable(clearing);
        assertTrue(scn.IsAdjacentTo(ancient, dark));
        assertFalse(scn.IsAdjacentTo(ancient, clearing));
        for (var site : new PhysicalCardImpl[]{ancient, dark, clearing}) {
            assertTrue(Generated(scn, scn.LS, site) > 0); //test1
            assertTrue(Generated(scn, scn.DS, site) > 0);
        }
        scn.AttachCardsTo(ancient, image);
        for (var site : new PhysicalCardImpl[]{ancient, dark}) {
            assertEquals(0, Generated(scn, scn.LS, site), scn.epsilon); //test2
            assertEquals(0, Generated(scn, scn.DS, site), scn.epsilon);
        }
        assertTrue(Generated(scn, scn.LS, clearing) > 0);
        assertTrue(Generated(scn, scn.DS, clearing) > 0);
        scn.MoveCardsToLocation(ancient, luke);
        scn.MoveCardsToLocation(dark, trooper);
        assertTrue(Generated(scn, scn.LS, ancient) > 0); //test3
        assertEquals(0, Generated(scn, scn.DS, ancient), scn.epsilon);
        assertTrue(Generated(scn, scn.DS, dark) > 0);
        assertEquals(0, Generated(scn, scn.LS, dark), scn.epsilon);
    }

    @Test
    public void ImageOfTheDarkLordPlayersGenerateForceAtSameSiteAsVaderOnlyWithPresence() {
        var scn = GetScenario();
        //test1: Light Side generates at the Marketplace before Vader comes
        //test2: not without presence once he is there; Dark Side has presence
        //test3: again with Luke there
        var luke = scn.GetLSCard("luke");
        var image = scn.GetDSCard("image");
        var vader = scn.GetDSCard("vader");
        var ancient = scn.GetDSCard("ancient");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(ancient);
        scn.AttachCardsTo(ancient, image);
        assertEquals(1, Generated(scn, scn.LS, site), scn.epsilon); //test1
        scn.MoveCardsToLocation(site, vader);
        assertEquals(0, Generated(scn, scn.LS, site), scn.epsilon); //test2
        assertEquals(1, Generated(scn, scn.DS, site), scn.epsilon);
        scn.MoveCardsToLocation(site, luke);
        assertEquals(1, Generated(scn, scn.LS, site), scn.epsilon); //test3
    }
}
