package com.gempukku.swccgo.cards.set205.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Ric In Queen's Royal Starship */
public class Card_205_009_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "205_9"); // Ric In Queen's Royal Starship
                    put("kessel", "1_126"); // Kessel
                    put("artoo", "2_14"); // R2-D2 (Artoo-Detoo)
                }},
                new HashMap<>() {{
                    put("tie", "1_303"); // TIE Advanced x1
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                OutsideOfDeck(), StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    /** Cards that are outside the deck when the game starts. */
    private static StartingSetup OutsideOfDeck() {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>() {{
                    put("objective", "12_89"); // The Hyperdrive Generator's Gone
                }};
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
            }
        };
    }

    @Test
    public void RicInQueensRoyalStarshipStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ric In Queen's Royal Starship", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(5, card.getArmor(), scn.epsilon);
        assertEquals(7, card.getHyperspeed(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.REPUBLIC);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.VIRTUAL_SET_5);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(1, card.getPilotCapacity());
        assertEquals(5, card.getPassengerCapacity());
    }

    @Test
    public void RicInQueensRoyalStarshipPermanentPilotProvidesAbilityOfThreeAndIsImmuneToAttritionLessThanFive() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("card"));
        assertEquals(3, scn.GetLSAbilityAtLocation(scn.GetLSCard("kessel")));
        assertEquals(5, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
    }

    @Test
    public void RicInQueensRoyalStarshipR2D2DeploysMinusTwoAboard() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("card"));
        scn.MoveCardsToLSHand(scn.GetLSCard("artoo"));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("artoo"));
        scn.LSChooseCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetLSCard("card"), scn.GetLSCard("artoo")));
        assertEquals(force - 3 + 2, scn.GetLSForcePileCount());
    }

    private int GetBattleDestiny(boolean flipped) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("kessel"));
        scn.MoveCardsToLocation(scn.GetLSCard("kessel"), scn.GetLSCard("card"), scn.GetDSCard("tie"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("objective"));
        if (flipped)
            scn.gameState().flipCard(scn.game(), scn.GetLSCard("objective"), true);
        scn.EnsureLSForcePile(2);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(scn.GetLSCard("kessel"));
        scn.PassAllResponses();
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void RicInQueensRoyalStarshipAddsOneBattleDestinyWhileWellNeedANewOneOnTable() {
        assertEquals(1, GetBattleDestiny(true));
        assertEquals(0, GetBattleDestiny(false));
    }
}
