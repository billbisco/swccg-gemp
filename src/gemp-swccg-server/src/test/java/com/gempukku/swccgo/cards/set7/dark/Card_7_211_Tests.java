package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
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
import static org.junit.Assert.assertTrue;

/** Krayt Dragon */
public class Card_7_211_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obi", "1_21");
                    put("chewie", "10_3");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "7_211");
                    put("desert", "6_169");
                    put("jundland", "1_293");
                    put("chamber", "5_166");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KraytDragonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Krayt Dragon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(7, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CREATURE);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.DESERT);
        }});
    }

    @Test
    public void KraytDragonDeploysOnlyToUnoccupiedDesertOrTatooineExteriorSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("desert"));
        scn.MoveLocationToTable(scn.GetDSCard("jundland"));
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(scn.GetDSCard("jundland"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(7);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoicesAvailable(scn.GetDSCard("desert"), scn.GetDSStartingLocation()));
        assertTrue(scn.DSHasCardChoicesNotAvailable(scn.GetDSCard("jundland"), scn.GetDSCard("chamber"), scn.GetLSStartingLocation()));
        scn.DSChooseCard(scn.GetDSCard("desert"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("desert"), scn.GetDSCard("card"));
        assertEquals(force - 7, scn.GetDSForcePileCount());
    }

    /** Krayt Dragon attacks Chewbacca (power 6), who draws no destiny, and draws these two destinies. */
    private VirtualTableScenario GetAttack(int first, int second) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("chewie"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(second);
        scn.PrepareDSDestiny(first);
        scn.DSPass();
        scn.LSPass();
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void KraytDragonFerocityIsSixPlusTwoDestiny() {
        var tie = GetAttack(0, 0);
        assertAtLocation(tie.GetDSStartingLocation(), tie.GetLSCard("chewie"));
        var greater = GetAttack(0, 1);
        assertTrue(greater.GetLSLostPile().contains(greater.GetLSCard("chewie")));
    }

    /** Luke, Obi-Wan and Chewie (power 3 + 5 + 6) attack Krayt Dragon (ferocity 6 + 0 + 0), up to the retrieval offer. */
    private VirtualTableScenario GetDefeat() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("obi"), scn.GetLSCard("chewie"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1), scn.GetLSFiller(2), scn.GetLSFiller(3), scn.GetLSFiller(4));
        scn.PrepareDSDestiny(0);
        scn.PrepareDSDestiny(0);
        scn.LSChooseAction("Initiate attack on creature");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        scn.LSChooseNo();
        return scn;
    }

    @Test
    public void KraytDragonWhenDefeatedLetsOpponentDrawDestinyAndRetrieveThatMuchForce() {
        var scn = GetDefeat();
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.LS) && scn.LSCardActionAvailable(scn.GetDSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetDSCard("card"), "retrieve");
        scn.PassAllResponses();
        assertEquals(4 - 3, scn.GetLSLostPileCount());
    }
}
