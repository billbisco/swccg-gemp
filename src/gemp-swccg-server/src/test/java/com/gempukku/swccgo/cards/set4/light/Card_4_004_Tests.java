package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_4_004_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("mynock", "4_4");
                    put("mynock2", "4_4");
                }},
                new HashMap<>() {{
                    put("executor", "1_302");
                    put("fighter", "5_177");
                    put("kessel", "1_288");
                    put("fett", "5_91");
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
    public void MynockStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("mynock").getBlueprint();

        assertEquals("Mynock", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        assertEquals(2, card.getFerocity(), scn.epsilon);
        assertEquals(3, card.getSpecialDefenseValue(), scn.epsilon);
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.SPACE); }});
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.CREATURE);
            add(Icon.SELECTIVE_CREATURE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.PARASITE);
        }});
    }

    private float Hyperspeed(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getHyperspeed(scn.gameState(), card);
    }

    @Test
    public void MynockAttachesToStarfighterNotCapitalStarshipAndTakesTwoPowerAndHyperspeed() {
        var scn = GetScenario();
        var mynock = scn.GetLSCard("mynock");
        var executor = scn.GetDSCard("executor");
        var fighter = scn.GetDSCard("fighter");
        var kessel = scn.GetDSCard("kessel");
        var fett = scn.GetDSCard("fett");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, executor, fighter);
        scn.BoardAsPilot(fighter, fett);
        int power = scn.GetPower(fighter);
        float hyperspeed = Hyperspeed(scn, fighter);
        scn.MoveCardsToLSHand(mynock);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(mynock);
        scn.LSChooseCard(kessel);
        scn.PassAllResponses();
        assertAtLocation(kessel, mynock);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(mynock);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(fighter, mynock));
        assertEquals(power - 2, scn.GetPower(fighter));
        assertEquals(hyperspeed - 2, Hyperspeed(scn, fighter), scn.epsilon);
    }

    @Test
    public void MynockDetachesAtRandomOnlyWhileHostPowerAndHyperspeedAreBothLessThanOne() {
        var scn = GetScenario();
        var mynock = scn.GetLSCard("mynock");
        var mynock2 = scn.GetLSCard("mynock2");
        var fighter = scn.GetDSCard("fighter");
        var kessel = scn.GetDSCard("kessel");

        //test1: unpiloted Slave I (power 0, hyperspeed 4) keeps one Mynock: its hyperspeed is 2
        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, fighter);
        scn.MoveCardsToOpponentLocation(kessel, mynock, mynock2);
        scn.AttachCardsTo(fighter, mynock);
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.IsAttachedTo(fighter, mynock)); //test1
        assertEquals(2, Hyperspeed(scn, fighter), scn.epsilon); //test1

        //test2: with two, both are less than 1; one Mynock detaches and the other stays
        scn.AttachCardsTo(fighter, mynock2);
        scn.PassControlActions();
        scn.DSChooseAction("Detach");
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(fighter, mynock) != scn.IsAttachedTo(fighter, mynock2)); //test2
        assertEquals(2, Hyperspeed(scn, fighter), scn.epsilon); //test2
    }
}
