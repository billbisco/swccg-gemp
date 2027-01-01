package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_086_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("arcona", "2_1");
                    put("rayc", "6_34");
                    put("arcona2", "2_1");
                }},
                new HashMap<>() {{
                    put("fury", "11_86");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("whiphid", "6_134");
                    put("trooper", "1_194");
                    put("obsession", "101_6");
                    put("cantina", "1_290");
                    put("rifle", "1_317");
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
    public void SithFuryStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("fury").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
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

    /** Vader, a Whiphid and a stormtrooper battle Luke, Rayc Ryjerd and an Arcona; another Arcona is elsewhere. */
    private void BattleWithAliens(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var arcona = scn.GetLSCard("arcona");
        var rayc = scn.GetLSCard("rayc");
        var arcona2 = scn.GetLSCard("arcona2");
        var fury = scn.GetDSCard("fury");
        var vader = scn.GetDSCard("vader");
        var whiphid = scn.GetDSCard("whiphid");
        var trooper = scn.GetDSCard("trooper");
        var rifle = scn.GetDSCard("rifle");
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, vader, whiphid, trooper, luke, rayc, arcona);
        scn.MoveCardsToLocation(chasm, arcona2);
        scn.AttachCardsTo(trooper, rifle);
        scn.MoveCardsToDSHand(fury);
        scn.EnsureDSForcePile(3);
    }

    @Test
    public void SithFuryMakesAllNonUniqueAliensPresentLostForYourLightsaber() {
        var scn = GetScenario();
        //test1: both players' non-unique aliens
        //test2: not a unique alien, other characters or an alien elsewhere
        var luke = scn.GetLSCard("luke");
        var arcona = scn.GetLSCard("arcona");
        var rayc = scn.GetLSCard("rayc");
        var arcona2 = scn.GetLSCard("arcona2");
        var fury = scn.GetDSCard("fury");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");
        var whiphid = scn.GetDSCard("whiphid");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        BattleWithAliens(scn);
        scn.AttachCardsTo(vader, saber);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.DSPlayCard(fury);
        scn.PassAllResponsesUntil("lost");
        scn.DSChooseCard(arcona);
        scn.PassAllResponsesUntil("");
        assertInZone(Zone.LOST_PILE, saber, arcona, whiphid); //test1
        assertAtLocation(site, vader, trooper, luke, rayc);
        assertAtLocation(chasm, arcona2); //test2
        assertInZone(Zone.USED_PILE, fury);
    }

    @Test
    public void SithFuryCannotBePlayedWithoutYourLightsaberInBattle() {
        var scn = GetScenario();
        //test1: an Imperial Blaster is no lightsaber
        var fury = scn.GetDSCard("fury");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        BattleWithAliens(scn);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertFalse(scn.DSCardPlayAvailable(fury)); //test1
    }

    @Test
    public void SithFuryCannotBePlayedWithoutNonUniqueAliensInBattle() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var rayc = scn.GetLSCard("rayc");
        var fury = scn.GetDSCard("fury");
        var vader = scn.GetDSCard("vader");
        var saber = scn.GetDSCard("saber");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, vader, luke, rayc);
        scn.AttachCardsTo(vader, saber);
        scn.MoveCardsToDSHand(fury);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        assertFalse(scn.DSCardPlayAvailable(fury));
    }

    /** Vader's Obsession: Vader (power 6) duels Luke (power 3). Every destiny of a player has the same value, and Dark Side plays the card. */
    private void DuelWithFury(VirtualTableScenario scn, int darkDestiny, int lightDestiny) {
        var luke = scn.GetLSCard("luke");
        var fury = scn.GetDSCard("fury");
        var vader = scn.GetDSCard("vader");
        var obsession = scn.GetDSCard("obsession");
        var cantina = scn.GetDSCard("cantina");
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(cantina, vader);
        scn.MoveCardsToLocation(site, luke);
        scn.MoveCardsToDSHand(obsession, fury);
        scn.SkipToPhase(Phase.MOVE);
        scn.EnsureDSForcePile(3);
        for (int i = 0; i < 4; i++)
        scn.PrepareDSDestiny(darkDestiny);
        for (int i = 0; i < 5; i++)
        scn.PrepareLSDestiny(lightDestiny);
        scn.DSMoveCard(vader, site);
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(obsession)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(obsession);
        scn.DSChooseCard(luke);
        scn.DSChooseCard(vader);
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(fury)); i++)
        scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(fury);
        scn.PassResponses("Playing");
    }

    /** Dark Side loses exactly this much Force until the duel is over. */
    private void DSLosesForce(VirtualTableScenario scn, int amount) {
        for (int i = 0; i < amount; i++) {
            scn.PassAllResponsesUntil("Force to lose");
            scn.DSPayForceLossFromReserveDeck();
        }
        scn.PassAllResponsesUntil("Choose Move action");
    }

    /** Light Side loses exactly this much Force until the duel is over. */
    private void LSLosesForce(VirtualTableScenario scn, int amount) {
        for (int i = 0; i < amount; i++) {
            scn.PassAllResponsesUntil("Force to lose");
            scn.LSPayForceLossFromReserveDeck();
        }
        scn.PassAllResponsesUntil("Choose Move action");
    }

    @Test
    public void SithFuryOpponentWithLowerTotalLosesSixForceForLosingDuel() {
        var scn = GetScenario();
        //test1: 0 + 0 + 0 against 1 + 1, and Luke loses the duel 3 against 8: 5 Force for Vader's Obsession and 6 more
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        DuelWithFury(scn, 1, 0);
        LSLosesForce(scn, 5 + 6); //test1
        assertInZone(Zone.LOST_PILE, luke);
    }

    @Test
    public void SithFuryYouLoseSixForceForLosingDuelWithLowerTotal() {
        var scn = GetScenario();
        //test1: 0 + 0 against 3 + 3 + 3, and Vader loses the duel 6 against 9: 3 Force and 6 more
        var fury = scn.GetDSCard("fury");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        DuelWithFury(scn, 0, 3);
        DSLosesForce(scn, 3 + 6); //test1
        assertInZone(Zone.LOST_PILE, vader, fury);
    }

    @Test
    public void SithFuryNobodyLosesForceWhenPlayerWithLowerTotalWinsDuel() {
        var scn = GetScenario();
        //test1: 0 + 0 against 1 + 1 + 1, but Vader wins the duel 6 against 5: only 1 Force for that

        scn.StartGame();
        DuelWithFury(scn, 0, 1);
        LSLosesForce(scn, 1); //test1
    }

    @Test
    public void SithFuryNobodyLosesForceWhenTotalsAreEqual() {
        var scn = GetScenario();
        //test1: 0 against 0; Vader wins the duel 6 against 3

        scn.StartGame();
        DuelWithFury(scn, 0, 0);
        LSLosesForce(scn, 3); //test1
    }
}
