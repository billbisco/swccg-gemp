package com.gempukku.swccgo.cards.set5.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Somersault */
public class Card_5_070_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "5_70"); // Somersault
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SomersaultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Somersault", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Light Side, with 4 Force, has initiated battle against Vader and battle destiny is about to be drawn. */
    private VirtualTableScenario GetBattle(boolean withTrooper) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        if (withTrooper) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureLSForcePile(4);
        scn.PassWeaponsSegmentActions();
        scn.DSPass();
        return scn;
    }

    @Test
    public void SomersaultSwitchesTotalPowerWhenOpponentHasLessThanDouble() {
        var scn = GetBattle(true);
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "Switch total power");
        scn.PassAllResponsesUntil("battle destiny?");
        assertEquals(force - 4, scn.GetLSForcePileCount());
        assertEquals(6, scn.GetLSTotalPower());
        assertEquals(4, scn.GetDSTotalPower());
    }

    @Test
    public void SomersaultMayNotSwitchTotalPowerWhenOpponentHasExactlyDouble() {
        var scn = GetBattle(false);
        assertFalse(scn.ActionAvailable(scn.GetDecidingPlayer(), scn.GetLSCard("card"), "Switch total power"));
    }

    @Test
    public void SomersaultSwitchesBattleDestinyNumbersForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("obiwan"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.EnsureLSForcePile(1);
        scn.DrainLSForcePileTo(1);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(1);
        scn.PrepareDSDestiny(5);
        scn.LSChooseYes();
        scn.PassAllResponses();
        scn.DSChooseYes();
        scn.PassDestinyDrawResponses();
        scn.PassResponses("BATTLE_DESTINY_DRAWS_COMPLETE_FOR_PLAYER");
        scn.DSPass();
        int light = scn.GetLSTotalDestiny();
        int dark = scn.GetDSTotalDestiny();
        scn.LSPlayCard(scn.GetLSCard("card"), "Switch battle destiny numbers");
        scn.PassAllResponses();
        assertEquals(dark, scn.GetLSTotalDestiny());
        assertEquals(light, scn.GetDSTotalDestiny());
    }
}
