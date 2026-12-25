package com.gempukku.swccgo.cards.set2.dark;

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
import static org.junit.Assert.assertFalse;

/** WED15-l7 'Septoid' Droid */
public class Card_2_109o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("card", "2_109o");
                    put("trooper", "1_194");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes");
    }

    @Test
    public void Wed15L7SeptoidDroidPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("WED15-l7 'Septoid' Droid", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U2, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.MAINTENANCE);
        }});
    }

    /** The droid (forfeit value 7) and a stormtrooper lose a battle to Obi-Wan, who draws battle destiny 3; Dark Side is to satisfy attrition and battle damage. */
    private VirtualTableScenario GetDamage() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("trooper"), scn.GetLSCard("obiwan"));
        assertEquals(7, scn.GetForfeit(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(3);
        scn.SkipToDamageSegment(true);
        assertEquals(5 + 3 - 2, scn.GetUnpaidDSBattleDamage());
        assertEquals(3, scn.GetUnpaidDSAttrition());
        return scn;
    }

    @Test
    public void Wed15L7SeptoidDroidPrintedRemainsInPlayWithForfeitReducedByDamageAbsorbed() {
        var scn = GetDamage();
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        assertFalse(scn.IsActiveBattle());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(7 - 6, scn.GetForfeit(scn.GetDSCard("card")));
    }
}
