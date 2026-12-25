package com.gempukku.swccgo.cards.set1.dark;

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

/** Tusken Scavengers */
public class Card_1_275_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("blaster", "1_152"); // Blaster
                    put("swoop", "7_151"); // Air-2 Racing Swoop
                    put("luke", "1_19"); // Luke Skywalker
                    put("bolt", "1_38"); // Restraining Bolt
                }},
                new HashMap<>() {{
                    put("card", "1_275"); // Tusken Scavengers
                    put("raider", "1_196"); // Tusken Raider
                    put("raider2", "1_196"); // Tusken Raider
                    put("raider3", "1_196"); // Tusken Raider
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TuskenScavengersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tusken Scavengers", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** Three Tusken Raiders are on table; Light Side's Used Pile holds a weapon, a vehicle, a device and Luke. */
    private VirtualTableScenario GetPlayed(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("raider"), scn.GetDSCard("raider2"), scn.GetDSCard("raider3"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSUsedPile(scn.GetLSCard("blaster"), scn.GetLSCard("swoop"), scn.GetLSCard("luke"), scn.GetLSCard("bolt"));
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return scn;
    }
}
