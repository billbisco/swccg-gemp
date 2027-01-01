package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_7_155_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ronto", "7_155");
                    put("jawa", "1_12");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("tk", "1_194");
                    put("eisley", "1_295");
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
    public void RontoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("ronto").getBlueprint();

        assertEquals("Ronto", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(2, card.getLandspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.CREATURE, card.getCardSubtype());
        assertEquals(0.25, scn.game().getModifiersQuerying().getAbility(scn.gameState(), scn.GetLSCard("ronto")), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.RONTO);
        }});
    }

    @Test
    public void RontoMovesForFreeWhenRiddenByJawa() {
        for (String rider : new String[]{"jawa", "trooper"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveLocationToTable(scn.GetDSCard("eisley"));
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ronto"));
            assertEquals(2, scn.GetPassengerCapacity(scn.GetLSCard("ronto")));
            scn.BoardAsPassenger(scn.GetLSCard("ronto"), scn.GetLSCard(rider));
            scn.SkipToLSTurn(Phase.MOVE);
            int force = scn.GetLSForcePileCount();
            scn.LSMoveCard(scn.GetLSCard("ronto"), scn.GetDSCard("eisley"));
            scn.PassAllResponses();
            assertAtLocation(scn.GetDSCard("eisley"), scn.GetLSCard("ronto"));
            assertEquals(force - (rider.equals("jawa") ? 0 : 1), scn.GetLSForcePileCount());
        }
    }

    @Test
    public void RontoDrawsOneBattleDestinyWhenRiddenByJawa() {
        for (String rider : new String[]{"jawa", "trooper"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("ronto"), scn.GetDSCard("tk"));
            scn.BoardAsPassenger(scn.GetLSCard("ronto"), scn.GetLSCard(rider));
            scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(rider.equals("jawa") ? 1 : 0, scn.GetLSBattleDestinyCount());
        }
    }
}
