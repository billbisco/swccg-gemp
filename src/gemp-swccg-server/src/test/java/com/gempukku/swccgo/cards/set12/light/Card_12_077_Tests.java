package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_12_077_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("malastare", "12_77");
                    put("arena", "11_44");
                    put("race", "11_24");
                    put("anakin", "11_47");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("sebulba", "11_97");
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
    public void MalastareStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("malastare").getBlueprint();

        assertEquals("Malastare", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("malastare")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("malastare")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.DARK_FORCE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(3, card.getParsec());
    }

    /** Light Side's Boonta Eve Podrace is under way and Light Side's race total passes 24; it finishes in the move phase. */
    private void FinishPodraceWonByLightSide(VirtualTableScenario scn) {
        var arena = scn.GetLSCard("arena");
        var race = scn.GetLSCard("race");
        var anakin = scn.GetLSCard("anakin");
        var sebulba = scn.GetDSCard("sebulba");
        scn.MoveLocationToTable(arena);
        scn.AttachCardsTo(arena, race, anakin, sebulba);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(race, "Initiate a Podrace");
        scn.PassAllResponses();
        for (int destiny = 3; destiny <= 7; destiny++) {
            var card = scn.GetLSDestiny(destiny);
            scn.StackCardsOn(anakin, card);
            card.setRaceDestinyForPlayer(scn.LS);
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSPass();
        scn.DSPass();
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
    }

    @Test
    public void MalastareLightSideForceDrainIsOneMoreAfterWinningPodrace() {
        var scn = GetScenario();
        var malastare = scn.GetLSCard("malastare");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(malastare);
        scn.MoveCardsToLocation(malastare, xwing);
        float before = scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), malastare, scn.LS);
        FinishPodraceWonByLightSide(scn);
        assertEquals(scn.LS, scn.gameState().getPodraceWinner());
        assertEquals(before + 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), malastare, scn.LS), scn.epsilon);
    }

    @Test
    public void MalastareLightSideForceDrainIsNotIncreasedWithoutPodrace() {
        var scn = GetScenario();
        var malastare = scn.GetLSCard("malastare");
        var xwing = scn.GetLSCard("xwing");

        scn.StartGame();
        scn.MoveLocationToTable(malastare);
        scn.MoveCardsToLocation(malastare, xwing);
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), malastare, scn.LS), scn.epsilon);
    }
}
