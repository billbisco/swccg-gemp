package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.Agenda;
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

public class Card_12_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("senator", "12_29");
                    put("senate", "12_75");
                    put("amidala", "12_22");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                }},
                new HashMap<>() {{
                    put("tarkin", "1_179");
                    put("stormtrooper", "1_194");
                    put("dsenator", "12_113");
                    put("dsenator2", "12_97");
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
    public void SenatorPalpatineAIStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("senator").getBlueprint();

        assertEquals("Senator Palpatine", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getPolitics(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.REPUBLIC);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SENATOR);
        }});
    }

    private VirtualTableScenario GetBattle(boolean majority) {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("senator"));
        if (!majority)
            scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetDSCard("dsenator"), scn.GetDSCard("dsenator2"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, scn.GetDSCard("tarkin"), scn.GetDSCard("stormtrooper"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(4);
        scn.SkipToPowerSegment();
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        return scn;
    }

    @Test
    public void SenatorPalpatineAIAddsOpponentsBattleDestinyToYourTotalPower() {
        var scn = GetBattle(true);
        var senator = scn.GetLSCard("senator");
        int force = scn.GetLSForcePileCount();
        int power = scn.GetLSTotalPower();
        scn.DSPass();
        scn.LSUseCardAction(senator);
        scn.PassResponses("optional");
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(power + 4, scn.GetLSTotalPower());
        scn.PassDestinyDrawResponses();
        assertEquals(4, scn.GetDSTotalDestiny());
    }

    @Test
    public void SenatorPalpatineAINeedsASenateMajority() {
        var scn = GetBattle(false);
        var senator = scn.GetLSCard("senator");
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(senator));
    }

    @Test
    public void SenatorPalpatineAIMakesAmidalaPoliticsPlusOneHereAndHasThreeAgendas() {
        var scn = GetScenario();
        var senator = scn.GetLSCard("senator");
        var senate = scn.GetLSCard("senate");
        var amidala = scn.GetLSCard("amidala");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, amidala);
        float politics = scn.game().getModifiersQuerying().getPolitics(scn.gameState(), amidala);
        scn.MoveCardsToLocation(senate, senator);
        assertEquals(politics + 1, scn.game().getModifiersQuerying().getPolitics(scn.gameState(), amidala), scn.epsilon);
        assertEquals(4, scn.game().getModifiersQuerying().getPolitics(scn.gameState(), senator), scn.epsilon);
        for (var agenda : new Agenda[]{Agenda.AMBITION, Agenda.PEACE, Agenda.ORDER})
            assertTrue(scn.game().getModifiersQuerying().hasAgenda(scn.gameState(), senator, agenda));
        assertFalse(scn.game().getModifiersQuerying().hasAgenda(scn.gameState(), senator, Agenda.WEALTH));
    }
}
