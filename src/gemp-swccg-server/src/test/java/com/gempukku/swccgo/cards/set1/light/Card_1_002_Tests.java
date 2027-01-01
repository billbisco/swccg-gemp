package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Beru Lars */
public class Card_1_002_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_2"); // Beru Lars
                    put("owen", "1_22"); // Owen Lars
                    put("hydroponics", "1_37"); // Hydroponics Station
                    put("luke", "1_19"); // Luke Skywalker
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
    public void BeruLarsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Beru Lars", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void BeruLarsForfeitPlusTwoAtSameSiteAsOwenLarsOrHydroponicsStation() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("owen"));
        assertEquals(3 + 2, scn.GetForfeit(scn.GetLSCard("card")));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("owen"));
        assertEquals(3, scn.GetForfeit(scn.GetLSCard("card")));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("hydroponics"));
        assertEquals(3 + 2, scn.GetForfeit(scn.GetLSCard("card")));
    }

    private VirtualTableScenario GetLostInBattleDuring(String player) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard("vader"));
        scn.EnsureLSForcePile(4);
        scn.StartBattleAndSkipToWeaponsSegment(player, scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("card"));
        scn.PassAllResponses();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(Zone.LOST_PILE, scn.GetLSCard("card").getZone());
        return scn;
    }

    @Test
    public void BeruLarsMakesLukePowerPlusThreeUntilEndOfYourNextTurnIfLostDuringOpponentsTurn() {
        var scn = GetLostInBattleDuring(VirtualTableScenario.DS);
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("luke")));
        scn.SkipToLSTurn(Phase.DRAW);
        assertEquals(3 + 3, scn.GetPower(scn.GetLSCard("luke")));
        scn.SkipToDSTurn();
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
    }

    @Test
    public void BeruLarsDoesNotAffectLukeIfLostDuringYourTurn() {
        var scn = GetLostInBattleDuring(VirtualTableScenario.LS);
        assertEquals(3, scn.GetPower(scn.GetLSCard("luke")));
    }
}
