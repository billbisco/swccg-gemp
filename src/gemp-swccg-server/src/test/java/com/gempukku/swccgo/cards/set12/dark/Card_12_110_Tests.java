package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Lott Dod */
public class Card_12_110_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("palpatine", "12_28"); // Senator Palpatine
                    put("valorum", "12_30"); // Supreme Chancellor Valorum
                }},
                new HashMap<>() {{
                    put("card", "12_110"); // Lott Dod
                    put("senate", "12_167"); // Coruscant: Galactic Senate
                    put("aks", "12_97"); // Aks Moe
                    put("pilot", "12_111"); // Neimoidian Pilot
                    put("rune", "12_117"); // Rune Haako
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LottDodStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lott Dod", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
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
            add(Keyword.SENATOR);
        }});
        assertEquals(Species.NEIMOIDIAN, card.getSpecies());
    }

    @Test
    public void LottDodHasAmbitionBlockadeAndTradeAgendas() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("card"));
        for (Agenda agenda : Agenda.values())
            assertEquals(agenda == Agenda.AMBITION || agenda == Agenda.BLOCKADE || agenda == Agenda.TRADE, scn.game().getModifiersQuerying().hasAgenda(scn.gameState(), scn.GetDSCard("card"), agenda));
    }

    @Test
    public void LottDodTakesAnyOneCardFromForcePileOncePerControlPhaseWhileInSenateMajority() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("card"));
        scn.DSActivateForceCheat(2);
        scn.MoveCardsToTopOfDSForcePile(scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card into hand from Force Pile");
        assertEquals(force, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("vader"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void LottDodMayNotTakeCardWithoutSenateMajorityOrOutsideYourControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("card"), scn.GetLSCard("palpatine"), scn.GetLSCard("valorum"));
        scn.DSActivateForceCheat(2);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
        scn.MoveOutOfPlay(scn.GetLSCard("palpatine"));
        scn.MoveOutOfPlay(scn.GetLSCard("valorum"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void LottDodOtherNeimoidiansForfeitPlusTwoOnlyWhileAtGalacticSenate() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("senate"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("rune"), scn.GetDSCard("pilot"), scn.GetDSCard("vader"));
        assertEquals(6, scn.GetForfeit(scn.GetDSCard("rune")));
        scn.MoveCardsToLocation(scn.GetDSCard("senate"), scn.GetDSCard("card"));
        assertEquals(6 + 2, scn.GetForfeit(scn.GetDSCard("rune")));
        assertEquals(2 + 2, scn.GetForfeit(scn.GetDSCard("pilot")));
        assertEquals(8, scn.GetForfeit(scn.GetDSCard("vader")));
        assertEquals(5, scn.GetForfeit(scn.GetDSCard("card")));
    }
}
