package com.gempukku.swccgo.cards.set3.light;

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
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/** EG-4 (Eegee-Four) */
public class Card_3_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_8"); // EG-4 (Eegee-Four)
                    put("r2", "2_14"); // R2-D2 (Artoo-Detoo)
                    put("eg2", "3_8"); // EG-4 (Eegee-Four)
                    put("leia", "1_17"); // Leia Organa
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EG4EegeeFourStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("EG-4 (Eegee-Four)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getPower(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertNull(card.getDestiny());
    }


    /** Leia and a Rebel Trooper battle the given opponent, and EG-4 is drawn for battle destiny. */
    private VirtualTableScenario GetDrawnAsBattleDestiny(String opponent) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("trooper"), scn.GetDSCard(opponent));
        scn.StartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("card"));
        scn.PassWeaponsSegmentActions();
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.LSChooseYes();
        return scn;
    }
    @Test
    public void EG4EegeeFourDoublesYourTotalPowerWhenDrawnAsBattleDestinyWithLessPowerThanOpponent() {
        var scn = GetDrawnAsBattleDestiny("vader");
        int power = scn.GetLSTotalPower();
        assertTrue(power < scn.GetDSTotalPower());
        for (int i = 0; i < 40 && scn.GetLSTotalPower() == power && scn.GetCurrentDecision().getText().contains("esponses"); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(2 * power, scn.GetLSTotalPower());
    }
}
