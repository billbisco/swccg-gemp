package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_12_090_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("fighter", "12_90");
                    put("fighter2", "12_90");
                    put("xwing", "1_146");
                    put("naboo", "12_78");
                    put("tatooine", "1_127");
                    put("pilot", "2_23");
                }},
                new HashMap<>() {{
                    put("tie", "1_303");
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
    public void NabooDefenseFighterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("fighter").getBlueprint();

        assertEquals("Naboo Defense Fighter", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.N_1_STARFIGHTER);
        }});
    }

    @Test
    public void NabooDefenseFighterIsPowerPlusOneAtNaboo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("naboo"));
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("naboo"), scn.GetLSCard("fighter"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("fighter2"));
        assertEquals(3, scn.GetPower(scn.GetLSCard("fighter")));
        assertEquals(2, scn.GetPower(scn.GetLSCard("fighter2")));
    }

    @Test
    public void NabooDefenseFighterPilotSuspendsPermanentPilot() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("fighter"));
        assertEquals(1, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetLSCard("fighter"), true), scn.epsilon);
        scn.BoardAsPilot(scn.GetLSCard("fighter"), scn.GetLSCard("pilot"));
        assertEquals(0, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetLSCard("fighter"), true), scn.epsilon);
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetLSCard("tatooine")));
    }

    @Test
    public void NabooDefenseFighterDrawsBattleDestinyOnlyWithAnotherN1Starfighter() {
        for (String other : new String[]{"fighter2", "xwing"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
            scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("fighter"), scn.GetLSCard(other), scn.GetDSCard("tie"));
            scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("tatooine"));
            scn.PassWeaponsSegmentActions();
            scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
            assertEquals(other.equals("fighter2"), scn.LSDecisionAvailable("battle destiny?"));
        }
    }
}
