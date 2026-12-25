package com.gempukku.swccgo.cards.set3.light;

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

/** Attack Pattern Delta */
public class Card_3_040_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_40"); // Attack Pattern Delta
                    put("lead", "3_69"); // Snowspeeder
                    put("wing", "3_69"); // Snowspeeder
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("blaster", "1_317"); // Imperial Blaster
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AttackPatternDeltaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Attack Pattern Delta", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Dark Side initiates a battle at Marketplace against two Snowspeeders and Leia; the first is chosen as the lead. */
    private VirtualTableScenario GetPlayed() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("lead"), scn.GetLSCard("wing"), scn.GetLSCard("leia"), scn.GetDSCard("vader"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("blaster"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.DSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 5 && !scn.LSDecisionAvailable("Battle just initiated"); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetLSCard("lead"));
        scn.PassAllResponses();
        return scn;
    }
    @Test
    public void AttackPatternDeltaAddsPowerAndImmunityToOtherT47sForRemainderOfTurn() {
        var scn = GetPlayed();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
        assertEquals(3 + 1, scn.GetPower(scn.GetLSCard("wing")));
        assertTrue(scn.IsImmuneToAttrition(scn.GetLSCard("wing")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("lead")));
        assertFalse(scn.IsImmuneToAttrition(scn.GetLSCard("lead")));
        assertEquals(3, scn.GetPower(scn.GetLSCard("leia")));
    }
    @Test
    public void AttackPatternDeltaPreventsWeaponsFromTargetingOtherT47s() {
        var scn = GetPlayed();
        scn.AwaitingDSWeaponsSegmentActions();
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetLSCard("lead"), scn.GetLSCard("leia")));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("wing")));
    }
    @Test
    public void AttackPatternDeltaBonusEndsAtEndOfTurn() {
        var scn = GetPlayed();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("vader"));
        scn.SkipToDamageSegment();
        if (scn.GetCurrentDecision().getText().contains("damage segment")) scn.PassDamageSegmentActions();
        scn.PassAllResponses();
        if (scn.AwaitingLSBattleDamagePayment()) scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.SkipToLSTurn();
        assertEquals(3, scn.GetPower(scn.GetLSCard("wing")));
        assertFalse(scn.IsImmuneToAttrition(scn.GetLSCard("wing")));
    }
}
