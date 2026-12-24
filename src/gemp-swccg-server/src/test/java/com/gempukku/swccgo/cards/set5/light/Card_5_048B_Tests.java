package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Gambler's Luck call sites pass choose-Y into canDrawDestinyAndChoose.
 * Real-path max-destinies scenarios are covered in Card_14_116_Tests.
 */
public class Card_5_048B_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luck", "5_048");
                    put("han", "1_11");
                    put("lando", "5_5");
                    put("rebel", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                }},
                40, 40,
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
    public void GamblersLuckStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luck").getBlueprint();
        assertEquals("Gambler's Luck", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    private void startBattle(VirtualTableScenario scn, boolean darkInitiates, PhysicalCardImpl... defenders) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("luck"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(site, defenders);
        if (darkInitiates) scn.SkipToPhase(Phase.BATTLE); else scn.SkipToLSTurn(Phase.BATTLE);
        if (darkInitiates) scn.DSInitiateBattle(site); else scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        if (darkInitiates) scn.DSPass();
    }


    @Test
    public void GamblersLuckAddsOneBattleDestinyDrawTwoChooseOneForAGamblerDefendingAlone() {
        var scn = GetScenario();
        var luck = scn.GetLSCard("luck");
        var han = scn.GetLSCard("han");
        startBattle(scn, true, han);
        scn.LSPlayCard(luck, "Add one battle destiny");
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, luck);
        assertEquals(1, scn.GetLSBattleDestinyCount()); //ability 3 alone draws none
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(2);
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        scn.LSUseCardAction(luck, "Draw two and choose one");
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetDestinyCardToPrepare(scn.LS, 5));
        scn.PassAllResponses();
        assertEquals(5, scn.GetLSTotalDestiny());
    }

    @Test
    public void GamblersLuckAddsTwoBattleDestinyForLandoDefendingAlone() {
        var scn = GetScenario();
        var luck = scn.GetLSCard("luck");
        var lando = scn.GetLSCard("lando");
        startBattle(scn, true, lando);
        scn.LSPlayCard(luck, "Add two battle destiny");
        scn.PassAllResponses();
        assertEquals(2, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void GamblersLuckCannotBePlayedWhenTheGamblerIsNotAlone() {
        var scn = GetScenario();
        var luck = scn.GetLSCard("luck");
        var han = scn.GetLSCard("han");
        var rebel = scn.GetLSCard("rebel");
        startBattle(scn, true, han, rebel);
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.LSAnyActionsAvailable());
    }

    @Test
    public void GamblersLuckCannotBePlayedForSomeoneWhoIsNotAGambler() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        startBattle(scn, true, luke);
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.LSAnyActionsAvailable());
    }

    @Test
    public void GamblersLuckCannotBePlayedWhenYouInitiatedTheBattle() {
        var scn = GetScenario();
        var luck = scn.GetLSCard("luck");
        var han = scn.GetLSCard("han");
        startBattle(scn, false, han);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardPlayAvailable(luck));
    }
}
