package com.gempukku.swccgo.cards.set2.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** M-HYD 'Binary' Droid */
public class Card_2_012_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_12");
                    put("luke", "1_19");
                    put("r2", "2_14");
                    put("leia", "1_17");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("jundland", "1_293");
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
    public void MHYDBinaryDroidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("M-HYD 'Binary' Droid", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(Rarity.U1, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.BINARY_HYDROPONICS);
        }});
    }

    @Test
    public void MHYDBinaryDroidAddsTwoToForfeitOfNonDroidCharactersAtSameAndAdjacentSites() {
        //test1: both players' characters at same and adjacent sites; test2: neither a droid nor a character farther away
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("jundland"));
        assertTrue(scn.IsAdjacentTo(scn.GetDSStartingLocation(), scn.GetDSCard("jundland")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("r2"));
        scn.MoveCardsToLocation(scn.GetDSCard("jundland"), scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"));
        int luke = scn.GetForfeit(scn.GetLSCard("luke"));
        int vader = scn.GetForfeit(scn.GetDSCard("vader"));
        int r2 = scn.GetForfeit(scn.GetLSCard("r2"));
        int leia = scn.GetForfeit(scn.GetLSCard("leia"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(luke + 2, scn.GetForfeit(scn.GetLSCard("luke"))); //test1
        assertEquals(vader + 2, scn.GetForfeit(scn.GetDSCard("vader")));
        assertEquals(r2, scn.GetForfeit(scn.GetLSCard("r2"))); //test2
        assertEquals(leia, scn.GetForfeit(scn.GetLSCard("leia")));
    }

    @Test
    public void MHYDBinaryDroidAnyPlayerMayTurnItOffAndOnForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("card"));
        int forfeit = scn.GetForfeit(scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetLSCard("card"), "Turn off");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(forfeit - 2, scn.GetForfeit(scn.GetLSCard("luke")));
        scn.LSActivateForceCheat(2);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToLSTurn(Phase.CONTROL);
        force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Turn on");
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(forfeit, scn.GetForfeit(scn.GetLSCard("luke")));
    }
}
