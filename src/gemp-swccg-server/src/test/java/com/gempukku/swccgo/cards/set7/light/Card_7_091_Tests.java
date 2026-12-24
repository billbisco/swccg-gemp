package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_091_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("heroes", "7_91");
                    put("luke", "1_19");
                    put("han", "1_11");
                    put("chewie", "2_3");
                    put("red5", "2_71");
                    put("falcon", "1_143");
                    put("pilot", "1_27");
                    put("pilot2", "1_27");
                    put("tatooine", "1_127");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
                    put("vsd", "2_155");
                    put("vsd2", "2_155");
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
    public void HeroesOfYavinStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("heroes").getBlueprint();

        assertEquals("Heroes Of Yavin", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Battle at Marketplace against Vader (adds 1 to his battle destiny); Dark Side draws 5, Light Side none. Is the Interrupt offered? */
    private boolean OfferedInBattle(VirtualTableScenario scn, String third) {
        var heroes = scn.GetLSCard("heroes");
        var luke = scn.GetLSCard("luke");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, han, scn.GetLSCard(third), vader);
        scn.MoveCardsToLSHand(heroes);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(3);
        scn.PrepareDSDestiny(5);
        scn.SkipToPowerSegment();
        scn.PassAllResponsesUntil("battle destiny?");
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("battle destiny?");
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        return Offered(scn, VirtualTableScenario.LS, heroes);
    }

    @Test
    public void HeroesOfYavinSubtractsDestinyFromOpponentsAttritionAndTotalPowerWithLukeChewieAndHan() {
        var scn = GetScenario();
        var heroes = scn.GetLSCard("heroes");
        //test1: attrition 6 - 3
        //test2: total power 6 + 6 - 3 against 13
        assertTrue(OfferedInBattle(scn, "chewie"));
        scn.LSPlayCard(heroes);
        scn.PassAllResponses();
        assertEquals(3, scn.GetUnpaidLSAttrition()); //test1
        assertEquals(13 - (6 + 6 - 3), scn.GetUnpaidDSBattleDamage()); //test2
    }

    @Test
    public void HeroesOfYavinIsNotPlayableWithoutChewie() {
        var scn = GetScenario();
        assertFalse(OfferedInBattle(scn, "trooper"));
    }

    /** Battle at Tatooine with Red 5 and the other starship. */
    private void SpaceBattle(VirtualTableScenario scn, boolean withFalcon) {
        var heroes = scn.GetLSCard("heroes");
        var red5 = scn.GetLSCard("red5");
        var falcon = scn.GetLSCard("falcon");
        var pilot = scn.GetLSCard("pilot");
        var pilot2 = scn.GetLSCard("pilot2");
        var tatooine = scn.GetLSCard("tatooine");
        var vsd = scn.GetDSCard("vsd");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, red5, vsd);
        scn.BoardAsPilot(red5, pilot);
        if (withFalcon) {
            scn.MoveCardsToLocation(tatooine, falcon);
            scn.BoardAsPilot(falcon, pilot2);
        }
        scn.MoveCardsToLSHand(heroes);
        scn.LSStartBattleAndSkipToWeaponsSegment(tatooine);
    }

    @Test
    public void HeroesOfYavinAddsOneBattleDestinyWithRed5AndFalcon() {
        var scn = GetScenario();
        var heroes = scn.GetLSCard("heroes");

        SpaceBattle(scn, true);
        int destinies = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(heroes);
        scn.PassAllResponses();
        assertEquals(destinies + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void HeroesOfYavinAddsNoBattleDestinyWithoutFalcon() {
        var scn = GetScenario();
        var heroes = scn.GetLSCard("heroes");

        SpaceBattle(scn, false);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(heroes));
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
