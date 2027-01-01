package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_11_018_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shot", "11_18");
                    put("xwing", "1_146");
                    put("gold1", "103_1");
                    put("lost1", "1_28");
                    put("lost2", "1_28");
                    put("lost3", "1_28");
                    put("lost4", "1_28");
                }},
                new HashMap<>() {{
                    put("deathstar", "2_143");
                    put("bay", "7_276");
                    put("vader", "1_168");
                    put("alter", "1_234");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void GreatShotKidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("shot").getBlueprint();

        assertEquals("Great Shot, Kid!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    private void Setup(VirtualTableScenario scn, boolean blownAway) {
        var shot = scn.GetLSCard("shot");
        var lost1 = scn.GetLSCard("lost1");
        var lost2 = scn.GetLSCard("lost2");
        var lost3 = scn.GetLSCard("lost3");
        var lost4 = scn.GetLSCard("lost4");
        var deathstar = scn.GetDSCard("deathstar");
        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        if (blownAway) {
            scn.game().getModifiersQuerying().blownAway(deathstar);
            deathstar.setBlownAway(true);
        }
        scn.MoveCardsToLSSideOfTable(shot);
        scn.MoveCardsToTopOfLSLostPile(lost1, lost2, lost3, lost4);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
    }

    /** Light Side deploys the card from hand to its system and returns how much Force it retrieves. */
    private int Retrieved(VirtualTableScenario scn, boolean blownAway, String card) {
        var ship = scn.GetLSCard(card);
        Setup(scn, blownAway);
        scn.MoveCardsToLSHand(ship);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int lost = scn.GetLSLostPileCount();
        scn.LSDeployCard(ship);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), ship);
        return lost - scn.GetLSLostPileCount();
    }

    @Test
    public void GreatShotKidRetrievesThreeForceWhenYouDeployUniqueStarshipToSystemIfDeathStarBlownAway() {
        var scn = GetScenario();
        //test1: a unique starship
        //test2: not an unrestricted one
        //test3: not before Death Star is "blown away"
        assertEquals(3, Retrieved(scn, true, "gold1")); //test1
        assertEquals(0, Retrieved(GetScenario(), true, "xwing")); //test2
        assertEquals(0, Retrieved(GetScenario(), false, "gold1")); //test3
    }

    @Test
    public void GreatShotKidDeploysStarshipForFreeFromReserveDeckOnceDuringYourTurn() {
        var scn = GetScenario();
        var shot = scn.GetLSCard("shot");
        var xwing = scn.GetLSCard("xwing");
        Setup(scn, true);
        scn.MoveCardsToBottomOfLSReserveDeck(xwing);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(shot, "Reserve Deck");
        scn.LSChooseCard(xwing);
        scn.LSChooseCard(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), xwing);
        assertEquals(force, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(shot));
    }

    @Test
    public void GreatShotKidIsImmuneToAlter() {
        var scn = GetScenario();
        var shot = scn.GetLSCard("shot");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");
        var bay = scn.GetDSCard("bay");
        scn.StartGame();
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLSSideOfTable(shot);
        scn.MoveCardsToLocation(bay, vader);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
