package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Sei Taria */
public class Card_12_027_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "12_27"); // Sei Taria
                    put("valorum", "12_31"); // Supreme Chancellor Valorum
                    put("senate", "12_75"); // Coruscant: Galactic Senate
                    put("xwing", "1_146"); // X-wing
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SeiTariaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Sei Taria", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getPolitics(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void SeiTariaHasPeaceAndTaxationAgendas() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertTrue(Filters.peace_agenda.accepts(scn.game(), scn.GetLSCard("card")));
        assertTrue(Filters.taxation_agenda.accepts(scn.game(), scn.GetLSCard("card")));
        assertFalse(Filters.order_agenda.accepts(scn.game(), scn.GetLSCard("card")));
    }

    @Test
    public void SeiTariaAddsOneToOwnForceGenerationHereOnlyWithValorum() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("valorum"));
        float light = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSStartingLocation(), scn.LS);
        float dark = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSStartingLocation(), scn.DS);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("valorum"));
        assertEquals(light + 1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSStartingLocation(), scn.LS), scn.epsilon);
        assertEquals(dark, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetLSStartingLocation(), scn.DS), scn.epsilon);
    }

    @Test
    public void SeiTariaAddsOneToForceDrainsAtBattlegroundSystemsInSenateMajority() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int reserve = scn.GetDSReserveDeckCount();
        scn.LSForceDrainAt(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        assertEquals(3, scn.GetForceDrainTotal());
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(reserve - 3, scn.GetDSReserveDeckCount());
        assertEquals(1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSStartingLocation(), scn.LS), scn.epsilon);
    }

    @Test
    public void SeiTariaDoesNotAddToForceDrainsWithoutBattlegroundSiteOrOutsideSenate() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetLSCard("xwing"));
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("tatooine"), scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        assertEquals(3, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("tatooine"), scn.LS), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(2, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), scn.GetDSCard("tatooine"), scn.LS), scn.epsilon);
    }
}
