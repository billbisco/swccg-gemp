package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_9_048_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("conflict", "9_34");
                    put("filler", "1_28");
                    put("card", "9_48");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("emperor", "9_109");
                    put("tarkin", "1_179");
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
    public void AnakinSkywalkerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();
        assertEquals("Anakin Skywalker", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(CardSubtype.USED, card.getCardSubtype());
    }


    /** Luke is about to be forfeited in a battle that Dark Side initiated, and Light Side's destiny draw will be the given one. */

    private VirtualTableScenario lukeAboutToBeForfeited(int destiny, String... darkSide) {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        //the Emperor subtracts 3 from attempts to cross Vader over, and the stacked card adds 3
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("conflict"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("conflict"), scn.GetLSCard("filler"));
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        for (String name : darkSide) {
    scn.MoveCardsToLocation(site, scn.GetDSCard(name));
}
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.SkipToDamageSegment(false);
        scn.PrepareLSDestiny(destiny);
        //the deck is shuffled first, so only the prepared card may be in it
        while (scn.GetLSReserveDeckCount() > 1) {
    scn.MoveCardsToTopOfLSUsedPile((PhysicalCardImpl) scn.GetLSReserveDeck().get(1));
}
        assertTrue(scn.AwaitingLSBattleDamagePayment());
        scn.LSChooseCard(scn.GetLSCard("luke"));
        return scn;
    }

    @Test
    public void AnakinSkywalkerConvertsVaderSavesLukeAndDefeatsTheEmperorWhenTotalDestinyIsOver12() {
        var scn = GetScenario();
        scn = lukeAboutToBeForfeited(7, "vader", "emperor");
        int lost = scn.GetDSLostPileCount();
        assertTrue(offered(scn, scn.LS, scn.GetLSCard("card")));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        assertEquals(scn.LS, scn.GetDSCard("vader").getOwner());
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("emperor"));
        assertEquals(lost + 7, scn.GetDSLostPileCount());
    }

    @Test
    public void AnakinSkywalkerFailsWhenTotalDestinyIsExactly12() {
        var scn = GetScenario();
        scn = lukeAboutToBeForfeited(6, "vader", "emperor");
        assertTrue(offered(scn, scn.LS, scn.GetLSCard("card")));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(scn.DS, scn.GetDSCard("vader").getOwner());
        assertAtLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("emperor"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
    }

    @Test
    public void AnakinSkywalkerAdds6OnlyWhileTheEmperorIsPresent() {
        var scn = GetScenario();
        scn = lukeAboutToBeForfeited(7, "vader");
        assertTrue(offered(scn, scn.LS, scn.GetLSCard("card")));
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(scn.DS, scn.GetDSCard("vader").getOwner());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
    }

    @Test
    public void AnakinSkywalkerNeedsVaderPresent() {
        var scn = GetScenario();
        scn = lukeAboutToBeForfeited(7, "tarkin", "emperor");
        assertFalse(offered(scn, scn.LS, scn.GetLSCard("card")));
        assertInZone(Zone.HAND, scn.GetLSCard("card"));
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("luke"));
    }
    /** Passes responses until the player is offered an action of the card, and returns if that happened. */
    private boolean offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision() != null && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, null)) {
                return true;
            }
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
