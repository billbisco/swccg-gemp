package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("depa", "12_4");
                    put("council", "12_76");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void DepaBillabaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("depa").getBlueprint();

        assertEquals("Depa Billaba", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(7, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.JEDI_MASTER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JEDI_MASTER);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.JEDI_COUNCIL_MEMBER);
        }});
    }

    @Test
    public void DepaBillabaDeploysOnlyToJediCouncilChamberWhereSheIsImmuneToAttrition() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("council"));
        scn.MoveCardsToLSHand(scn.GetLSCard("depa"));
        scn.EnsureLSForcePile(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("depa"));
        if (scn.LSHasCardChoiceAvailable(scn.GetLSCard("council"))) {
            assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSStartingLocation(), scn.GetDSStartingLocation()));
            scn.LSChooseCard(scn.GetLSCard("council"));
        }
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("council"), scn.GetLSCard("depa"));
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("depa")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("depa"));
        assertFalse(scn.IsImmuneToAttrition(scn.GetLSCard("depa")));
    }

    @Test
    public void DepaBillabaPeeksAtTopCardOfAnyReserveDeckAndMayPlaceItOnUsedPile() {
        for (boolean used : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("council"));
            scn.MoveCardsToLocation(scn.GetLSCard("council"), scn.GetLSCard("depa"));
            scn.SkipToLSTurn(Phase.CONTROL);
            scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("vader"));
            int force = scn.GetLSForcePileCount();
            scn.LSUseCardAction(scn.GetLSCard("depa"));
            scn.LSChooseCard(scn.GetDSCard("vader"));
            scn.PassAllResponses();
            scn.LSDismissRevealedCards();
            scn.PassAllResponses();
            if (used)
                scn.LSChooseYes();
            else
                scn.LSChooseNo();
            scn.PassAllResponses();
            assertInZone(used ? Zone.TOP_OF_USED_PILE : Zone.TOP_OF_RESERVE_DECK, scn.GetDSCard("vader"));
            assertEquals(force - 1, scn.GetLSForcePileCount());
            scn.DSPass();
            assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("depa")));
        }
    }
}
