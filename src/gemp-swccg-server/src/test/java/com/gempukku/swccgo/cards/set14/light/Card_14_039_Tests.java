package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_14_039_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wesa", "14_39");
                    put("warrior1", "12_7");
                    put("warrior2", "12_7");
                    put("luke", "1_19");
                    put("jawa", "1_12");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void WesaReadyToDoOurSaPartStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wesa").getBlueprint();

        assertEquals("Wesa Ready To Do Our-sa Part", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Light Side loses the character at Marketplace in battle damage. Is the Effect's response offered? */
    private boolean Lose(VirtualTableScenario scn, PhysicalCardImpl character) {
        var wesa = scn.GetLSCard("wesa");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(wesa);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), character, vader);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.LSChooseCard(character);
        return Offered(scn, VirtualTableScenario.LS, wesa);
    }

    @Test
    public void WesaReadyToDoOurSaPartYourGunganJustLostFromSiteMayBePlacedHere() {
        var scn = GetScenario();
        var wesa = scn.GetLSCard("wesa");
        var warrior1 = scn.GetLSCard("warrior1");

        assertTrue(Lose(scn, scn.GetLSCard("warrior1")));
        scn.LSUseCardAction(wesa);
        scn.PassAllResponses();
        assertTrue(scn.IsStackedOn(wesa, warrior1));
    }

    @Test
    public void WesaReadyToDoOurSaPartDoesNotTakeAnotherAlien() {
        var scn = GetScenario();
        assertFalse(Lose(scn, scn.GetLSCard("jawa")));
    }

    @Test
    public void WesaReadyToDoOurSaPartPlacesGunganHereOutOfPlayToAddFourToTotalPowerOncePerBattle() {
        var scn = GetScenario();
        var wesa = scn.GetLSCard("wesa");
        var warrior1 = scn.GetLSCard("warrior1");
        var warrior2 = scn.GetLSCard("warrior2");
        var luke = scn.GetLSCard("luke");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        //test1: only during battle
        //test2: 4 power more
        //test3: once per battle
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(wesa);
        scn.StackCardsOn(wesa, warrior1, warrior2);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, stormtrooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(wesa)); //test1
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        int power = scn.GetLSTotalPower();
        scn.LSUseCardAction(wesa, "Place Gungan out of play");
        scn.LSChooseCard(warrior1);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, warrior1);
        assertEquals(power + 4, scn.GetLSTotalPower()); //test2
        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(wesa)); //test3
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
