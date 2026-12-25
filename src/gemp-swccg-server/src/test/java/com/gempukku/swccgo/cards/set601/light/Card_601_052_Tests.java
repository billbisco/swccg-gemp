package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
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

public class Card_601_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "601_52");
                    put("saber", "9_90");
                    put("red5", "2_71");
                    put("xwing", "1_146");
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("have", "1_248");
                    put("star", "1_301");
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
    public void LukeSkywalkerStrongInTheForceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Luke Skywalker, Strong In The Force", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.TATOOINE);
            add(Icon.LEGACY_BLOCK_6);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RED_SQUADRON);
            add(Keyword.ROGUE_SQUADRON);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LUKE);
        }});
    }

    @Test
    public void LukeSkywalkerStrongInTheForceAddsThreeToPowerOfStarshipHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("card"));
        assertEquals(scn.GetLSCard("xwing").getBlueprint().getPower() + 3, scn.GetPower(scn.GetLSCard("xwing")), scn.epsilon);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
    }

    @Test
    public void LukeSkywalkerStrongInTheForceMayAddDestinyOnlyWhileArmedWithLukesLightsaber() {
        for (boolean armed : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
            if (armed)
                scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("saber"));
            scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(armed, scn.LSCardActionAvailable(scn.GetLSCard("card"), "power"));
            assertEquals(armed, scn.LSCardActionAvailable(scn.GetLSCard("card"), "attrition"));
        }
    }

    @Test
    public void LukeSkywalkerStrongInTheForceAddsOnlyOneDestinyPerBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("saber"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.LSUseCardAction(scn.GetLSCard("card"), "power");
        scn.PassAllResponses();
        assertEquals(1, scn.game().getModifiersQuerying().getNumDestinyDrawsToTotalPowerOnly(scn.gameState(), scn.LS, false, false));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "attrition"));
    }

    @Test
    public void LukeSkywalkerStrongInTheForceCancelsIHaveYouNowWhileArmedWithLukesLightsaber() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetLSCard("card"), scn.GetLSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("have"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("have"));
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }
}
