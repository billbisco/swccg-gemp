package com.gempukku.swccgo.cards.set1104.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1104_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("image", "1104_38");
                    put("vader", "1_168");
                    put("ancient", "8_158");
                    put("dark", "8_161");
                    put("stormtrooper", "1_194");
                    put("dantooine", "1_282");
                }},
                40, 40,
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
    public void ImageOfTheDarkLordStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("image").getBlueprint();

        assertEquals("Image Of The Dark Lord", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
            add(Keyword.DEPLOYS_ON_SITE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private int opponentsDrain(VirtualTableScenario scn, PhysicalCardImpl site) {
        return Math.round(scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), site, scn.LS));
    }


    @Test
    public void ImageOfTheDarkLordDeploysOnlyOnAPlanetSite() {
        var scn = GetScenario();
        var image = scn.GetDSCard("image");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToDSHand(image);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(image);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation())); //Cloud City is not on a planet
        assertFalse(scn.DSHasCardChoiceAvailable(dantooine));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSStartingLocation(), image));
    }

    @Test
    public void ImageOfTheDarkLordReducesOnlyOpponentsForceDrainsHere() {
        var scn = GetScenario();
        var image = scn.GetDSCard("image");

        scn.StartGame();
        var here = scn.GetDSStartingLocation();
        var elsewhere = scn.GetLSStartingLocation();
        int hereBefore = opponentsDrain(scn, here);
        int elsewhereBefore = opponentsDrain(scn, elsewhere);
        float yours = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), here, scn.DS);

        scn.AttachCardsTo(here, image);
        assertEquals(hereBefore - 1, opponentsDrain(scn, here));
        assertEquals(elsewhereBefore, opponentsDrain(scn, elsewhere));
        assertEquals(yours, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), here, scn.DS), scn.epsilon);
    }

    @Test
    public void ImageOfTheDarkLordReducesForceDrainsByTwoWhileVaderControlsAnAdjacentSite() {
        var scn = GetScenario();
        var image = scn.GetDSCard("image");
        var vader = scn.GetDSCard("vader");
        var adjacent = scn.GetDSCard("ancient");
        var here = scn.GetDSCard("dark");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveLocationToTable(here);
        scn.MoveLocationToTable(adjacent);
        assertTrue(scn.IsAdjacentTo(here, adjacent));
        int before = opponentsDrain(scn, here);
        scn.AttachCardsTo(here, image);

        //test1: another character controlling the adjacent site
        scn.MoveCardsToLocation(adjacent, stormtrooper);
        assertEquals(before - 1, opponentsDrain(scn, here)); //test1

        //test2: Vader controls it
        scn.MoveCardsToLocation(adjacent, vader);
        assertEquals(before - 2, opponentsDrain(scn, here)); //test2

        //test3: Vader only occupies it
        scn.MoveCardsToLocation(adjacent, han);
        assertEquals(before - 1, opponentsDrain(scn, here)); //test3
    }

    @Test
    public void ImageOfTheDarkLordReducesForceDrainsByOneWhileVaderControlsTheSameSiteOrADistantOne() {
        var scn = GetScenario();
        var image = scn.GetDSCard("image");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var here = scn.GetDSStartingLocation();
        int before = opponentsDrain(scn, here);
        scn.AttachCardsTo(here, image);
        scn.MoveCardsToLocation(here, vader);
        assertEquals(before - 1, opponentsDrain(scn, here));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        assertEquals(before - 1, opponentsDrain(scn, here));
    }
}
