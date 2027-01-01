package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_5_118_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("jedi", "9_24");
                    put("speeder", "3_69");
                    put("red5", "2_71");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("father", "5_118");
                    put("vader", "1_168");
                    put("dantooine", "1_282");
                    put("destroyer", "1_302");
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
    public void IAmYourFatherStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("father").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        assertEquals(CardSubtype.IMMEDIATE, card.getCardSubtype());
    }

        /** Vader (6) and three troopers beat Luke; Light Side pays with cards from Reserve Deck and Luke survives. */
        private void VaderWinsBattleAgainst(VirtualTableScenario scn, PhysicalCardImpl rebel) {
            var site = scn.GetDSStartingLocation();
            scn.MoveCardsToDSHand(scn.GetDSCard("father"));
            scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSFiller(1), rebel);
            scn.DSStartBattleAndSkipToWeaponsSegment(site);
            scn.SkipToDamageSegment(false);
            scn.PassDamageSegmentActions();
            scn.LSPayRemainingBattleDamageFromReserveDeck();
        }

        private void PutOnLuke(VirtualTableScenario scn) {
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
            scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetDSCard("father"));
        }

    @Test
    public void IAmYourFatherDeploysOnLukeWhenVaderJustWonABattleAgainstHim() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var father = scn.GetDSCard("father");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(father);
        scn.MoveCardsToLocation(site, vader, luke);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        scn.DSPlayCard(father);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(luke, father));
    }

    @Test
    public void IAmYourFatherDoesNotDeployOnLukeOfAbilitySix() {
        var scn = GetScenario();
        var jedi = scn.GetLSCard("jedi");
        var father = scn.GetDSCard("father");

        scn.StartGame();
        VaderWinsBattleAgainst(scn, jedi);
        assertInZone(Zone.HAND, father);
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void IAmYourFatherDoesNotDeployWhenVaderBeatSomeoneElse() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var father = scn.GetDSCard("father");

        scn.StartGame();
        VaderWinsBattleAgainst(scn, han);
        assertInZone(Zone.HAND, father);
        assertFalse(scn.IsActiveBattle());
    }

    @Test
    public void IAmYourFatherMakesOpponentLoseTwoForceDuringEachOfYourMovePhases() {
        var scn = GetScenario();
        //test1: once, by your action during your move phase
        //test2: automatically at the end of your next move phase when not used
        //test3: not during opponent's move phase
        var luke = scn.GetLSCard("luke");
        var father = scn.GetDSCard("father");

        scn.StartGame();
        scn.SkipToDSTurn(Phase.DEPLOY);
        PutOnLuke(scn);
        scn.SkipToPhase(Phase.MOVE);
        int lost = scn.GetLSLostPileCount();
        scn.DSUseCardAction(father);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //test1
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //test1

        scn.SkipToLSTurn(Phase.DRAW);
        assertEquals(lost + 2, scn.GetLSLostPileCount()); //test3
        scn.PassDrawActions();
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSActivatePhaseActions());
        scn.SkipToPhase(Phase.MOVE);
        scn.PassMoveActions();
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(lost + 4, scn.GetLSLostPileCount()); //test2
    }

    @Test
    public void IAmYourFatherResetsLukesPowerAndForfeitToZeroOnlyWhereVaderIs() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var father = scn.GetDSCard("father");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        PutOnLuke(scn);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vader);
        assertEquals(3, scn.GetPower(luke));
        assertEquals(7, scn.GetForfeit(luke));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        assertEquals(0, scn.GetPower(luke));
        assertEquals(0, scn.GetForfeit(luke));
    }

    @Test
    public void IAmYourFatherStopsLukeAddingPowerToStarshipHePilotsWhereVaderIs() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var red5 = scn.GetLSCard("red5");
        var father = scn.GetDSCard("father");
        var vader = scn.GetDSCard("vader");
        var dantooine = scn.GetDSCard("dantooine");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, red5, destroyer);
        scn.MoveCardsToLSHand(luke);
        scn.BoardAsPilot(red5, luke);
        scn.AttachCardsTo(luke, father);
        int withLuke = scn.GetPower(red5);
        scn.MoveCardsToDSHand(vader);
        scn.BoardAsPassenger(destroyer, vader);

        assertEquals(withLuke - 3, scn.GetPower(red5));
    }

    @Test
    public void IAmYourFatherDoesNotStopLukeAddingPowerToVehicleHePilots() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var speeder = scn.GetLSCard("speeder");
        var father = scn.GetDSCard("father");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, speeder);
        scn.MoveCardsToLSHand(luke);
        scn.BoardAsPilot(speeder, luke);
        scn.AttachCardsTo(luke, father);
        int withLuke = scn.GetPower(speeder);
        scn.MoveCardsToLocation(site, vader);

        assertEquals(withLuke, scn.GetPower(speeder));
    }
}
