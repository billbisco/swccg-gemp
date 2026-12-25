package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Early Warning Network */
public class Card_8_122_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "8_122"); // Early Warning Network
                    put("endor", "8_157"); // Endor
                    put("bunker", "8_160"); // Endor: Bunker
                    put("trooper", "1_194"); // Stormtrooper
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("tie", "1_304"); // TIE Fighter
                    put("black3", "1_300"); // Black 3
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EarlyWarningNetworkStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Early Warning Network", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.DIAMOND_1, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void EarlyWarningNetworkDeploysOnInteriorSiteWithScompLink() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("bunker"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("bunker"), scn.GetDSCard("card")));
        assertTrue(scn.GetDSCard("card").getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    /** Light Side initiates a battle at Endor, with the Effect at Bunker; Dark Side has the next response. */
    private VirtualTableScenario GetBattle(boolean occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("endor"));
        scn.MoveLocationToTable(scn.GetDSCard("bunker"));
        scn.AttachCardsTo(scn.GetDSCard("bunker"), scn.GetDSCard("card"));
        if (occupied) scn.MoveCardsToLocation(scn.GetDSCard("bunker"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSCard("endor"), scn.GetDSCard("destroyer"), scn.GetLSCard("xwing"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("tie"), scn.GetDSCard("black3"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSCard("endor"));
        scn.LSPass();
        return scn;
    }

    @Test
    public void EarlyWarningNetworkDeploysNonUniqueImperialStarfighterFreeAsReactWhileOccupyingSite() {
        var scn = GetBattle(true);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Deploy card as a 'react' from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("tie"));
        scn.DSChooseCard(scn.GetDSCard("endor"));
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("tie")));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void EarlyWarningNetworkMayNotReactWhenNotOccupyingSite() {
        var scn = GetBattle(false);
        assertFalse(scn.ActionAvailable(scn.DS, scn.GetDSCard("card"), "Deploy card as a 'react'"));
    }
}
