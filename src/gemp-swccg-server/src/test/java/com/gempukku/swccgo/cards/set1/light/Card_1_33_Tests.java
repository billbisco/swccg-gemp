package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_1_33_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wioslea", "1_33");
                }},
                new HashMap<>() {{
                    put("speeder", "1_310");
                    put("speeder2", "1_310");
                    put("droid", "1_163");
                    put("warrior", "1_194");
                    put("atst", "8_172");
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
    public void WiosleaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("wioslea").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        assertEquals(Species.VUVRIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.GAMBLER);
        }});
    }

    @Test
    public void WiosleaMayTargetOpponentsUnoccupiedTransportVehicleOrDroidPresent() {
        var scn = GetScenario();
        //test1: an occupied transport vehicle and a combat vehicle may not be targeted
        var wioslea = scn.GetLSCard("wioslea");
        var speeder = scn.GetDSCard("speeder");
        var speeder2 = scn.GetDSCard("speeder2");
        var droid = scn.GetDSCard("droid");
        var warrior = scn.GetDSCard("warrior");
        var atst = scn.GetDSCard("atst");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), wioslea, speeder, speeder2, droid, atst);
        scn.BoardAsPassenger(speeder2, warrior);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(wioslea, "'Purchase'");
        assertTrue(scn.LSHasCardChoicesAvailable(speeder, droid));
        assertFalse(scn.LSHasCardChoiceAvailable(speeder2)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(atst));
    }

    @Test
    public void WiosleaPurchasesTargetWhenDestinyExceedsItsDestinyNumber() {
        var scn = GetScenario();
        //test1: 1 Force to try and 2 for the vehicle's deploy cost
        var wioslea = scn.GetLSCard("wioslea");
        var speeder = scn.GetDSCard("speeder");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), wioslea, speeder);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(wioslea, "'Purchase'");
        scn.LSChooseCard(speeder);
        scn.PassAllResponses();
        assertEquals(scn.LS, speeder.getOwner());
        assertEquals(force - 1 - 2, scn.GetLSForcePileCount()); //test1
    }

    @Test
    public void WiosleaDoesNotPurchaseWhenDestinyEqualsItsDestinyNumber() {
        var scn = GetScenario();
        var wioslea = scn.GetLSCard("wioslea");
        var speeder = scn.GetDSCard("speeder");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), wioslea, speeder);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.PrepareLSDestiny(2);
        scn.LSUseCardAction(wioslea, "'Purchase'");
        scn.LSChooseCard(speeder);
        scn.PassAllResponses();
        assertEquals(scn.DS, speeder.getOwner());
    }
}
