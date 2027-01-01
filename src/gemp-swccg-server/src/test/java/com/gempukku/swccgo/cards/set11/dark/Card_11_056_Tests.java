package com.gempukku.swccgo.cards.set11.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_11_056_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("permanent", "108_4");
                }},
                new HashMap<>() {{
                    put("gamall", "11_56");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("tie", "1_305");
                    put("dantooine", "1_282");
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
    public void GamallWironiccStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("gamall").getBlueprint();

        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.TATOOINE, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.TATOOINE);
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void GamallWironiccAddsOneToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var gamall = scn.GetDSCard("gamall");
        var tie = scn.GetDSCard("tie");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, tie);
        scn.BoardAsPilot(tie, gamall);
        assertEquals(1 + 1, scn.GetPower(tie));
    }

    @Test
    public void GamallWironiccPowerMinusTwoWhileOnTatooine() {
        var scn = GetScenario();
        var gamall = scn.GetDSCard("gamall");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, gamall);
        assertEquals(4, scn.GetPower(gamall));
        scn.MoveCardsToLocation(site, gamall);
        assertEquals(2, scn.GetPower(gamall));
    }

    /** Luke uses his blaster in a battle Light Side starts at the Marketplace; stops at the choice of target. */
    private void LukeTargetsInBattle(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var site = scn.GetDSStartingLocation();
        scn.AttachCardsTo(luke, blaster);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSUseCardAction(blaster);
    }

    @Test
    public void GamallWironiccKeepsOpponentsWeaponsFromTargetingYourOtherCharactersPresentInBattle() {
        var scn = GetScenario();
        //test1: only Gamall himself may be targeted
        var luke = scn.GetLSCard("luke");
        var gamall = scn.GetDSCard("gamall");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, gamall, trooper, vader);
        LukeTargetsInBattle(scn);
        assertTrue(scn.LSHasCardChoiceAvailable(gamall));
        assertTrue(scn.LSHasCardChoicesNotAvailable(trooper, vader)); //test1
    }

    @Test
    public void GamallWironiccDoesNotProtectYourCharactersInABattleHeIsNotIn() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var gamall = scn.GetDSCard("gamall");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var chasm = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(chasm, gamall);
        scn.MoveCardsToLocation(site, luke, trooper, vader);
        LukeTargetsInBattle(scn);
        assertTrue(scn.LSHasCardChoicesAvailable(trooper, vader));
    }

    @Test
    public void GamallWironiccKeepsOpponentsPermanentWeaponsFromTargetingYourOtherCharactersPresentInBattle() {
        var scn = GetScenario();
        var permanent = scn.GetLSCard("permanent");
        var gamall = scn.GetDSCard("gamall");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, permanent, gamall, trooper, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSUseCardAction(permanent);
        assertTrue(scn.LSHasCardChoiceAvailable(gamall));
        assertTrue(scn.LSHasCardChoicesNotAvailable(trooper, vader));
    }

    @Test
    public void GamallWironiccIsPlacedInUsedPileWhenHit() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var gamall = scn.GetDSCard("gamall");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, luke, gamall);
        LukeTargetsInBattle(scn);
        scn.PrepareLSDestiny(7);
        scn.LSChooseCard(gamall);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, gamall);
    }
}
