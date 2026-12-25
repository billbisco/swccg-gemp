package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_9_133_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "9_24");
                    put("padawan", "1_19");
                    put("odds", "4_27");
                    put("alter", "1_71");
                }},
                new HashMap<>() {{
                    put("hide", "9_133");
                    put("rebellion", "9_127");
                    put("rumors", "8_127");
                    put("mobilization", "9_129");
                    put("battleorder", "8_118");
                    put("disturbance", "1_208");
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
    public void YouCannotHideForeverStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hide").getBlueprint();

        assertEquals("You Cannot Hide Forever", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DEATH_STAR_II, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void YouCannotHideForeverOpponentsJediAreDefenseValueMinusOne() {
        var scn = GetScenario();
        //test1: Luke Skywalker, Jedi Knight
        //test2: not a Rebel who is not a Jedi
        var hide = scn.GetDSCard("hide");
        var luke = scn.GetLSCard("luke");
        var padawan = scn.GetLSCard("padawan");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, padawan);
        int jedi = scn.GetDefense(luke);
        int other = scn.GetDefense(padawan);
        scn.MoveCardsToDSSideOfTable(hide);
        assertEquals(jedi - 1, scn.GetDefense(luke)); //test1
        assertEquals(other, scn.GetDefense(padawan)); //test2
    }

    @Test
    public void YouCannotHideForeverCancelsNeverTellMeTheOddsWhenPlayed() {
        var scn = GetScenario();
        var hide = scn.GetDSCard("hide");
        var odds = scn.GetLSCard("odds");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(hide);
        scn.MoveCardsToLSHand(odds);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(odds);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, odds);
    }

    @Test
    public void YouCannotHideForeverMayBePlacedInLostPileToTakeFreeEndorOrDeathStarIIEffectIntoHand() {
        var scn = GetScenario();
        //test1: [Death Star II] and [Endor] Effects that deploy for free
        //test2: not the ones that cost 2 Force
        //test3: not one of another set
        var hide = scn.GetDSCard("hide");
        var rebellion = scn.GetDSCard("rebellion");
        var rumors = scn.GetDSCard("rumors");
        var mobilization = scn.GetDSCard("mobilization");
        var battleorder = scn.GetDSCard("battleorder");
        var disturbance = scn.GetDSCard("disturbance");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(hide);
        scn.SkipToPhase(Phase.CONTROL);
        for (var card : new PhysicalCardImpl[] {rebellion, rumors, mobilization, battleorder, disturbance})
            scn.MoveCardsToBottomOfDSReserveDeck(card);
        scn.DSUseCardAction(hide);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, hide);
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(mobilization);
        scn.PassAllResponses();
        assertInHand(mobilization);
    }

    @Test
    public void YouCannotHideForeverIsImmuneToAlter() {
        var scn = GetScenario();
        var hide = scn.GetDSCard("hide");
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luke);
        scn.MoveCardsToDSSideOfTable(hide);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(alter));
    }
}
