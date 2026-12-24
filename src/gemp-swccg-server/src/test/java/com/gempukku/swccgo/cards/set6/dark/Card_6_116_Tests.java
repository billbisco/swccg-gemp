package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_116_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("leia", "1_17");
                    put("panno", "9_27");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("nizuc", "6_116");
                    put("mus1", "2_105");
                    put("mus2", "7_208");
                    put("stormtrooper", "1_194");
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
    public void NizucBekStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("nizuc").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GUARD);
        }});
    }

    @Test
    public void NizucBekPowerPlusThreeWhenPresentWithYourMusician() {
        var scn = GetScenario();
        //test1: 2 alone or with your other characters
        //test2: 5 with your musician, not more with two
        //test3: not with your musician elsewhere
        var nizuc = scn.GetDSCard("nizuc");
        var mus1 = scn.GetDSCard("mus1");
        var mus2 = scn.GetDSCard("mus2");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, nizuc, stormtrooper);
        assertEquals(2, scn.GetPower(nizuc)); //test1
        scn.MoveCardsToLocation(chasm, mus1);
        assertEquals(2, scn.GetPower(nizuc)); //test3
        scn.MoveCardsToLocation(site, mus1, mus2);
        assertEquals(5, scn.GetPower(nizuc)); //test2
    }

    /** Dark Side starts a battle at the Marketplace, next to the Cantina, with Nizuc, two musicians, a trooper (ability 1), Panno (2) and Leia (3). */
    private void BattleStartsAtMarketplace(VirtualTableScenario scn) {
        var trooper = scn.GetLSCard("trooper");
        var leia = scn.GetLSCard("leia");
        var panno = scn.GetLSCard("panno");
        var cantina = scn.GetLSCard("cantina");
        var nizuc = scn.GetDSCard("nizuc");
        var mus1 = scn.GetDSCard("mus1");
        var mus2 = scn.GetDSCard("mus2");
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(site, nizuc, mus1, mus2, trooper, panno, leia);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSExpectDecision("ptional responses");
    }

    @Test
    public void NizucBekCausesOpponentsCharacterOfAbilityLessThanNumberOfMusiciansToMoveAwayForFree() {
        var scn = GetScenario();
        //test1: only the trooper, with ability 1 against two musicians
        var trooper = scn.GetLSCard("trooper");
        var leia = scn.GetLSCard("leia");
        var panno = scn.GetLSCard("panno");
        var cantina = scn.GetLSCard("cantina");
        var nizuc = scn.GetDSCard("nizuc");

        scn.StartGame();
        BattleStartsAtMarketplace(scn);
        int force = scn.GetLSForcePileCount();
        scn.DSUseCardAction(nizuc);
        assertTrue(scn.DSHasCardChoiceAvailable(trooper));
        assertTrue(scn.DSHasCardChoicesNotAvailable(panno, leia)); //test1
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        scn.LSExpectDecision("move away?");
        scn.LSChooseYes();
        scn.PassAllResponses();
        assertAtLocation(cantina, trooper);
        assertEquals(force, scn.GetLSForcePileCount());
        assertFalse(scn.IsParticipatingInBattle(trooper));
    }

    @Test
    public void NizucBekCharacterIsLostIfOpponentDoesNotMoveIt() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var nizuc = scn.GetDSCard("nizuc");

        scn.StartGame();
        BattleStartsAtMarketplace(scn);
        scn.DSUseCardAction(nizuc);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        scn.LSChooseNo();
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, trooper);
    }

    @Test
    public void NizucBekMayLeaveOpponentsCharactersAlone() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var leia = scn.GetLSCard("leia");
        var panno = scn.GetLSCard("panno");

        scn.StartGame();
        BattleStartsAtMarketplace(scn);
        scn.DSPass();
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(trooper, panno, leia));
    }

    @Test
    public void NizucBekMayBeUsedInBattleOpponentInitiates() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var cantina = scn.GetLSCard("cantina");
        var nizuc = scn.GetDSCard("nizuc");
        var mus1 = scn.GetDSCard("mus1");
        var mus2 = scn.GetDSCard("mus2");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(site, nizuc, mus1, mus2, trooper);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.DSUseCardAction(nizuc);
        scn.DSChooseCard(trooper);
    }

    @Test
    public void NizucBekCannotMoveCharacterOfAbilityOneWithOnlyOneMusician() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var cantina = scn.GetLSCard("cantina");
        var nizuc = scn.GetDSCard("nizuc");
        var mus1 = scn.GetDSCard("mus1");
        var mus2 = scn.GetDSCard("mus2");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(cantina);
        scn.MoveCardsToLocation(chasm, mus2);
        scn.MoveCardsToLocation(site, nizuc, mus1, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSExpectDecision("ptional responses");
        assertFalse(scn.DSCardActionAvailable(nizuc));
    }
}
