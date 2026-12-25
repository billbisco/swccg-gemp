package com.gempukku.swccgo.cards.set210.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

/** The Grand Inquisitor */
public class Card_210_046_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "210_46"); // The Grand Inquisitor
                    put("tie", "1_306"); // Vader's Custom TIE
                    put("vader", "1_168"); // Darth Vader
                    put("eisley", "1_295"); // Tatooine: Mos Eisley
                    put("naboo", "12_169"); // Naboo
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TheGrandInquisitorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("The Grand Inquisitor", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_10);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INQUISITOR);
            add(Keyword.LEADER);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.THE_GRAND_INQUISITOR);
        }});
    }

    @Test
    public void TheGrandInquisitorAddsTwoToPowerOfAnythingHePilotsAndIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("naboo"));
        scn.MoveCardsToLocation(scn.GetDSCard("naboo"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("card"));
        assertEquals(4, scn.GetPower(scn.GetDSCard("tie"))); // the starship has power 2
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card")), VirtualTableScenario.epsilon);
    }

    /** The given character has just been forfeited from the same site as The Grand Inquisitor; Light Side still owes battle damage. */
    private VirtualTableScenario GetForfeited(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("vader"), scn.GetLSCard(character));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(scn.GetLSCard(character));
        return scn;
    }

    @Test
    public void TheGrandInquisitorMakesOpponentLoseOneForceForJediLostFromSameSite() {
        var scn = GetForfeited("obiwan");
        int life = scn.GetLSLifeForceRemaining();
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        assertEquals(life - 1, scn.GetLSLifeForceRemaining());
    }

    @Test
    public void TheGrandInquisitorInquisitorMayFollowJediWhoMovedFromHere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("eisley"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("obiwan"));
        scn.DSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(1);
        scn.LSMoveCard(scn.GetLSCard("obiwan"), scn.GetDSCard("eisley"));
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"), "Have Inquisitor follow character")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Have Inquisitor follow character");
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("eisley"), scn.GetDSCard("card"));
    }
}
