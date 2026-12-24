package com.gempukku.swccgo.cards.set1230.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_079_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("artoo", "2_14");
                    put("chamber", "6_81");
                    put("bay", "1_136");
                    put("mess", "1_87");
                    put("threepio", "1230_79");
                }},
                new HashMap<>() {{
                    put("jabba", "6_109");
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
    public void SeeThreepioStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("threepio").getBlueprint();
        assertEquals("See-Threepio", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.C3PO);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.PREMIUM);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    /** See-Threepio at a docking bay with a Scomp link; true if How Did We Get Into This Mess? may be played with this Force. */
    private VirtualTableScenario messInHand(boolean jabbaOnTable, int force) {
        var scn = GetScenario();
        var bay = scn.GetLSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(bay, scn.GetLSCard("threepio"));
        if (jabbaOnTable) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("mess"), scn.GetLSCard("artoo"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(force);
        scn.DrainLSForcePileTo(force);
        scn.SkipToPhase(Phase.DEPLOY);
        return scn;
    }

    @Test
    public void SeeThreepioRequiresThreeMoreForceToPlayHowDidWeGetIntoThisMess() {
        var scn = messInHand(false, 3);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("mess")));

        scn = messInHand(false, 4);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("mess")));
        scn.LSPlayCard(scn.GetLSCard("mess"));
        scn.LSChooseCard(scn.GetLSCard("threepio"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSForcePileCount());
        // Artoo was the hand; C-3PO makes it one extra card
        assertEquals(2, scn.GetLSHandCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("artoo"));
    }

    @Test
    public void SeeThreepioDoesNotAddToTheCostOfHowDidWeGetIntoThisMessWithJabbaOnTable() {
        var scn = messInHand(true, 1);
        assertTrue(scn.LSCardPlayAvailable(scn.GetLSCard("mess")));
    }

    private VirtualTableScenario atSiteWithArtoo(String site, boolean withArtoo, boolean jabbaOnTable) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("chamber"));
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveCardsToLocation(scn.GetLSCard(site), scn.GetLSCard("threepio"));
        scn.MoveCardsToLocation(withArtoo ? scn.GetLSCard(site) : scn.GetLSStartingLocation(), scn.GetLSCard("artoo"));
        if (jabbaOnTable) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("jabba"));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("mess"), scn.GetLSCard("filler-01"), scn.GetLSCard("filler-02"));
        scn.SkipToLSTurn(Phase.CONTROL);
        return scn;
    }

    @Test
    public void SeeThreepioWithArtooAtJabbasPalaceReplacesHandOncePerTurn() {
        var scn = atSiteWithArtoo("chamber", true, false);
        var threepio = scn.GetLSCard("threepio");
        int hand = scn.GetLSHandCount();
        scn.LSUseCardAction(threepio, "Place hand in Used Pile to draw");
        scn.LSChooseCard(scn.GetLSCard("mess"));
        scn.PassAllResponsesUntil("Choose card to put on Used Pile");
        scn.LSChooseCard(scn.GetLSCard("filler-01"));
        scn.PassAllResponsesUntil("");
        assertEquals(hand, scn.GetLSHandCount());
        assertInZone(Zone.USED_PILE, scn.GetLSCard("mess"), scn.GetLSCard("filler-01"), scn.GetLSCard("filler-02"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(threepio, "Place hand in Used Pile to draw"));
    }

    @Test
    public void SeeThreepioCannotReplaceHandWithoutArtooElsewhereOrWithJabbaOnTable() {
        var scn = atSiteWithArtoo("chamber", false, false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("threepio"), "Place hand"));
        scn = atSiteWithArtoo("bay", true, false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("threepio"), "Place hand"));
        scn = atSiteWithArtoo("chamber", true, true);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("threepio"), "Place hand"));
    }
}
