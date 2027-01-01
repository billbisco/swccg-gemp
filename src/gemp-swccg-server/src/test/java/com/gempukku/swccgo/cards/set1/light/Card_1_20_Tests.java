package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1_20_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("nadon", "1_20");
                    put("bantha", "2_76");
                }},
                new HashMap<>() {{
                    put("dewback", "7_312");
                    put("dsbantha", "1_307");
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
    public void MomawNadonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("nadon").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.ITHORIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
    }

    @Test
    public void MomawNadonSnaresOneOfOpponentsBanthasOrDewbacksPresentDuringYourControlPhase() {
        var scn = GetScenario();
        //test1: not his own bantha
        //test2: Light Side owns the dewback from now on
        //test3: only one per control phase
        var nadon = scn.GetLSCard("nadon");
        var bantha = scn.GetLSCard("bantha");
        var dewback = scn.GetDSCard("dewback");
        var dsbantha = scn.GetDSCard("dsbantha");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), nadon, bantha, dewback, dsbantha);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(nadon, "Snare");
        assertTrue(scn.LSHasCardChoicesAvailable(dewback, dsbantha));
        assertFalse(scn.LSHasCardChoiceAvailable(bantha)); //test1
        scn.LSChooseCard(dewback);
        scn.PassAllResponses();
        assertEquals(scn.LS, dewback.getOwner()); //test2
        assertAtLocation(scn.GetDSStartingLocation(), dewback);
        scn.DSPass();
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(nadon, "Snare")); //test3
    }

    @Test
    public void MomawNadonCannotSnareYourOwnBanthaOrOneAtOtherSite() {
        var scn = GetScenario();
        var nadon = scn.GetLSCard("nadon");
        var bantha = scn.GetLSCard("bantha");
        var dsbantha = scn.GetDSCard("dsbantha");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), nadon, bantha);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), dsbantha);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(nadon, "Snare"));
    }
}
