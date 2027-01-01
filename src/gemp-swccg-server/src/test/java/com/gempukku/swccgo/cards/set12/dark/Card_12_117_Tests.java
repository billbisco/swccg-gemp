package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertTrue;

public class Card_12_117_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("pistol", "5_90");
                }},
                new HashMap<>() {{
                    put("rune", "12_117");
                    put("tk", "1_194");
                    put("cantina", "1_290");
                    put("eisley", "1_295");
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
    public void RuneHaakoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("rune").getBlueprint();

        assertEquals("Rune Haako", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(Species.NEIMOIDIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side initiates a battle against Luke, Rune Haako chooses 3 and Light Side draws the given battle destiny. */
    private VirtualTableScenario Battle(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("rune"), scn.GetDSCard("tk"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("rune"));
        scn.DSChooseOption("3");
        scn.PassAllResponses();
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("rune")));
        scn.PrepareLSDestiny(destiny);
        scn.SkipToEndOfPowerSegment(true);
        return scn;
    }

    @Test
    public void RuneHaakoReducesMatchingDestinyToZero() {
        var scn = Battle(3);
        assertEquals(0, scn.GetLSTotalDestiny());
    }

    @Test
    public void RuneHaakoDoesNotAffectDestinyThatDoesNotMatch() {
        var scn = Battle(4);
        assertEquals(4, scn.GetLSTotalDestiny());
    }

    @Test
    public void RuneHaakoOnlyAffectsNextCardOpponentDraws() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("rune"), scn.GetDSCard("tk"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("pistol"));
        scn.EnsureLSForcePile(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scn.GetDSCard("rune"));
        scn.DSChooseOption("3");
        scn.PassAllResponses();
        scn.PrepareLSDestiny(1);
        scn.LSUseCardAction(scn.GetLSCard("pistol"));
        scn.LSChooseCard(scn.GetDSCard("tk"));
        scn.PassAllResponses();
        scn.PrepareLSDestiny(3);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(3, scn.GetLSTotalDestiny());
    }

    /** Rune Haako is at the Cantina; a battle is initiated at the given site. */
    private int CardsRetrieved(String site, boolean ds) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        var here = scn.GetDSCard(site);
        scn.MoveCardsToLocation(scn.GetDSCard("cantina"), scn.GetDSCard("rune"));
        scn.MoveCardsToLocation(here, scn.GetDSCard("tk"), scn.GetLSCard("luke"));
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        if (ds)
            scn.DSStartBattleAndSkipToWeaponsSegment(here);
        else
            scn.LSStartBattleAndSkipToWeaponsSegment(here);
        return 2 - scn.GetDSLostPileCount();
    }

    @Test
    public void RuneHaakoRetrievesOneForceWhenYouInitiateBattleAtSameOrAdjacentSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveLocationToTable(scn.GetDSCard("cantina"));
        String far = scn.IsAdjacentTo(scn.GetDSCard("cantina"), scn.GetDSCard("eisley")) ? "starting-location" : "eisley";
        String near = far.equals("eisley") ? "starting-location" : "eisley";
        assertTrue(scn.IsAdjacentTo(scn.GetDSCard("cantina"), scn.GetDSCard(near)));
        assertFalse(scn.IsAdjacentTo(scn.GetDSCard("cantina"), scn.GetDSCard(far)));
        assertEquals(1, CardsRetrieved("cantina", true));
        assertEquals(1, CardsRetrieved(near, true));
        assertEquals(0, CardsRetrieved(far, true));
        assertEquals(0, CardsRetrieved("cantina", false));
    }
}
