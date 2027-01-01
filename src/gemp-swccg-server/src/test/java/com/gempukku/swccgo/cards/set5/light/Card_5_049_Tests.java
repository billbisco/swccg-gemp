package com.gempukku.swccgo.cards.set5.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_5_049_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blow", "5_49");
                    put("luke", "1_19");
                    put("saber", "9_90");
                    put("obi", "1_21");
                    put("obiSaber", "1_157");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("circle", "1_271");
                    put("epicDuel", "5_129");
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
    public void GlancingBlowStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("blow").getBlueprint();

        assertEquals("Glancing Blow", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void GlancingBlowReducesVadersPowerToZeroForOneForce() {
        for (boolean armed : new boolean[]{true, false}) {
            var scn = GetScenario();
            var site = scn.GetLSStartingLocation();
            var blow = scn.GetLSCard("blow");
            var vader = scn.GetDSCard("vader");
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), vader);
            if (armed)
                scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("saber"));
            scn.MoveCardsToLSHand(blow);
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            assertEquals(armed, scn.LSCardPlayAvailable(blow));
            if (armed) {
                int lost = scn.GetLSLostPileCount();
                scn.LSPlayCard(blow);
                scn.LSChooseCard(vader);
                scn.PassAllResponsesUntil("Choose Force to lose");
                scn.LSPayRemainingForceLossFromReserveDeck();
                scn.PassAllResponses();
                assertEquals(0, scn.game().getModifiersQuerying().getPower(scn.gameState(), vader), scn.epsilon);
                assertEquals(lost + 2, scn.GetLSLostPileCount());
            }
        }
    }

    @Test
    public void GlancingBlowCancelsOpponentsDuelDestinyOnlyWithLightsaber() {
        for (boolean armed : new boolean[]{true, false}) {
            var scn = GetScenario();
            var blow = scn.GetLSCard("blow");
            scn.StartGame();
            scn.MoveCardsToDSSideOfTable(scn.GetDSCard("epicDuel"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("obi"));
            if (armed)
                scn.AttachCardsTo(scn.GetLSCard("obi"), scn.GetLSCard("obiSaber"));
            scn.MoveCardsToDSHand(scn.GetDSCard("circle"));
            scn.MoveCardsToLSHand(blow);
            scn.EnsureDSForcePile(3);
            scn.SkipToPhase(Phase.CONTROL);
            for (int i = 0; i < 2; ++i) {
                scn.PrepareDSDestiny(5);
                scn.PrepareLSDestiny(1);
            }
            scn.DSPlayCard(scn.GetDSCard("circle"), "Initiate epic duel");
            scn.DSChooseCard(scn.GetDSCard("vader"));
            scn.DSChooseCard(scn.GetLSCard("obi"));
            assertEquals(armed, Offered(scn, VirtualTableScenario.LS, blow));
            if (armed) {
                scn.LSPlayCard(blow, "Cancel duel destiny");
                scn.PassAllResponsesUntil("Choose Force to lose");
                // Vader 6 + 5 = 11 still beats Obi-Wan 6 + 2 + 2 = 10; with both draws it would be 16
                assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("obi"));
                assertInZone(Zone.LOST_PILE, blow);
            }
        }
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
