package com.gempukku.swccgo.cards.set211.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_211_016_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                    put("trooper", "1_28");
                    put("cantina", "1_128");
                }},
                new HashMap<>() {{
                    put("card", "211_16");
                    put("vader", "1_168");
                    put("tk", "1_194");
                }},
                20, 20,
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
    public void VadersAngerVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Vader's Anger", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_11);
            add(Icon.TATOOINE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void VadersAngerVVaderFollowsCharacterThatJustMovedFromSameSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("rebel"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(3);
        int force = scn.GetDSForcePileCount();
        scn.LSMoveCard(scn.GetLSCard("rebel"), scn.GetLSCard("cantina"));
        scn.PassForceUseResponses();
        scn.PassResponses("MOVING_USING_LANDSPEED");
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("cantina"), scn.GetDSCard("vader"), scn.GetLSCard("rebel"));
        assertEquals(force, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetDSCard("card"));
    }

    @Test
    public void VadersAngerVAddsNumberOfCharactersInBattleToTotalBattleDestinyIfVaderAlone() {
        for (boolean alone : new boolean[]{true, false}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("rebel"), scn.GetLSCard("trooper"));
            if (!alone)
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tk"));
            scn.MoveCardsToDSHand(scn.GetDSCard("card"));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(alone, scn.DSCardPlayAvailable(scn.GetDSCard("card")));
        }
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("rebel"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        scn.PrepareDSDestiny(2);
        scn.SkipToEndOfPowerSegment(true);
        assertEquals(2 + 1 + 3, scn.GetDSTotalDestiny());
    }
}
