package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_201_020_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "201_20");
                    put("speeder", "3_69");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("plains", "3_148");
                    put("walker", "3_157");
                    put("cannon", "3_158");
                    put("crash", "3_120");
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
    public void DashInRogue12StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Dash In Rogue 12", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_1, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.PILOT);
            add(Icon.VIRTUAL_SET_1);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
            add(Keyword.SNOWSPEEDER);
            add(Keyword.ROGUE_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.T_47);
        }});
    }

    @Test
    public void DashInRogue12ProtectsOtherT47sHereFromCrashLandingAndWeaponsUnlessHit() {
        for (boolean hit : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("plains"));
            scn.MoveCardsToLocation(scn.GetDSCard("plains"), scn.GetLSCard("card"), scn.GetLSCard("speeder"), scn.GetDSCard("walker"));
            scn.AttachCardsTo(scn.GetDSCard("walker"), scn.GetDSCard("cannon"));
            scn.GetLSCard("card").setHit(hit);
            assertEquals(hit, Filters.canBeTargetedBy(scn.GetDSCard("crash")).accepts(scn.game(), scn.GetLSCard("speeder")));
            assertEquals(hit, Filters.canBeTargetedBy(scn.GetDSCard("cannon")).accepts(scn.game(), scn.GetLSCard("speeder")));
            assertTrue(Filters.canBeTargetedBy(scn.GetDSCard("cannon")).accepts(scn.game(), scn.GetLSCard("card")));
            assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        }
    }
}
