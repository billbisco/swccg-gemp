package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_110_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("panno", "9_27");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("jquille", "6_110");
                    put("whiphid", "6_134");
                    put("perimeter", "3_144");
                    put("chamber", "6_162");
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
    public void JQuilleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("jquille").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    @Test
    public void JQuillePowerPlusTwoOnHoth() {
        var scn = GetScenario();
        var jquille = scn.GetDSCard("jquille");
        var perimeter = scn.GetDSCard("perimeter");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(site, jquille);
        assertEquals(4, scn.GetPower(jquille));
        scn.MoveCardsToLocation(perimeter, jquille);
        assertEquals(6, scn.GetPower(jquille));
    }

    @Test
    public void JQuilleMakesYourOtherWhiphidsForfeitPlusTwoWhileAtAudienceChamber() {
        var scn = GetScenario();
        //test1: not while he is elsewhere
        //test2: everywhere on table; not himself or a stormtrooper
        var jquille = scn.GetDSCard("jquille");
        var whiphid = scn.GetDSCard("whiphid");
        var chamber = scn.GetDSCard("chamber");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chasm, whiphid, stormtrooper);
        scn.MoveCardsToLocation(site, jquille);
        assertEquals(1, scn.GetForfeit(whiphid)); //test1
        scn.MoveCardsToLocation(chamber, jquille);
        assertEquals(3, scn.GetForfeit(whiphid)); //test2
        assertEquals(3, scn.GetForfeit(jquille));
        assertEquals(2, scn.GetForfeit(stormtrooper));
    }

    /** Dark Side starts a battle: J'Quille against Major Panno (ability 2), a Rebel trooper and Luke (4). */
    private void BattleStarts(VirtualTableScenario scn) {
        var panno = scn.GetLSCard("panno");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var jquille = scn.GetDSCard("jquille");
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, jquille, panno, trooper, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSExpectDecision("ptional responses");
    }

    @Test
    public void JQuilleExcludesOneOpponentsCharacterOfAbilityLessThanThreeFromBattle() {
        var scn = GetScenario();
        var panno = scn.GetLSCard("panno");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var jquille = scn.GetDSCard("jquille");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        BattleStarts(scn);
        scn.DSUseCardAction(jquille);
        assertTrue(scn.DSHasCardChoicesAvailable(panno, trooper));
        assertFalse(scn.DSHasCardChoiceAvailable(luke));
        scn.DSChooseCard(panno);
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(panno));
        assertTrue(scn.IsParticipatingInBattle(trooper, luke, jquille));
        assertAtLocation(site, panno);
    }

    @Test
    public void JQuilleMayExcludeNobody() {
        var scn = GetScenario();
        var panno = scn.GetLSCard("panno");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetLSCard("trooper");
        var jquille = scn.GetDSCard("jquille");

        scn.StartGame();
        BattleStarts(scn);
        scn.DSPass();
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(panno, trooper, luke, jquille));
    }

    @Test
    public void JQuilleExcludesNobodyFromBattleHeIsNotIn() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var jquille = scn.GetDSCard("jquille");
        var stormtrooper = scn.GetDSCard("stormtrooper");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, jquille);
        scn.MoveCardsToLocation(site, stormtrooper, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        scn.LSPass();
        scn.DSExpectDecision("ptional responses");
        assertFalse(scn.DSCardActionAvailable(jquille));
    }
}
