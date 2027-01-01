package com.gempukku.swccgo.cards.set208.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_208_045_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie", "2_3");
                    put("momaw", "1_20");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("sonic", "208_45");
                    put("plaza", "7_270");
                    put("dungeon", "6_164");
                    put("eisley", "1_295");
                    put("bounty", "5_125");
                    put("plain", "5_113");
                    put("vader", "1_168");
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
    public void SonicBombardmentStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("sonic").getBlueprint();

        assertEquals("Sonic Bombardment", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_8);
            add(Icon.INTERRUPT);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SonicBombardmentTakesDowntownPlazaOrPrisonIntoHandAsUsedInterrupt() {
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var plaza = scn.GetDSCard("plaza");
        var dungeon = scn.GetDSCard("dungeon");
        var eisley = scn.GetDSCard("eisley");

        scn.StartGame();
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(plaza, dungeon, eisley);
        scn.DSPlayCard(sonic, "Take Downtown Plaza");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(dungeon);
        scn.PassAllResponses();
        assertInHand(dungeon);
        assertInZone(Zone.USED_PILE, sonic);
    }

    @Test
    public void SonicBombardmentTakesUniqueBountyIntoHandAsLostInterrupt() {
        var scn = GetScenario();
        var sonic = scn.GetDSCard("sonic");
        var bounty = scn.GetDSCard("bounty");
        var plain = scn.GetDSCard("plain");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToDSHand(sonic);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(bounty, plain, vader);
        scn.DSPlayCard(sonic, "unique bounty");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(bounty);
        scn.PassAllResponses();
        assertInHand(bounty);
        assertInZone(Zone.LOST_PILE, sonic);
    }

    private VirtualTableScenario Bombard(String target) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("sonic"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("chewie"), scn.GetLSCard("momaw"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSPlayCard(scn.GetDSCard("sonic"), "Target an alien");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSCard("luke")));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("sonic"));
        return scn;
    }

    @Test
    public void SonicBombardmentAlienIsPowerAndForfeitMinusOneForRemainderOfTurn() {
        //test1: this turn; test2: next turn
        var scn = Bombard("momaw");
        var momaw = scn.GetLSCard("momaw");
        assertEquals(1 - 1, scn.GetPower(momaw)); //test1
        assertEquals(3 - 1, scn.GetForfeit(momaw)); //test1
        scn.SkipToLSTurn();
        assertEquals(1, scn.GetPower(momaw)); //test2
        assertEquals(3, scn.GetForfeit(momaw)); //test2
    }

    @Test
    public void SonicBombardmentChewieIsPowerAndForfeitMinusThree() {
        var scn = Bombard("chewie");
        var chewie = scn.GetLSCard("chewie");
        assertEquals(6 - 3, scn.GetPower(chewie));
        assertEquals(6 - 3, scn.GetForfeit(chewie));
    }
}
