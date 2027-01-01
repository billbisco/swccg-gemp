package com.gempukku.swccgo.cards.set14.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Gian Speeder */
public class Card_14_060_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_60"); // Gian Speeder
                    put("plains", "12_79"); // Naboo: Battle Plains
                    put("courtyard", "12_81"); // Naboo: Theed Palace Courtyard
                    put("luke", "1_19"); // Luke Skywalker
                    put("panaka", "12_2"); // Captain Panaka
                    put("officer1", "14_30"); // Royal Naboo Security Officer
                    put("officer2", "14_30"); // Royal Naboo Security Officer
                    put("officer3", "14_30"); // Royal Naboo Security Officer
                    put("trooper", "1_28"); // Rebel Trooper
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
    public void GianSpeederStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Gian Speeder", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(3, card.getPassengerCapacity());
        assertEquals(CardSubtype.TRANSPORT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.THEED_PALACE);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPEEDER);
        }});
    }

    @Test
    public void GianSpeederMovesAsReactToNabooSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveLocationToTable(scn.GetLSCard("courtyard"));
        scn.MoveCardsToLocation(scn.GetLSCard("plains"), scn.GetLSCard("card"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetLSCard("courtyard"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.EnsureLSForcePile(3);
        scn.DSInitiateBattle(scn.GetLSCard("courtyard"));
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("card"), "react");
        scn.LSChooseCard(scn.GetLSCard("courtyard"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("courtyard"), scn.GetLSCard("card"));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("card")));
    }

    /** Luke drives the speeder in a battle with Royal Naboo Security present and draws a battle destiny of 1. */
    private VirtualTableScenario GetDestiny(int guards) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveCardsToLocation(scn.GetLSCard("plains"), scn.GetLSCard("card"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"));
        scn.BoardAsPilot(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        if (guards > 0) scn.MoveCardsToLocation(scn.GetLSCard("plains"), scn.GetLSCard("panaka"));
        if (guards > 1) scn.MoveCardsToLocation(scn.GetLSCard("plains"), scn.GetLSCard("officer1"));
        if (guards > 2) scn.MoveCardsToLocation(scn.GetLSCard("plains"), scn.GetLSCard("officer2"), scn.GetLSCard("officer3"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetLSCard("plains"));
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(1);
        scn.LSChooseYes();
        scn.PassDestinyDrawResponses();
        return scn;
    }

    @Test
    public void GianSpeederAddsOneToBattleDestinyForEachRoyalNabooSecurityPresent() {
        var scn = GetDestiny(2);
        assertEquals(3, scn.GetLSTotalDestiny());
    }

    @Test
    public void GianSpeederAddsNoMoreThanThreeToBattleDestiny() {
        var scn = GetDestiny(4);
        assertEquals(4, scn.GetLSTotalDestiny());
    }

    @Test
    public void GianSpeederAddsNothingToBattleDestinyWithoutRoyalNabooSecurity() {
        var scn = GetDestiny(0);
        assertEquals(1, scn.GetLSTotalDestiny());
    }
}
