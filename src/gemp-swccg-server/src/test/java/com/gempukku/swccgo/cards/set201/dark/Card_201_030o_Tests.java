package com.gempukku.swccgo.cards.set201.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_201_030o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("leader", "1_27");
                    put("bay", "1_131");
                }},
                new HashMap<>() {{
                    put("enforcement", "201_30o");
                    put("vader", "1_168");
                    put("ponda", "1_190");
                    put("commander", "2_91");
                    put("officer", "1_194");
                    put("camp", "1_293");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void ImperialEnforcementStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("enforcement").getBlueprint();

        assertEquals("Imperial Enforcement", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_1);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ImperialEnforcementIsLostIfNonImperialCharacterOnTable() {
        var scn = GetScenario();
        var enforcement = scn.GetDSCard("enforcement");
        var vader = scn.GetDSCard("vader");
        var ponda = scn.GetDSCard("ponda");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(enforcement);
        scn.MoveCardsToLocation(site, vader);
        scn.SkipToPhase(Phase.CONTROL);
        assertInZone(Zone.SIDE_OF_TABLE, enforcement);
        scn.MoveCardsToLocation(site, ponda);
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.TOP_OF_LOST_PILE, enforcement);
    }

    /** Vader draws the destiny card of an Imperial while Light Side occupies the given number of other sites. */
    private VirtualTableScenario VaderBattles(int otherSites) {
        var scn = GetScenario();
        var enforcement = scn.GetDSCard("enforcement");
        var vader = scn.GetDSCard("vader");
        var trooper = scn.GetLSCard("trooper");
        var trooper2 = scn.GetLSCard("trooper2");
        var leader = scn.GetLSCard("leader");
        var bay = scn.GetLSCard("bay");
        var site = scn.GetDSStartingLocation();
        var walkway = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(enforcement);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(site, vader, trooper);
        if (otherSites > 0) scn.MoveCardsToLocation(walkway, trooper2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn;
    }

    private void DrawCommander(VirtualTableScenario scn) {
        scn.PrepareDSDestiny(4);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("commander"));
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSPass();
    }

    @Test
    public void ImperialEnforcementTakesDrawnImperialIntoHandToRedrawDestiny() {
        var scn = VaderBattles(0);
        var enforcement = scn.GetDSCard("enforcement");
        var commander = scn.GetDSCard("commander");
        DrawCommander(scn);
        scn.DSUseCardAction(enforcement, "Take destiny card into hand");
        scn.PassAllResponses();
        assertInHand(commander);
        // Vader adds 1 to the new draw
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    @Test
    public void ImperialEnforcementMayNotRedrawWhileOccupyingFewerLocations() {
        var scn = VaderBattles(1);
        var commander = scn.GetDSCard("commander");
        DrawCommander(scn);
        scn.PassAllResponses();
        assertEquals(3, scn.GetDSTotalDestiny());
    }

    @Test
    public void ImperialEnforcementRetrievesImperialAfterWinningBattle() {
        var scn = VaderBattles(0);
        var commander = scn.GetDSCard("commander");
        var ponda = scn.GetDSCard("ponda");
        scn.MoveCardsToTopOfDSLostPile(commander, ponda);
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(commander);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, commander);
        assertInZone(Zone.LOST_PILE, ponda);
    }
}
