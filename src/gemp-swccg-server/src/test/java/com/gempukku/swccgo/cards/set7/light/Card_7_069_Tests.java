package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

public class Card_7_069_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("flaps", "7_69");
                    put("speeder", "3_69");
                    put("skyhopper", "2_75");
                    put("skiff", "6_88");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("spider", "2_156");
                    put("alter", "1_234");
                    put("trooper", "1_194");
                }},
                10,
                10,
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
    public void ManeuveringFlapsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("flaps").getBlueprint();

        assertEquals("Maneuvering Flaps", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ManeuveringFlapsBoostsYourCombatAndShuttleVehiclesUntilStartOfYourNextTurn() {
        var scn = GetScenario();
        var flaps = scn.GetLSCard("flaps");
        var speeder = scn.GetLSCard("speeder");
        var skyhopper = scn.GetLSCard("skyhopper");
        var skiff = scn.GetLSCard("skiff");
        var spider = scn.GetDSCard("spider");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(flaps);
        scn.MoveCardsToLocation(dsSite, speeder, skyhopper, skiff, spider);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(3, scn.GetPower(speeder), scn.epsilon);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(flaps);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(5, scn.GetPower(speeder), scn.epsilon);
        assertEquals(6, scn.GetForfeit(speeder), scn.epsilon);
        assertEquals(5, scn.GetManeuver(speeder), scn.epsilon);
        assertEquals(0, scn.GetLandspeed(speeder), scn.epsilon);
        assertEquals(3, scn.GetPower(skyhopper), scn.epsilon);
        assertEquals(6, scn.GetForfeit(skyhopper), scn.epsilon);
        assertEquals(6, scn.GetManeuver(skyhopper), scn.epsilon);
        assertEquals(0, scn.GetLandspeed(skyhopper), scn.epsilon);
        assertEquals(3, scn.GetForfeit(skiff), scn.epsilon);
        assertEquals(1, scn.GetPower(spider), scn.epsilon);
        assertEquals(4, scn.GetForfeit(spider), scn.epsilon);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(flaps));

        scn.SkipToDSTurn(Phase.BATTLE);
        assertEquals(5, scn.GetPower(speeder), scn.epsilon);
        scn.SkipToLSTurn();
        assertEquals(3, scn.GetPower(speeder), scn.epsilon);
        assertEquals(4, scn.GetForfeit(speeder), scn.epsilon);
        assertEquals(4, scn.GetManeuver(speeder), scn.epsilon);
        assertTrue(scn.GetLandspeed(speeder) > 0);
    }

    @Test
    public void ManeuveringFlapsDoesNothingUntilUsedAndOnlyInYourControlPhase() {
        var scn = GetScenario();
        var flaps = scn.GetLSCard("flaps");
        var speeder = scn.GetLSCard("speeder");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(flaps);
        scn.MoveCardsToLocation(dsSite, speeder);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(flaps));
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(flaps));
        assertEquals(3, scn.GetPower(speeder), scn.epsilon);
    }

    @Test
    public void ManeuveringFlapsIsImmuneToAlterOnlyWithLukeOrZevOnTable() {
        var scn = GetScenario();
        var flaps = scn.GetLSCard("flaps");
        var luke = scn.GetLSCard("luke");
        var alter = scn.GetDSCard("alter");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(flaps);
        scn.MoveCardsToLocation(dsSite, trooper);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.DSCardPlayAvailable(alter));
        scn.MoveCardsToLocation(dsSite, luke);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
