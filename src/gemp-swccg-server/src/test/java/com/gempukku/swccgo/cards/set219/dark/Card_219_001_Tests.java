package com.gempukku.swccgo.cards.set219.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class Card_219_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("objective", "219_1");
                    put("lothal", "219_10");
                    put("lab", "219_11");
                    put("complex", "219_13");
                    put("collection", "219_20");
                    put("capital", "219_12");
                    put("chimaera", "9_154");
                    put("star", "1_302");
                    put("thrawn", "10_40");
                    put("chiraneau", "9_97");
                    put("maul", "11_54");
                    put("battledroid", "14_80");
                    put("vader", "1_168");
                    put("tatooine", "1_289");
                }},
                20, 20,
                StartingSetup.LSStartingLocation("1_128"),
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>();
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                        scn.DSChoose("Right");
                    }
                },
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void AGreatTacticianCreatesPlansStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("objective").getBlueprint();

        assertEquals("A Great Tactician Creates Plans", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertNull(card.getUniqueness());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.OBJECTIVE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.OBJECTIVE);
            add(Icon.VIRTUAL_SET_19);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario Ready() {
        var scn = GetScenario();
        scn.StartGame();
        for (var card : new PhysicalCardImpl[]{scn.GetDSCard("lothal"), scn.GetDSCard("lab"), scn.GetDSCard("complex"), scn.GetDSCard("collection")})
            assertTrue(card.getZone().isInPlay());
        return scn;
    }

    @Test
    public void AGreatTacticianCreatesPlansPreventsYouFromDeployingListedCards() {
        var scn = Ready();
        scn.MoveCardsToDSHand(scn.GetDSCard("chiraneau"), scn.GetDSCard("maul"), scn.GetDSCard("battledroid"), scn.GetDSCard("vader"));
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("chiraneau")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("maul")));
        assertFalse(scn.DSDeployAvailable(scn.GetDSCard("battledroid")));
        assertTrue(scn.DSDeployAvailable(scn.GetDSCard("vader")));
    }

    @Test
    public void AGreatTacticianCreatesPlansDeploysBattlegroundSystemOrSiteToLothalOncePerTurn() {
        var scn = Ready();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(scn.GetDSCard("tatooine"), scn.GetDSCard("capital"), scn.GetDSCard("star"));
        scn.DSUseCardAction(scn.GetDSCard("objective"));
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("tatooine").getZone().isInPlay());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("objective")));
    }

    /** Force used to deploy the Star Destroyer to the system. */
    private int ForceUsed(String ship, String system) {
        var scn = Ready();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToDSHand(scn.GetDSCard(ship));
        scn.EnsureDSForcePile(10);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard(ship), scn.GetDSCard(system));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void AGreatTacticianCreatesPlansStarDestroyersDeployForOneLessAndChimaeraForThreeLessToLothal() {
        assertEquals(8 - 1, ForceUsed("star", "tatooine"));
        assertEquals(8 - 1, ForceUsed("star", "lothal"));
        assertEquals(9 - 1, ForceUsed("chimaera", "tatooine"));
        assertEquals(9 - 3, ForceUsed("chimaera", "lothal"));
    }

    @Test
    public void AGreatTacticianCreatesPlansFlipsDuringDeployPhaseIfThrawnAtBattlegroundAndTwoArtworkCards() {
        for (int art : new int[]{1, 2}) {
            var scn = Ready();
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("thrawn"));
            scn.StackCardsOn(scn.GetDSCard("collection"), scn.GetLSCard("rebel"));
            if (art == 2)
                scn.StackCardsOn(scn.GetDSCard("collection"), scn.GetLSFiller(1));
            scn.SkipToPhase(Phase.CONTROL);
            assertFalse(scn.GetDSCard("objective").isFlipped());
            scn.SkipToPhase(Phase.DEPLOY);
            scn.DSPass();
            assertEquals(art == 2, scn.GetDSCard("objective").isFlipped());
        }
    }
}
