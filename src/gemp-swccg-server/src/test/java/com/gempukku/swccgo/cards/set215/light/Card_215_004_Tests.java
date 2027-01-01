package com.gempukku.swccgo.cards.set215.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Cal Kestis */
public class Card_215_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obi", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "215_4"); // Cal Kestis
                }},
                new HashMap<>() {{
                    put("storm", "1_194"); // Stormtrooper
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
    public void CalKestisStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Cal Kestis", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_15, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.REPUBLIC);
            add(Icon.VIRTUAL_SET_15);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PADAWAN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.CAL_KESTIS);
        }});
    }
    private VirtualTableScenario Battle(boolean here) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obi"), scn.GetDSCard("storm"));
        scn.MoveCardsToLocation(here ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(1);
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        return scn;
    }
    @Test
    public void CalKestisMayUseHisAbilityInsteadOfDrawingBattleDestinyHere() {
        var scn = Battle(true);
        for (int i = 0; i < 30 && !(scn.GetDecidingPlayer().equals(scn.LS) && scn.LSCardActionAvailable(scn.GetLSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(4, scn.GetUnpaidDSAttrition());
    }
    @Test
    public void CalKestisMayNotReplaceBattleDestinyElsewhere() {
        var scn = Battle(false);
        while (scn.GetCurrentDecision().getText().contains("esponses") && scn.GetUnpaidDSAttrition() == 0) {
            if (scn.GetDecidingPlayer().equals(scn.LS)) assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertEquals(1, scn.GetUnpaidDSAttrition());
    }

    @Test
    public void CalKestisReplacesCardFromHandDuringOpponentsDrawPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToLSHand(scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DRAW);
        scn.DSPass();
        int hand = scn.GetLSHandCount();
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(hand, scn.GetLSHandCount());
        assertEquals(reserve, scn.GetLSReserveDeckCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
