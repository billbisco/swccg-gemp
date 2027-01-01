package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_098_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("escape", "1_98");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("droid", "3_1");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("camp", "1_292");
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
    public void NarrowEscapeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("escape").getBlueprint();

        assertEquals("Narrow Escape", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private VirtualTableScenario InitiateBattle(boolean darkInitiates, boolean adjacentSite, String... rebels) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (adjacentSite)
            scn.MoveLocationToTable(scn.GetDSCard("camp"));
        for (String rebel : rebels)
            scn.MoveCardsToLocation(site, scn.GetLSCard(rebel));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("escape"));
        scn.EnsureLSForcePile(4);
        if (darkInitiates) {
            scn.SkipToPhase(Phase.BATTLE);
            scn.DSUseCardAction(site, "Initiate battle");
        } else {
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSUseCardAction(site, "Initiate battle");
        }
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void NarrowEscapeMovesAllYourCardsWithAbilityAway() {
        var scn = InitiateBattle(true, true, "luke", "trooper", "droid");
        var escape = scn.GetLSCard("escape");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var camp = scn.GetDSCard("camp");
        //test1: Luke and the trooper moved, the droid has no ability and stays
        //test2: the battle goes on without them
        assertTrue(Offered(scn, VirtualTableScenario.LS, escape));
        scn.LSPlayCard(escape);
        scn.PassAllResponses();
        scn.LSExpectDecision("Choose next card to move away");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("droid"))); //test1
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertAtLocation(camp, luke, trooper); //test1
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("droid"));
        assertInZone(Zone.TOP_OF_USED_PILE, escape);
        assertFalse(scn.IsParticipatingInBattle(luke)); //test2
    }

    @Test
    public void NarrowEscapeNeedsRebelOfAbilityGreaterThanTwo() {
        var scn = InitiateBattle(true, true, "trooper");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("escape")));
    }

    @Test
    public void NarrowEscapeMayNotBePlayedWhenYouInitiated() {
        var scn = InitiateBattle(false, true, "luke");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("escape")));
    }

    @Test
    public void NarrowEscapeMayNotBePlayedWithNowhereToMove() {
        var scn = InitiateBattle(true, false, "luke");
        assertFalse(Offered(scn, VirtualTableScenario.LS, scn.GetLSCard("escape")));
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
