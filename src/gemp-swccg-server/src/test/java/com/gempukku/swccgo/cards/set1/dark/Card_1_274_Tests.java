package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertTrue;

/** Trooper Charge */
public class Card_1_274_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "1_274"); // Trooper Charge
                    put("storm", "1_194"); // Stormtrooper
                    put("dst", "1_170"); // Death Star Trooper
                    put("motti", "1_164"); // Admiral Motti
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TrooperChargeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Trooper Charge", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    /** Dark Side battles at Marketplace and makes the given trooper charge. */
    private VirtualTableScenario GetCharged(String trooper) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("storm"), scn.GetDSCard("dst"), scn.GetDSCard("motti"), scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("storm"), scn.GetDSCard("dst")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("motti"), scn.GetLSCard("rebel")));
        int power = scn.GetPower(scn.GetDSCard(trooper));
        scn.DSChooseCard(scn.GetDSCard(trooper));
        scn.PassAllResponses();
        assertEquals(trooper.equals("dst") ? power + 3 : power + 2, scn.GetPower(scn.GetDSCard(trooper)));
        return scn;
    }

    @Test
    public void TrooperChargeAddsTwoToPowerOfOtherTrooperWhichIsForfeitedAtEndOfBattle() {
        var scn = GetCharged("storm");
        scn.SkipToDamageSegment(false);
        scn.PassAllResponses();
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("storm")));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("dst"), scn.GetDSCard("motti")));
        scn.DSChooseCard(scn.GetDSCard("storm"));
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("storm"));
    }

    @Test
    public void TrooperChargeAddsThreeToPowerOfDeathStarTrooper() {
        var scn = GetCharged("dst");
        assertEquals(1, scn.GetPower(scn.GetDSCard("storm")));
    }
}
