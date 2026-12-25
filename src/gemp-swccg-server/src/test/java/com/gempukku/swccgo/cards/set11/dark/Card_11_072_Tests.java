package com.gempukku.swccgo.cards.set11.dark;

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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_11_072_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("sorry", "11_72");
                    put("chamber", "5_166");
                    put("corridor", "5_171");
                    put("plaza", "5_173");
                    put("dining", "5_168");
                    put("platform", "5_169");
                    put("crew", "1_266");
                    put("barrier", "1_249");
                }},
                20, 20,
                StartingSetup.LSStartingLocation("1_129"),
                DealObjective(),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ImSorryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sorry").getBlueprint();

        assertEquals("I'm Sorry", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static StartingSetup DealObjective() {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", "109_12"); // This Deal Is Getting Worse All The Time
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                scn.DSChooseCard(scn.GetDSCard("chamber"));
                scn.PassAllResponses();
            }
        };
    }

    @Test
    public void ImSorryDeploysOnTable() {
        var scn = GetScenario();
        var sorry = scn.GetDSCard("sorry");
        scn.StartGame();
        scn.MoveCardsToDSHand(sorry);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(sorry);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, sorry);
    }

    @Test
    public void ImSorryTakesUpToTwoInteriorCloudCityBattlegroundsOncePerGameWithObjective() {
        var scn = GetScenario();
        var sorry = scn.GetDSCard("sorry");
        var corridor = scn.GetDSCard("corridor");
        var plaza = scn.GetDSCard("plaza");
        var dining = scn.GetDSCard("dining");
        var platform = scn.GetDSCard("platform");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(sorry);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(corridor, plaza, dining, platform);

        scn.DSUseCardAction(sorry, "Take cards into hand");
        scn.PassAllResponses();
        // Dining Room is no battleground, East Platform is not interior
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(corridor);
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(plaza);
        scn.PassAllResponses();
        assertInHand(corridor, plaza);

        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(sorry));
    }

    @Test
    public void ImSorryMayNotTakeBattlegroundsWithoutObjective() {
        var scn = GetScenario();
        var sorry = scn.GetDSCard("sorry");
        var corridor = scn.GetDSCard("corridor");
        var objective = scn.GetDSCard("objective");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(sorry);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(corridor);
        scn.MoveOutOfPlay(objective);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(sorry));
    }

    @Test
    public void ImSorryStopsOwnerFromPlayingScanningCrew() {
        var scn = GetScenario();
        var sorry = scn.GetDSCard("sorry");
        var crew = scn.GetDSCard("crew");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveCardsToLSHand(trooper);
        scn.MoveCardsToDSHand(crew);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(crew));

        scn.MoveCardsToDSSideOfTable(sorry);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(crew));
    }

    /** Whether the Dark Side may play Imperial Barrier when Rebel Trooper has just deployed. */
    private boolean BarrierIsAvailable(boolean withSorry) {
        var scn = GetScenario();
        var sorry = scn.GetDSCard("sorry");
        var barrier = scn.GetDSCard("barrier");
        var trooper = scn.GetLSCard("trooper");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        if (withSorry) scn.MoveCardsToDSSideOfTable(sorry);
        scn.MoveCardsToDSHand(barrier);
        scn.MoveCardsToLSHand(trooper);
        scn.EnsureDSForcePile(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(trooper);
        scn.LSChooseCard(site);
        for (int i = 0; i < 10 && trooper.getZone() != Zone.AT_LOCATION; ++i) scn.PassResponses("optional");
        return scn.DSCardPlayAvailable(barrier);
    }

    @Test
    public void ImSorryStopsOwnerFromPlayingImperialBarrier() {
        assertTrue(BarrierIsAvailable(false));
        assertFalse(BarrierIsAvailable(true));
    }
}
