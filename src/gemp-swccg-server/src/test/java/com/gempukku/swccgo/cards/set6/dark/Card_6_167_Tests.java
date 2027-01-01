package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_167_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("deck", "6_167");
                    put("barge", "6_172");
                    put("tk", "1_194");
                    put("driver", "5_91");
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
    public void JabbasSailBargePassengerDeckStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("deck").getBlueprint();

        assertEquals("Jabba's Sail Barge: Passenger Deck", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.VEHICLE_SITE);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Barge(boolean occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("barge"));
        scn.BoardAsPilot(scn.GetDSCard("barge"), scn.GetDSCard("driver"));
        scn.MoveLocationToTable(scn.GetDSCard("deck"));
        if (occupied)
            scn.MoveCardsToLocation(scn.GetDSCard("deck"), scn.GetDSCard("tk"));
        return scn;
    }

    @Test
    public void JabbasSailBargePassengerDeckMakesSailBargeImmuneToAttritionIfDarkSideOccupies() {
        var scn = Barge(true);
        assertTrue(scn.IsImmuneToAttrition(scn.GetDSCard("barge")));
        scn = Barge(false);
        assertFalse(scn.IsImmuneToAttrition(scn.GetDSCard("barge")));
    }

    @Test
    public void JabbasSailBargePassengerDeckLetsLightSideCharactersEnterForFourForce() {
        for (int force : new int[]{4, 3}) {
            var scn = Barge(false);
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.DrainLSForcePileTo(0);
            scn.LSActivateForceCheat(force);
            scn.SkipToPhase(Phase.MOVE);
            assertEquals(force == 4, scn.LSCardActionAvailable(scn.GetLSCard("luke"), "Enter"));
            if (force == 4) {
                scn.LSUseCardAction(scn.GetLSCard("luke"), "Enter");
                scn.LSChooseCard(scn.GetDSCard("deck"));
                scn.PassAllResponses();
                assertAtLocation(scn.GetDSCard("deck"), scn.GetLSCard("luke"));
                assertEquals(0, scn.GetLSForcePileCount());
            }
        }
    }
}
