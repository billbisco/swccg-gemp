package com.gempukku.swccgo.cards.set10.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Houjix & Out Of Nowhere */
public class Card_10_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "10_8"); // Houjix & Out Of Nowhere
                    put("xwing", "1_146"); // X-wing
                    put("ywing", "1_147"); // Y-wing
                    put("trooper", "1_28"); // Rebel Trooper
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("vader", "1_168"); // Darth Vader
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HoujixOutOfNowhereStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Houjix & Out Of Nowhere", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.REFLECTIONS_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Opponent (or Light Side) initiates battle at Dantooine against the given starfighter; stops where the action is offered. */
    private VirtualTableScenario GetSystemBattle(String starfighter, boolean dsInitiates) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(starfighter), scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.LSActivateForceCheat(2);
        if (dsInitiates) scn.SkipToPhase(Phase.BATTLE);
        else scn.SkipToLSTurn(Phase.BATTLE);
        if (dsInitiates) scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        else scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 20 && scn.GetCurrentDecision().getText().contains("esponses") && !IsOffered(scn); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    private boolean IsOffered(VirtualTableScenario scn) {
        return scn.LSDecisionAvailable("esponses") && scn.LSCardPlayAvailable(scn.GetLSCard("card"));
    }
    @Test
    public void HoujixOutOfNowhereUsedAddsOneBattleDestinyForOneForceWhenOpponentInitiatesBattleWhereYouHaveManeuverMoreThanThree() {
        var scn = GetSystemBattle("xwing", true);
        int force = scn.GetLSForcePileCount();
        int draws = scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false);
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }
    @Test
    public void HoujixOutOfNowhereUsedMayNotBePlayedWithManeuverOfOnlyThreeOrWhenYouInitiate() {
        assertFalse(IsOffered(GetSystemBattle("ywing", true)));
        assertFalse(IsOffered(GetSystemBattle("xwing", false)));
    }

    /** A Rebel Trooper alone loses a battle against Vader and Motti; he is forfeited if told so. */
    private VirtualTableScenario GetLostBattle(boolean forfeit) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("trooper"), scn.GetDSCard("vader"), scn.GetDSCard("motti"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetLSStartingLocation());
        scn.SkipToDamageSegment(false);
        if (forfeit) {
            scn.LSChooseCard(scn.GetLSCard("trooper"));
            for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses") && !IsOffered(scn); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return scn;
    }
    @Test
    public void HoujixOutOfNowhereLostMayNotBePlayedWhileYouHaveCardThatCanBeForfeited() {
        var scn = GetLostBattle(false);
        assertTrue(scn.GetUnpaidLSBattleDamage() > 0);
        assertFalse(IsOffered(scn));
    }

    @Test
    public void HoujixOutOfNowhereLostCancelsAllRemainingBattleDamageWhenNoCardsLeftToForfeit() {
        var scn = GetLostBattle(true);
        assertTrue(scn.GetUnpaidLSBattleDamage() > 0);
        int reserve = scn.GetLSReserveDeckCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertEquals(reserve, scn.GetLSReserveDeckCount());
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("trooper"));
    }
}
