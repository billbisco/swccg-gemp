package com.gempukku.swccgo.cards.set5.dark;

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

/** Trooper Assault */
public class Card_5_159_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28"); // Rebel Trooper
                    put("rebel2", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "5_159"); // Trooper Assault
                    put("trooper", "1_194"); // Stormtrooper
                    put("trooper2", "1_194"); // Stormtrooper
                    put("bossk", "4_92"); // Bossk
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TrooperAssaultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Trooper Assault", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TrooperAssaultMakesYourTroopersPresentPowerPlusTwoAndImmuneToAttritionForRemainderOfTurn() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetDSCard("bossk"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("trooper2"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("trooper")));
        assertTrue(scn.IsImmuneToAttrition(scn.GetDSCard("trooper")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("trooper2")));
        assertEquals(4, scn.GetPower(scn.GetDSCard("bossk")));
        assertFalse(scn.IsImmuneToAttrition(scn.GetDSCard("bossk")));
        assertEquals(1, scn.GetPower(scn.GetLSCard("rebel")));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
        scn.SkipToDamageSegment(false);
        scn.PassDamageSegmentActions();
        scn.LSPayBattleDamageFromCardInPlay(scn.GetLSCard("rebel"));
        scn.PassAllResponses();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.DRAW);
        assertEquals(1 + 2, scn.GetPower(scn.GetDSCard("trooper")));
        scn.SkipToLSTurn();
        assertEquals(1, scn.GetPower(scn.GetDSCard("trooper")));
        assertFalse(scn.IsImmuneToAttrition(scn.GetDSCard("trooper")));
    }

    @Test
    public void TrooperAssaultRequiresYourTrooperInBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("bossk"), scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
