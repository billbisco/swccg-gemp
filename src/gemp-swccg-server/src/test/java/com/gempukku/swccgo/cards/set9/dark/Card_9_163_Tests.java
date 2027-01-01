package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Saber 2 */
public class Card_9_163_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "9_163"); // Saber 2
                    put("phennir", "9_116"); // Major Turr Phennir
                    put("fel", "9_99"); // Baron Soontir Fel
                    put("saber1", "9_162"); // Saber 1
                    put("pilot", "1_180"); // Imperial Pilot
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void Saber2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Saber 2", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SABER_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
    }

    @Test
    public void Saber2WithPhennirIsImmuneToAttritionLessThanFourAndRaisesForfeitOfOtherSaberPilotInBattle() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var phennir = scn.GetDSCard("phennir");
        var fel = scn.GetDSCard("fel");
        var saber1 = scn.GetDSCard("saber1");
        var pilot = scn.GetDSCard("pilot");
        var tie = scn.GetDSCard("tie");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, saber1, xwing, tie);
        scn.BoardAsPilot(card, phennir);
        scn.BoardAsPilot(saber1, fel);
        scn.BoardAsPilot(tie, pilot);
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card), scn.epsilon);
        assertEquals(5, scn.GetForfeit(fel));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(5 + 1, scn.GetForfeit(fel));
        assertEquals(3, scn.GetForfeit(phennir));
        assertEquals(2, scn.GetForfeit(pilot));
    }

    @Test
    public void Saber2HasNoImmunityOrForfeitBonusWithAnotherPilot() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var fel = scn.GetDSCard("fel");
        var saber1 = scn.GetDSCard("saber1");
        var pilot = scn.GetDSCard("pilot");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card, saber1, xwing);
        scn.BoardAsPilot(card, pilot);
        scn.BoardAsPilot(saber1, fel);
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card), scn.epsilon);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(5, scn.GetForfeit(fel));
    }
}
