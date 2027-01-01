package com.gempukku.swccgo.cards.set9.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Luminous */
public class Card_9_077o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "9_77o"); // Luminous
                    put("landing", "8_45"); // Covert Landing
                    put("transport", "3_65"); // Medium Transport
                }},
                new HashMap<>() {{
                    put("system", "1_282"); // Dantooine
                    put("tie", "1_304"); // TIE Fighter
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LuminousPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Luminous", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(5, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CAPITAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.SCOMP_LINK);
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SHIP_DOCKING_CAPABILITY);
            add(Keyword.MEDIUM_TRANSPORT);
        }});
    }

    @Test
    public void LuminousPrintedHasPermanentPilotOfAbilityTwoAndSixPassengerSlots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetLSCard("card"));
        assertEquals(2, scn.GetLSAbilityAtLocation(scn.GetDSCard("system")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("card")));
        assertEquals(6, scn.GetPassengerCapacity(scn.GetLSCard("card")));
    }

    /** The given starship is in a battle, and Light Side holds Covert Landing. */
    private void Battle(VirtualTableScenario scn, PhysicalCardImpl starship) {
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), starship, scn.GetDSCard("tie"));
        scn.MoveCardsToLSHand(scn.GetLSCard("landing"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("system"));
    }

    @Test
    public void LuminousPrintedMayUseCovertLandingLikeShuttle() {
        var scn = GetScenario();
        scn.StartGame();
        Battle(scn, scn.GetLSCard("card"));
        int draws = scn.GetLSBattleDestinyCount();
        scn.LSPlayCard(scn.GetLSCard("landing"), "battle destiny");
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetLSBattleDestinyCount());
    }

    @Test
    public void LuminousPrintedCovertLandingMayNotBeUsedByOrdinaryTransport() {
        var scn = GetScenario();
        scn.StartGame();
        Battle(scn, scn.GetLSCard("transport"));
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("landing")));
    }
}
