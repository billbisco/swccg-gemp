package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Major Panno */
public class Card_9_027_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_27"); // Major Panno
                    put("scout", "3_16"); // Rebel Scout
                    put("scout2", "3_16"); // Rebel Scout
                    put("scout3", "3_16"); // Rebel Scout
                    put("trooper", "1_28"); // Rebel Trooper
                    put("camp", "1_130"); // Dune Sea
                    put("eisley", "1_133"); // Mos Eisley
                    put("anchorhead", "7_129"); // Anchorhead
                    put("cantina", "1_128"); // Cantina
                }},
                new HashMap<>(),
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MajorPannoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Major Panno", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
        assertEquals(Species.DRESSELIAN, card.getSpecies());
    }

    private VirtualTableScenario GetActivatePhase(String... occupiers) {
        var scn = GetScenario();
        scn.StartGame();
        var sites = new String[]{"camp", "eisley", "anchorhead", "cantina"};
        for (String site : sites)
            scn.MoveLocationToTable(scn.GetLSCard(site));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        for (int i = 0; i < occupiers.length; i++)
            if (occupiers[i] != null)
                scn.MoveCardsToLocation(scn.GetLSCard(sites[i]), scn.GetLSCard(occupiers[i]));
        scn.SkipToLSTurn();
        return scn;
    }

    @Test
    public void MajorPannoActivatesUpToTwoForceForRelatedExteriorBattlegroundSiteOccupiedWithScout() {
        var scn = GetActivatePhase("scout");
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        assertEquals(2, scn.LSGetChoiceMax());
        scn.LSDecided(2);
        scn.PassAllResponses();
        assertEquals(force + 2, scn.GetLSForcePileCount());
    }

    @Test
    public void MajorPannoIsLimitedToFourAdditionalForce() {
        var scn = GetActivatePhase("scout", "scout2", "scout3");
        scn.LSUseCardAction(scn.GetLSCard("card"));
        assertEquals(4, scn.LSGetChoiceMax());
    }

    @Test
    public void MajorPannoDoesNotCountSitesWithoutScoutOrInteriorSites() {
        var scn = GetActivatePhase("trooper", null, null, "scout");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
