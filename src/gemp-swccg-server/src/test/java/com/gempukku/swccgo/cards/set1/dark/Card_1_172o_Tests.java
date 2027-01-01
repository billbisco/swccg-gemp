package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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
import static org.junit.Assert.assertTrue;

public class Card_1_172o_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("card", "1_172o");
                    put("ship", "1_299");
                    put("other", "1_302");
                    put("car", "5_178");
                    put("vader", "1_168");
                    put("saber", "1_324");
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
    public void DrEvazanPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Dr. Evazan", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
        }});
    }

    @Test
    public void DrEvazanPrintedAddsPowerOnlyToStarshipHePilots() {
        for (String ship : new String[]{"ship", "other", "car"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            var card = scn.GetDSCard(ship);
            scn.MoveCardsToLocation(ship.equals("car") ? scn.GetDSStartingLocation() : scn.GetLSCard("tatooine"), card);
            scn.BoardAsPilot(card, scn.GetDSCard("card"));
            assertEquals(card.getBlueprint().getPower().intValue() + (ship.equals("car") ? 0 : 2), scn.GetPower(card));
        }
    }

    @Test
    public void DrEvazanPrintedOperatesOnHitCharacterAtSameSite() {
        for (boolean here : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
            scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetDSCard("card"));
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            scn.PrepareDSDestiny(4);
            scn.PrepareDSDestiny(4);
            scn.DSUseCardAction(scn.GetDSCard("saber"));
            scn.DSChooseCard(scn.GetLSCard("luke"));
            for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().contains("ptional response") && !(scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"))); ++i)
                scn.PlayerPass(scn.GetDecidingPlayer());
            assertTrue(scn.GetLSCard("luke").isHit());
            assertEquals(here, scn.GetDecidingPlayer().equals(scn.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card")));
            if (here) {
                scn.DSUseCardAction(scn.GetDSCard("card"));
                scn.DSChooseCard(scn.GetLSCard("luke"));
                scn.PassAllResponses();
                assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("luke"));
            }
        }
    }
}
