package com.gempukku.swccgo.cards.set13.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_13_051_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("talon", "10_24");
                    put("dash", "10_6");
                    put("trooper", "1_28");
                    put("stew", "1_72");
                    put("chances", "1_77");
                    put("ketwol", "7_25");
                    put("bay", "1_124");
                    put("bay2", "1_129");
                }},
                new HashMap<>() {{
                    put("card", "13_51");
                    put("vader", "1_168");
                }},
                15, 15,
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
    public void AUselessGestureStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.REFLECTIONS_III, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void PlayBeruStewWithSmugglers(VirtualTableScenario scn, PhysicalCardImpl... characters) {
        var stew = scn.GetLSCard("stew");
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), characters);
        scn.MoveCardsToLSHand(stew);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(stew);
        scn.PassAllResponses();
    }

    @Test
    public void AUselessGesturePlacesOpponentsLostInterruptOutOfPlayWithThreeSmugglers() {
        var scn = GetScenario();
        scn.StartGame();
        PlayBeruStewWithSmugglers(scn, scn.GetLSCard("han"), scn.GetLSCard("talon"), scn.GetLSCard("dash"));
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("stew"));
    }

    @Test
    public void AUselessGestureLeavesInterruptInLostPileWithOnlyTwoSmugglers() {
        var scn = GetScenario();
        scn.StartGame();
        PlayBeruStewWithSmugglers(scn, scn.GetLSCard("han"), scn.GetLSCard("talon"), scn.GetLSCard("trooper"));
        assertEquals(scn.GetLSCard("stew"), scn.GetTopOfLSLostPile());
    }

    @Test
    public void AUselessGestureCancelsDontUnderestimateOurChances() {
        var scn = GetScenario();
        //test1: canceled, so battle damage is not tripled
        var chances = scn.GetLSCard("chances");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(site, vader, han);
        scn.MoveCardsToLSHand(chances);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        while (!scn.LSCardPlayAvailable(chances)) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        scn.LSPlayCard(chances);
        scn.PassAllResponses();
        assertEquals(chances, scn.GetTopOfLSLostPile());
        scn.SkipToDamageSegment(false);
        assertEquals(3, scn.GetUnpaidLSBattleDamage()); //test1
    }

    @Test
    public void AUselessGestureLetsKetwolExchangeDockingBayOnlyOncePerGame() {
        var scn = GetScenario();
        //test1: used on one turn, not offered again on a later turn
        var ketwol = scn.GetLSCard("ketwol");
        var bay = scn.GetLSCard("bay");
        var bay2 = scn.GetLSCard("bay2");
        var trooper = scn.GetLSCard("trooper");
        var han = scn.GetLSCard("han");

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), ketwol);
        scn.MoveCardsToLSHand(bay, bay2);
        scn.MoveCardsToTopOfLSLostPile(trooper, han);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(ketwol);
        scn.LSChooseCard(bay);
        scn.PassAllResponses();
        assertInHand(han);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertInHand(bay2);
        assertFalse(scn.LSCardActionAvailable(ketwol)); //test1
    }
}
