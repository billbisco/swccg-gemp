package com.gempukku.swccgo.cards.set211.dark;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>() {{
                    put("advisor", "211_15");
                    put("chamber", "6_162");
                    put("pit", "6_166");
                    put("xizor", "10_45");
                    put("bib", "13_55");
                    put("rodian", "2_104");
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
    public void TwilekAdvisorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("advisor").getBlueprint();

        assertEquals("Twi'lek Advisor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        assertTrue(card.hasVirtualSuffix());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_11);
            add(Icon.INTERRUPT);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void TwilekAdvisorDeploysPitWithAudienceChamberOnTable() {
        var scn = GetScenario();
        var advisor = scn.GetDSCard("advisor");
        var chamber = scn.GetDSCard("chamber");
        var pit = scn.GetDSCard("pit");
        var rodian = scn.GetDSCard("rodian");
        scn.StartGame();
        scn.MoveCardsToDSHand(advisor);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(pit, rodian);
        assertFalse(scn.DSCardPlayAvailable(advisor));

        scn.MoveLocationToTable(chamber);
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(pit, rodian);
        scn.DSPlayCard(advisor, "Deploy Passenger Deck or a pit");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(pit);
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, pit);
    }

    @Test
    public void TwilekAdvisorDeploysAlienLeaderOrTwilekToAudienceChamber() {
        var scn = GetScenario();
        var advisor = scn.GetDSCard("advisor");
        var chamber = scn.GetDSCard("chamber");
        var xizor = scn.GetDSCard("xizor");
        var bib = scn.GetDSCard("bib");
        var rodian = scn.GetDSCard("rodian");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToDSHand(advisor);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.MoveCardsToTopOfDSReserveDeck(xizor, bib, rodian);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(advisor, "Deploy an alien leader or Twi'lek");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(bib);
        scn.PassAllResponses();
        assertAtLocation(chamber, bib);
    }
}
