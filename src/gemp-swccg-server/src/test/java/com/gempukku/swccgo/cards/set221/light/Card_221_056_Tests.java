package com.gempukku.swccgo.cards.set221.light;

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
import static org.junit.Assert.assertTrue;

/** Credits Will Do Fine */
public class Card_221_056_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "221_56"); // Credits Will Do Fine
                    put("obi", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                OBJECTIVE,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CreditsWillDoFineStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Credits Will Do Fine", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.VIRTUAL_SET_21);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void CreditsWillDoFineStacksForceLostWhenYouInitiateForceDrainAtWattosJunkyard() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var obi = scn.GetLSCard("obi");

        var junkyard = scn.GetLSCard("junkyard");
        scn.StartGame();
        assertTrue(scn.IsCardActive(card));
        scn.MoveCardsToLocation(junkyard, obi);
        scn.SkipToLSTurn(Phase.CONTROL);
        var top = scn.GetTopOfDSReserveDeck();
        scn.LSForceDrainAt(junkyard);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(card, top));
        assertEquals(1, scn.GetStackedCards(card).size());
    }

    @Test
    public void CreditsWillDoFineStacksForceLostWhenYouWinBattleAtWattosJunkyard() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var obi = scn.GetLSCard("obi");
        var trooper = scn.GetDSCard("trooper");

        var junkyard = scn.GetLSCard("junkyard");
        scn.StartGame();
        scn.MoveCardsToLocation(junkyard, obi, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(junkyard);
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetStackedCards(card).size());
    }

    @Test
    public void CreditsWillDoFineStacksNothingForForceDrainElsewhere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var obi = scn.GetLSCard("obi");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, obi);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(dsSite);
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(0, scn.GetStackedCards(card).size());
    }

    private static final StartingSetup OBJECTIVE = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "12_89"); // The Hyperdrive Generator's Gone
                put("junkyard", "12_87"); // Tatooine: Watto's Junkyard
                put("outskirts", "11_42"); // Tatooine: City Outskirts
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSExpectDecision("On which side");
            scn.LSChoose("Left");
            scn.LSExpectDecision("next to");
            scn.LSChooseCard(scn.GetDSStartingLocation());
            scn.LSChoose("Left");
        }
    };
}
