package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_1_197_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ls_droid", "1_18");
                }},
                new HashMap<>() {{
                    put("droid", "1_197");
                    put("printed", "1_197o");
                    put("bantha", "1_307");
                    put("other", "1_192");
                    put("tie", "1_304");
                    put("tatooine", "1_289");
                    put("bay", "1_291");
                    put("stormtrooper", "1_194");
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
    public void WED15I662TreadwellDroidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("droid").getBlueprint();

        assertEquals("WED15-I662 'Treadwell' Droid", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void immunitiesOf(VirtualTableScenario scn, PhysicalCardImpl treadwell) {
        var bantha = scn.GetDSCard("bantha");
        var other = scn.GetDSCard("other");
        var tie = scn.GetDSCard("tie");
        var tatooine = scn.GetDSCard("tatooine");
        var bay = scn.GetDSCard("bay");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var ls_droid = scn.GetLSCard("ls_droid");
        var mq = scn.game().getModifiersQuerying();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(tatooine);
        scn.MoveLocationToTable(bay);
        scn.MoveCardsToLocation(tatooine, tie);
        scn.MoveCardsToLocation(site, treadwell, bantha, other, stormtrooper, ls_droid);

        //test1: your vehicles and droids at same location
        assertEquals(2, mq.getImmunityToAttritionLessThan(scn.gameState(), bantha), scn.epsilon); //test1
        assertEquals(2, mq.getImmunityToAttritionLessThan(scn.gameState(), other), scn.epsilon); //test1
        assertEquals(2, mq.getImmunityToAttritionLessThan(scn.gameState(), treadwell), scn.epsilon); //test1
        assertEquals(0, mq.getImmunityToAttritionLessThan(scn.gameState(), stormtrooper), scn.epsilon); //test1
        assertEquals(0, mq.getImmunityToAttritionLessThan(scn.gameState(), ls_droid), scn.epsilon); //test1
        assertEquals(0, mq.getImmunityToAttritionLessThan(scn.gameState(), tie), scn.epsilon); //test1

        //test2: at a docking bay, your starfighters at the related system
        scn.MoveCardsToLocation(bay, treadwell);
        assertEquals(3, mq.getImmunityToAttritionLessThan(scn.gameState(), tie), scn.epsilon); //test2
        assertEquals(0, mq.getImmunityToAttritionLessThan(scn.gameState(), bantha), scn.epsilon); //test2
    }

    @Test
    public void WED15I662TreadwellDroidGivesImmunityToAttritionAtSameLocationAndFromDockingBayToRelatedSystem() {
        var scn = GetScenario();
        immunitiesOf(scn, scn.GetDSCard("droid"));
    }

    @Test
    public void WED15I662TreadwellDroidAsPrintedDoesTheSameAtRelatedSystem() {
        var scn = GetScenario();
        immunitiesOf(scn, scn.GetDSCard("printed"));
    }
}
