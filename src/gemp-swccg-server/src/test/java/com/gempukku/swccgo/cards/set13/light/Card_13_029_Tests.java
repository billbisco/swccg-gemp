package com.gempukku.swccgo.cards.set13.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_13_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "13_29");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("mos", "1_128");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("trooper2", "1_194");
                    put("jawa", "1_182");
                    put("jabba", "6_109");
                    put("bossk", "4_92");
                    put("cantina", "1_290");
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
    public void LeiaRebelPrincessStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leia").getBlueprint();

        assertEquals("Leia, Rebel Princess", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{ add(Persona.LEIA); }});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REFLECTIONS_III);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void LeiaRebelPrincessMayCancelForceDrainAtRelatedSiteTwicePerGameByRecyclingTopOfLostPile() {
        var scn = GetScenario();
        //test1: canceled; the top card of the Lost Pile goes on the Reserve Deck
        //test2: not a third time
        var leia = scn.GetLSCard("leia");
        var cantina = scn.GetDSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leia);
        scn.MoveCardsToLocation(cantina, scn.GetDSCard("trooper"));
        for (int turn = 1; turn <= 3; turn++) {
            if (turn > 1)
            scn.SkipToDSTurn(Phase.CONTROL);
            else
            scn.SkipToPhase(Phase.CONTROL);
            var lost = scn.GetLSCard("rebel");
            scn.MoveCardsToTopOfOwnLostPile(lost);
            scn.DSForceDrainAt(cantina);
            boolean offered = false;
            for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
                boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(leia, "Cancel Force drain");
                if (offeredNow) {
                    offered = true;
                    scn.LSUseCardAction(leia, "Cancel Force drain");
                    assertSame(lost, scn.GetTopOfLSReserveDeck()); //test1
                }
                else
                scn.PlayerPass(scn.GetDecidingPlayer());
            }
            assertEquals(turn < 3, offered); //test2
            assertEquals(turn == 3, scn.AwaitingLSForceLossPayment());
            if (turn == 3)
            break;
            scn.SkipToLSTurn();
        }
    }

    @Test
    public void LeiaRebelPrincessMakesOpponentsTotalAbilityZeroUnlessNonAlienCharacterThere() {
        var scn = GetScenario();
        //test1: only an alien of ability 2
        //test2: an Imperial too
        //test3: another site
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("bossk"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("jabba"));
        assertEquals(2, scn.GetDSAbilityAtLocation(site));
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"));
        assertEquals(0, scn.GetDSAbilityAtLocation(site)); //test1
        assertEquals(4, scn.GetLSAbilityAtLocation(site));
        assertNotEquals(0, scn.GetDSAbilityAtLocation(scn.GetLSStartingLocation())); //test3
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        assertEquals(2 + 1, scn.GetDSAbilityAtLocation(site)); //test2
    }

    @Test
    public void LeiaRebelPrincessIsImmuneToAttritionLessThanFiveIfWithLukeOrJabba() {
        //test1: Luke; test2: Jabba; test3: another Rebel
        for (String name : new String[]{"luke", "jabba", "rebel"}) {
            var scn = GetScenario();
            var leia = scn.GetLSCard("leia");
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), leia, name.equals("jabba") ? scn.GetDSCard(name) : scn.GetLSCard(name));
            assertEquals(name.equals("rebel") ? 0 : 5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), leia), scn.epsilon); //test1 test2 test3
        }
    }
}
