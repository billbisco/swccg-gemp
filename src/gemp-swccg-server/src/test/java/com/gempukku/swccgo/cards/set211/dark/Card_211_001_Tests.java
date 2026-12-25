package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_211_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                    put("xwing", "1_146");
                    put("cannon", "7_162");
                    put("mosEisley", "1_133");
                }},
                new HashMap<>() {{
                    put("thrawn", "211_1");
                    put("slave", "201_40");
                    put("tatooine", "1_289");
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
    public void MitthrawnuruodoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("thrawn").getBlueprint();

        assertEquals("Mitth'raw'nuruodo", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_11);
            add(Icon.ALIEN);
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.COMMANDER);
        }});
    }

    @Test
    public void MitthrawnuruodoMakesOpponentLoseOneForceTheNextTimeTheyMoveToTheTargetedLocation() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        var mosEisley = scn.GetLSCard("mosEisley");
        var thrawn = scn.GetDSCard("thrawn");
        var slave = scn.GetDSCard("slave");
        var tatooine = scn.GetDSCard("tatooine");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToLocation(tatooine, slave);
        scn.BoardAsPilot(slave, thrawn);
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.LSActivateForceCheat(2);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.DSUseCardAction(thrawn, "Target a location");
        scn.DSChooseCard(mosEisley);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.MOVE);
        scn.LSMoveCard(trooper, mosEisley);
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount());
    }

    private VirtualTableScenario FireAtSlaveI() {
        var scn = GetScenario();
        var slave = scn.GetDSCard("slave");
        var tatooine = scn.GetDSCard("tatooine");
        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveCardsToLocation(tatooine, slave, scn.GetLSCard("xwing"));
        scn.BoardAsPilot(slave, scn.GetDSCard("thrawn"));
        //3 printed, 3 from Thrawn and 1 for the X-wing here
        assertEquals(7, scn.GetPower(slave));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("cannon"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(tatooine);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("cannon"), "Fire");
        scn.LSChooseCard(slave);
        scn.LSDecided(0);
        return scn;
    }

    @Test
    public void MitthrawnuruodoMayLoseOneForceToCancelWeaponDestinyTargetingHisStarship() {
        var scn = FireAtSlaveI();
        scn.PassResponses("Use 0 Force");
        scn.PassResponses("Fire");
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSUseCardAction(scn.GetDSCard("thrawn"), "Cancel weapon destiny");
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("slave").isHit());
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void MitthrawnuruodoCancelingWeaponDestinyIsOptional() {
        var scn = FireAtSlaveI();
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("slave").isHit());
    }
}
