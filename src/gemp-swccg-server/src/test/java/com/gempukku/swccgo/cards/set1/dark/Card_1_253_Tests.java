package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

/** I've Got A Problem Here */
public class Card_1_253_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "1_253"); // I've Got A Problem Here
                    put("interceptor", "9_175"); // TIE Interceptor
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void IveGotAProblemHereStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("I've Got A Problem Here", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void IveGotAProblemHereLosesStarfighterWhenDestinyExceedsManeuver() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");

        FinishBattle(scn);
        scn.PrepareDSDestiny(5);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(card);
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertInZone(Zone.LOST_PILE, xwing);
        assertInZone(Zone.TOP_OF_LOST_PILE, card);
    }

    @Test
    public void IveGotAProblemHereDoesNothingWhenDestinyOnlyEqualsManeuver() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var xwing = scn.GetLSCard("xwing");
        var dsSite = scn.GetDSStartingLocation();

        FinishBattle(scn);
        scn.PrepareDSDestiny(4);
        scn.DSPlayCard(card);
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertAtLocation(dsSite, xwing);
        assertInZone(Zone.TOP_OF_LOST_PILE, card);
    }

    private void FinishBattle(VirtualTableScenario scn) {
        var card = scn.GetDSCard("card");
        var interceptor = scn.GetDSCard("interceptor");
        var xwing = scn.GetLSCard("xwing");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, interceptor, xwing);
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(4);
        scn.DSInitiateBattle(dsSite);
        scn.SkipToDamageSegment();
        scn.LSPayRemainingBattleDamageFromReserveDeck();
        scn.PassDamageSegmentActions();
    }
}
