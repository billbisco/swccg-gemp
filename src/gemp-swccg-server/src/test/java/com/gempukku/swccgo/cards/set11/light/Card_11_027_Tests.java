package com.gempukku.swccgo.cards.set11.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_027_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("focus", "11_27");
                    put("luke", "1_19");
                    put("saber", "1_155");
                    put("quigon", "11_11");
                    put("lsalien", "7_33");
                }},
                new HashMap<>() {{
                    put("merc", "7_207");
                    put("aurra", "11_52");
                    put("trooper", "1_194");
                    put("maul", "11_54");
                    put("djas", "1_171");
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
    public void AJedisFocusStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("focus").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    /** Dark Side starts a battle at the Marketplace; stops when Light Side may respond. */
    private void DSStartsBattle(VirtualTableScenario scn) {
        var focus = scn.GetLSCard("focus");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLSHand(focus);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSExpectDecision("ptional responses");
    }

    @Test
    public void AJedisFocusMakesOpponentsAliensInBattlePowerMinusOneOrTwoForRemainderOfTurn() {
        var scn = GetScenario();
        //test1: Djas Puhr -1, the non-unique Swoop Mercenary -2
        //test2: not other characters, not your own alien, not an alien elsewhere
        //test3: still after the battle, not next turn
        var focus = scn.GetLSCard("focus");
        var luke = scn.GetLSCard("luke");
        var saber = scn.GetLSCard("saber");
        var lsalien = scn.GetLSCard("lsalien");
        var merc = scn.GetDSCard("merc");
        var aurra = scn.GetDSCard("aurra");
        var trooper = scn.GetDSCard("trooper");
        var djas = scn.GetDSCard("djas");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.AttachCardsTo(luke, saber);
        scn.MoveCardsToLocation(site, luke, lsalien, merc, djas, trooper);
        scn.MoveCardsToLocation(chasm, aurra);
        int djasPower = scn.GetPower(djas);
        int aurraPower = scn.GetPower(aurra);
        DSStartsBattle(scn);
        scn.LSPlayUsedInterrupt(focus);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, focus);
        assertEquals(djasPower - 1, scn.GetPower(djas)); //test1
        assertEquals(2 - 2, scn.GetPower(merc));
        assertEquals(1, scn.GetPower(trooper)); //test2
        assertEquals(1, scn.GetPower(lsalien));
        assertEquals(aurraPower, scn.GetPower(aurra));
        scn.SkipToDamageSegment(false);
        scn.DSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertAtLocation(site, djas);
        assertEquals(djasPower - 1, scn.GetPower(djas)); //test3
        scn.SkipToPhase(Phase.DRAW);
        for (int i = 0; i < 6 && !scn.AwaitingLSActivatePhaseActions(); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.AwaitingLSActivatePhaseActions());
        assertEquals(djasPower, scn.GetPower(djas));
    }

    @Test
    public void AJedisFocusCannotReducePowerWithoutYourCharacterWithALightsaberInBattle() {
        var scn = GetScenario();
        var focus = scn.GetLSCard("focus");
        var luke = scn.GetLSCard("luke");
        var merc = scn.GetDSCard("merc");
        var djas = scn.GetDSCard("djas");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, merc, djas);
        DSStartsBattle(scn);
        assertFalse(scn.LSCardPlayAvailable(focus));
    }

    /** Maul (power 7) duels Qui-Gon (power 7 with Maul) with every duel destiny 1, but Dark Side has a 4 first. */
    private void MaulDuelsQuiGon(VirtualTableScenario scn, PhysicalCardImpl topOfLostPile) {
        var focus = scn.GetLSCard("focus");
        var quigon = scn.GetLSCard("quigon");
        var maul = scn.GetDSCard("maul");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, maul, quigon);
        scn.MoveCardsToLSHand(focus);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(maul);
        scn.DSChooseCard(quigon);
        scn.PassAllResponsesUntil("Force to lose");
        scn.DSPayForceLossFromReserveDeck();
        scn.MoveCardsToTopOfLSLostPile(topOfLostPile);
        scn.PrepareDSDestiny(1);
        scn.PrepareDSDestiny(4);
        scn.PrepareLSDestiny(1);
        scn.PrepareLSDestiny(1);
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(focus)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
    }

    @Test
    public void AJedisFocusAddsDestinyNumberOfTopCardOfYourLostPileToYourDuelTotal() {
        var scn = GetScenario();
        //test1: 7 + 2 + 4 beats 7 + 5
        var focus = scn.GetLSCard("focus");
        var quigon = scn.GetLSCard("quigon");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        MaulDuelsQuiGon(scn, scn.GetLSDestiny(4));
        scn.LSPlayLostInterrupt(focus);
        scn.PassAllResponsesUntil("Choose Control action");
        assertAtLocation(site, quigon);
        assertInZone(Zone.LOST_PILE, maul, focus);
    }

    @Test
    public void AJedisFocusAddsOnlyTheDestinyNumberOfTheTopCard() {
        var scn = GetScenario();
        //test1: 7 + 2 + 3 only ties with 7 + 5, so nobody is lost
        var focus = scn.GetLSCard("focus");
        var quigon = scn.GetLSCard("quigon");
        var maul = scn.GetDSCard("maul");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        MaulDuelsQuiGon(scn, scn.GetLSDestiny(3));
        scn.LSPlayLostInterrupt(focus);
        scn.PassAllResponsesUntil("Choose Control action");
        assertAtLocation(site, quigon, maul);
    }

    @Test
    public void AJedisFocusDeclinedLeavesDuelTotalAlone() {
        var scn = GetScenario();
        var quigon = scn.GetLSCard("quigon");

        scn.StartGame();
        MaulDuelsQuiGon(scn, scn.GetLSDestiny(4));
        scn.PassAllResponsesUntil("Choose Control action");
        assertInZone(Zone.LOST_PILE, quigon);
    }
}
