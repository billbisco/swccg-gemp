package com.gempukku.swccgo.cards.set3.dark;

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

public class Card_3_117_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("nightfall", "1_56");
                }},
                new HashMap<>() {{
                    put("feet", "3_117");
                    put("hoth", "3_143");
                    put("plains", "3_148");
                    put("ridge", "3_149");
                }},
                20,
                20,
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
    public void ColdFeetStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("feet").getBlueprint();

        assertEquals("Cold Feet", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario TargetsLuke(int destiny, boolean nighttime) {
        var scn = GetScenario();
        var feet = scn.GetDSCard("feet");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(scn.GetDSCard("plains"));
        scn.MoveLocationToTable(scn.GetDSCard("ridge"));
        scn.MoveCardsToLocation(scn.GetDSCard("plains"), luke);
        if (nighttime) {
            scn.AttachCardsTo(scn.GetDSCard("hoth"), scn.GetLSCard("nightfall"));
        }
        scn.MoveCardsToDSHand(feet);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(feet);
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertInZone(Zone.USED_PILE, feet);
        scn.SkipToPhase(Phase.MOVE);
        scn.LSExpectDecision("ove");
        return scn;
    }

    @Test
    public void ColdFeetPreventsCharacterFromMovingForRemainderOfTurnIfDestinyExceedsAbility() {
        //test1: destiny 5 > 4; test2: destiny 4 is not; test3: may move again next turn
        var scn = TargetsLuke(5, false);
        var luke = scn.GetLSCard("luke");
        assertFalse(scn.LSMoveAvailable(luke)); //test1
        scn.SkipToLSTurn(Phase.MOVE);
        assertTrue(scn.LSMoveAvailable(luke)); //test3
        scn = TargetsLuke(4, false);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("luke"))); //test2
    }

    @Test
    public void ColdFeetAddsTwoToDestinyUnderNighttimeConditions() {
        //test1: destiny 3 + 2 > 4; test2: destiny 2 + 2 is not
        var scn = TargetsLuke(3, true);
        var luke = scn.GetLSCard("luke");
        assertFalse(scn.LSMoveAvailable(luke)); //test1
        scn = TargetsLuke(2, true);
        assertTrue(scn.LSMoveAvailable(scn.GetLSCard("luke"))); //test2
    }

    @Test
    public void ColdFeetMayTargetOnlyCharacterAtMarkerSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var feet = scn.GetDSCard("feet");
        var plains = scn.GetDSCard("plains");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(plains);
        scn.MoveCardsToLocation(dsSite, luke);
        scn.MoveCardsToDSHand(feet);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSExpectDecision("ontrol");
        assertFalse(scn.DSCardPlayAvailable(feet));
    }
}
