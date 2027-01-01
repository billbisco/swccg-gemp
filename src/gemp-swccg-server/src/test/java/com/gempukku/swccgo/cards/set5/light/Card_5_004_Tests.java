package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kebyc", "5_4");
                    put("cloudCity", "5_77");
                    put("bespin", "5_76");
                    put("xwing", "1_146");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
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
    public void KebycStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("kebyc").getBlueprint();

        assertEquals("Kebyc", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ACCOUNTANT);
            add(Keyword.FEMALE);
        }});
    }

    private VirtualTableScenario DrainAtCloudCity(boolean relatedSite) {
        var scn = GetScenario();
        var cloudCity = scn.GetLSCard("cloudCity");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bespin"));
        scn.MoveLocationToTable(cloudCity);
        scn.MoveCardsToLocation(cloudCity, scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(relatedSite ? scn.GetLSStartingLocation() : scn.GetDSStartingLocation(), scn.GetLSCard("kebyc"));
        scn.DSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(cloudCity);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSForceLossPayment());
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetTopOfDSReserveDeck()));
        return scn;
    }

    @Test
    public void KebycMakesOpponentsForceDrainLossesAtRelatedCloudSectorComeFromReserveDeck() {
        var scn = DrainAtCloudCity(true);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetTopOfDSForcePile()));
        assertEquals(1, scn.DSGetCardChoiceCount());
    }

    @Test
    public void KebycDoesNothingAtAnUnrelatedSite() {
        var scn = DrainAtCloudCity(false);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetTopOfDSForcePile()));
    }
}
