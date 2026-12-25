package com.gempukku.swccgo.cards.set3.light;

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

public class Card_3_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("handler", "3_21");
                    put("tauntaun", "3_70");
                    put("trooper", "1_28");
                    put("ridge", "3_62");
                }},
                new HashMap<>() {{
                    put("imperial", "1_194");
                    put("bantha", "1_307");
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
    public void TauntaunHandlerStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("handler").getBlueprint();

        assertEquals("Tauntaun Handler", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.C2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    @Test
    public void TauntaunHandlerAddsTwoToPowerOfCreatureVehicleRidden() {
        var scn = GetScenario();
        var handler = scn.GetLSCard("handler");
        var tauntaun = scn.GetLSCard("tauntaun");
        var ridge = scn.GetLSCard("ridge");

        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, tauntaun);
        assertEquals(1, scn.GetPower(tauntaun));
        scn.BoardAsPassenger(tauntaun, handler);
        assertEquals(3, scn.GetPower(tauntaun));
    }

    private boolean DrawsBattleDestiny(boolean riding) {
        var scn = GetScenario();
        var ridge = scn.GetLSCard("ridge");
        scn.StartGame();
        scn.MoveLocationToTable(ridge);
        scn.MoveCardsToLocation(ridge, scn.GetLSCard("tauntaun"), scn.GetDSCard("imperial"));
        if (riding)
            scn.BoardAsPassenger(scn.GetLSCard("tauntaun"), scn.GetLSCard("handler"));
        else
            scn.MoveCardsToLocation(ridge, scn.GetLSCard("handler"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(ridge);
        scn.SkipToPowerSegment();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        return scn.LSDecisionAvailable("battle destiny?");
    }

    @Test
    public void TauntaunHandlerDrawsOneBattleDestinyOnlyWhileRidingATauntaun() {
        assertTrue(DrawsBattleDestiny(true));
        assertFalse(DrawsBattleDestiny(false));
    }
}
