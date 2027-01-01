package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("garon", "6_14");
                    put("saurin", "2_20");
                    put("spy", "7_5");
                    put("saitorr", "1_64");
                    put("chamber", "6_81");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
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
    public void GaronNasTalStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("garon").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(Species.SAURIN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void GaronNasTalAtAudienceChamberMakesYourOtherSaurinsForfeitPlusTwo() {
        var scn = GetScenario();
        //test1: anywhere on table; power is not changed
        //test2: not Garon himself, not other aliens
        //test3: nothing while he is elsewhere
        var garon = scn.GetLSCard("garon");
        var saurin = scn.GetLSCard("saurin");
        var spy = scn.GetLSCard("spy");
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), saurin, spy);
        scn.MoveCardsToLocation(chamber, garon);
        assertEquals(3 + 2, scn.GetForfeit(saurin)); //test1
        assertEquals(2, scn.GetPower(saurin));
        assertEquals(3, scn.GetForfeit(garon)); //test2
        assertEquals(3, scn.GetForfeit(spy));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), garon);
        assertEquals(3, scn.GetForfeit(saurin)); //test3
    }

    @Test
    public void GaronNasTalAtAudienceChamberMakesYourCharactersTrainedBySaitorrKalFasPowerAndForfeitPlusOne() {
        var scn = GetScenario();
        //test1: the trained spy, compared with Garon elsewhere
        //test2: not a trooper who is not trained
        var garon = scn.GetLSCard("garon");
        var spy = scn.GetLSCard("spy");
        var saitorr = scn.GetLSCard("saitorr");
        var chamber = scn.GetLSCard("chamber");
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), spy, trooper, garon);
        scn.AttachCardsTo(spy, saitorr);
        int power = scn.GetPower(spy);
        int forfeit = scn.GetForfeit(spy);
        scn.MoveCardsToLocation(chamber, garon);
        assertEquals(power + 1, scn.GetPower(spy)); //test1
        assertEquals(forfeit + 1, scn.GetForfeit(spy));
        assertEquals(1, scn.GetPower(trooper)); //test2
        assertEquals(2, scn.GetForfeit(trooper));
    }
}
