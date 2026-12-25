package com.gempukku.swccgo.cards.set11.dark;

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

public class Card_11_083_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("saber", "9_90");
                    put("surprises", "11_41");
                }},
                new HashMap<>() {{
                    put("parry", "11_83");
                    put("vader", "1_168");
                    put("vaderSaber", "1_324");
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
    public void LightsaberParryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("parry").getBlueprint();

        assertEquals("Lightsaber Parry", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void LightsaberParryPreventsLightsabersFromTargetingCharacters() {
        for (boolean played : new boolean[]{true, false}) {
            var scn = GetScenario();
            var site = scn.GetDSStartingLocation();
            var parry = scn.GetDSCard("parry");
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("vaderSaber"));
            scn.MoveCardsToDSHand(parry);
            scn.SkipToLSTurn(Phase.BATTLE);
            scn.LSUseCardAction(site, "Initiate battle");
            scn.PassForceUseResponses();
            assertTrue(Offered(scn, VirtualTableScenario.DS, parry));
            if (played)
                scn.DSPlayCard(parry);
            scn.PassAllResponses();
            assertTrue(scn.AwaitingLSWeaponsSegmentActions());
            assertEquals(!played, scn.LSCardActionAvailable(scn.GetLSCard("saber")));
            if (played)
                assertInZone(Zone.TOP_OF_USED_PILE, parry);
        }
    }

    @Test
    public void LightsaberParryNeedsYourCharacterWithLightsaberInBattle() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("parry"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        assertFalse(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("parry")));
    }

    /** Light Side initiates a duel, and Dark Side answers with Lightsaber Parry. */
    private VirtualTableScenario ParryDuel() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("parry"));
        scn.MoveCardsToLSHand(scn.GetLSCard("surprises"));
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("surprises"));
        scn.LSChooseCard(scn.GetDSCard("vader"));
        scn.LSChooseCard(scn.GetLSCard("luke"));
        assertTrue(Offered(scn, VirtualTableScenario.DS, scn.GetDSCard("parry")));
        scn.DSPlayCard(scn.GetDSCard("parry"));
        scn.PassAllResponsesUntil("Choose effect");
        scn.LSExpectDecision("Choose effect");
        return scn;
    }

    @Test
    public void LightsaberParryLetsOpponentCancelDuel() {
        var scn = ParryDuel();
        int lost = scn.GetLSLostPileCount();
        scn.LSChooseOption("Cancel duel");
        scn.PassAllResponses();
        assertFalse(scn.gameState().isDuringDuel());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("parry"));
        assertTrue(scn.GetLSLostPileCount() <= lost + 1);
    }

    @Test
    public void LightsaberParryLetsOpponentLoseFourForceToContinueDuel() {
        var scn = ParryDuel();
        int lost = scn.GetLSLostPileCount();
        scn.LSChooseOption("Lose 4 Force");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 4, scn.GetLSLostPileCount());
        assertTrue(scn.gameState().isDuringDuel());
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
