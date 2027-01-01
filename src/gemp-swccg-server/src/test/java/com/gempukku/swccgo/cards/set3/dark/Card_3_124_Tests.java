package com.gempukku.swccgo.cards.set3.dark;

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

public class Card_3_124_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nightfall", "1_56");
                    put("trooper", "1_28");
                    put("missing", "1_19");
                    put("elsewhere", "1_28");
                    put("handler", "3_21");
                }},
                new HashMap<>() {{
                    put("exposure", "3_124");
                    put("hoth", "3_143");
                    put("perimeter", "3_144");
                    put("imperial", "3_92");
                    put("corridor", "3_146");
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
    public void ExposureStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("exposure").getBlueprint();

        assertEquals("Exposure", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetNightOnHoth(int force) {
        var scn = GetScenario();
        var hoth = scn.GetDSCard("hoth");
        var perimeter = scn.GetDSCard("perimeter");
        scn.StartGame();
        scn.MoveLocationToTable(hoth);
        scn.MoveLocationToTable(perimeter);
        scn.MoveLocationToTable(scn.GetDSCard("corridor"));
        scn.AttachCardsTo(hoth, scn.GetLSCard("nightfall"));
        scn.MoveCardsToLocation(perimeter, scn.GetLSCard("trooper"), scn.GetLSCard("missing"), scn.GetDSCard("imperial"));
        scn.MakeCardGoMissing(scn.GetLSCard("missing"));
        scn.MoveCardsToLocation(scn.GetDSCard("corridor"), scn.GetLSCard("handler"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("elsewhere"));
        scn.MoveCardsToDSHand(scn.GetDSCard("exposure"));
        scn.DSActivateForceCheat(force);
        scn.DSPass();
        scn.DSChooseYes();
        scn.LSPass();
        scn.SkipToPhase(Phase.CONTROL);
        return scn;
    }

    @Test
    public void ExposureLosesAllPresentOrMissingAtExteriorMarkerSitesUnderNighttimeConditionsForOneForceEach() {
        var scn = GetNightOnHoth(3);
        assertEquals(3, scn.GetDSForcePileCount());
        scn.DSPlayCard(scn.GetDSCard("exposure"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetLSCard("missing"));
        scn.PassAllResponses();
        while (scn.DSDecisionAvailable("Lost Pile"))
            scn.DSDecided(scn.DSGetADParamAsList("cardId").getFirst());
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSForcePileCount());
        assertEquals(2, scn.GetLSLostPileCount());
        assertEquals(2, scn.GetDSLostPileCount());
        assertAtLocation(scn.GetDSCard("corridor"), scn.GetLSCard("handler"));
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("elsewhere"));
    }

    @Test
    public void ExposureNeedsForceForEveryCharacter() {
        var scn = GetNightOnHoth(2);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("exposure")));
    }
}
