package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_089_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("padme", "11_8");
                    put("queen", "14_25");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("gangsters", "13_89");
                    put("jabba", "13_71");
                    put("oldjabba", "6_109");
                    put("vader", "1_168");
                    put("camp", "1_292");
                    put("bib", "6_98");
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
    public void TheHuttsAreGangstersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gangsters").getBlueprint();

        assertEquals("The Hutts Are Gangsters", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void TheHuttsAreGangstersCancelsAmidalasGameTextWhileSheIsWithJabba() {
        var scn = GetScenario();
        var padme = scn.GetLSCard("padme");
        var luke = scn.GetLSCard("luke");
        var gangsters = scn.GetDSCard("gangsters");
        var oldjabba = scn.GetDSCard("oldjabba");
        //test1: with Jabba
        //test2: nobody else's
        //test3: not with Jabba
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(gangsters);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), padme, luke, oldjabba);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), padme)); //test1
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), luke)); //test2
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), oldjabba);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.game().getModifiersQuerying().isGameTextCanceled(scn.gameState(), padme)); //test3
    }

    /** The given Jabba is at the site, Dark Side has Bib Fortuna in hand. */
    private void Setup(VirtualTableScenario scn, PhysicalCardImpl jabbaCard, PhysicalCardImpl site) {
        var gangsters = scn.GetDSCard("gangsters");
        var camp = scn.GetDSCard("camp");
        var bib = scn.GetDSCard("bib");
        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToDSSideOfTable(gangsters);
        scn.MoveCardsToLocation(site, jabbaCard);
        scn.MoveCardsToDSHand(bib);
    }

    @Test
    public void TheHuttsAreGangstersMayPlaceCardFromHandInUsedPileToDrawCardFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        var gangsters = scn.GetDSCard("gangsters");
        var vader = scn.GetDSCard("vader");
        var bib = scn.GetDSCard("bib");
        //test1: Bib is placed in the Used Pile, the top card of the Reserve Deck is drawn
        //test2: once per turn
        //test3: during either player's turn
        Setup(scn, scn.GetDSCard("jabba"), scn.GetDSStartingLocation());
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(vader);
        scn.DSUseCardAction(gangsters);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, bib); //test1
        assertInHand(vader);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(gangsters)); //test2
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertTrue(scn.DSCardActionAvailable(gangsters)); //test3
    }

    @Test
    public void TheHuttsAreGangstersNeedsEpisodeIJabbaAtEpisodeITatooineSite() {
        var scn = GetScenario();
        //test1: Jabba without the Episode I icon
        //test2: a Tatooine site without the Episode I icon
        //test3: a site on another planet
        for (String[] setup : new String[][]{{"oldjabba", "episodeI"}, {"jabba", "camp"}, {"jabba", "bespin"}}) {
            var s = GetScenario();
            Setup(s, s.GetDSCard(setup[0]), setup[1].equals("episodeI") ? s.GetDSStartingLocation() : setup[1].equals("camp") ? s.GetDSCard("camp") : s.GetLSStartingLocation());
            s.SkipToPhase(Phase.CONTROL);
            assertTrue(s.AwaitingDSControlPhaseActions());
            assertFalse(s.DSCardActionAvailable(s.GetDSCard("gangsters"))); //test1, test2, test3
        }
    }
}
