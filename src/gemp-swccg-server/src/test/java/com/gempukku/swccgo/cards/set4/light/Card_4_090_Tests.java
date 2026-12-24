package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_4_090_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("raithal", "4_90");
                    put("xwing", "1_146");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("vader", "1_168");
                    put("tie", "1_304");
                    put("dsraithal", "4_164");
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
    public void RaithalStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("raithal").getBlueprint();

        assertEquals("Raithal", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(3, card.getParsec());
    }

    @Test
    public void RaithalForceIconsAreCorrect() {
        var scn = GetScenario();
        var raithal = scn.GetLSCard("raithal");

        scn.StartGame();
        scn.MoveLocationToTable(raithal);
        assertEquals(2, scn.GetLSIconsOnLocation(raithal));
        assertEquals(1, scn.GetDSIconsOnLocation(raithal));
    }

    @Test
    public void RaithalLightSideControlMakesOpponentsTroopersForfeitAndDestinyMinusOne() {
        var scn = GetScenario();
        var raithal = scn.GetLSCard("raithal");
        var xwing = scn.GetLSCard("xwing");
        var trooper = scn.GetLSCard("trooper");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var vader = scn.GetDSCard("vader");
        //test1: not controlled
        //test2: controlled: forfeit and destiny -1
        //test3: not other characters, not your own troopers
        scn.StartGame();
        scn.MoveLocationToTable(raithal);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), stormtrooper, vader, trooper);
        assertEquals(2, scn.GetForfeit(stormtrooper)); //test1
        assertEquals(1, scn.GetDestiny(stormtrooper));
        scn.MoveCardsToLocation(raithal, xwing);
        assertEquals(2 - 1, scn.GetForfeit(stormtrooper)); //test2
        assertEquals(1 - 1, scn.GetDestiny(stormtrooper));
        assertEquals(8, scn.GetForfeit(vader)); //test3
        assertEquals(2, scn.GetForfeit(trooper));
        assertEquals(1, scn.GetDestiny(trooper));
    }

    /** Light Side has converted Dark Side's Raithal; Dark Side's TIE is there (or not). */
    private void Convert(VirtualTableScenario scn, boolean control) {
        var raithal = scn.GetLSCard("raithal");
        var tie = scn.GetDSCard("tie");
        var dsraithal = scn.GetDSCard("dsraithal");
        scn.StartGame();
        scn.MoveLocationToTable(dsraithal);
        if (control) scn.MoveCardsToLocation(dsraithal, tie);
        scn.MoveCardsToLSHand(raithal);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(raithal);
        scn.PassAllResponses();
        scn.SkipToDSTurn(Phase.CONTROL);
    }

    @Test
    public void RaithalDarkSideControlLetsDarkSideRaiseItsConvertedRaithal() {
        var scn = GetScenario();
        var raithal = scn.GetLSCard("raithal");
        var dsraithal = scn.GetDSCard("dsraithal");

        Convert(scn, true);
        scn.DSUseCardAction(raithal, "Raise converted system");
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, dsraithal);
        assertInZone(Zone.CONVERTED_LOCATIONS, raithal);
    }

    @Test
    public void RaithalDarkSideCannotRaiseItsConvertedRaithalWithoutControl() {
        var scn = GetScenario();
        var raithal = scn.GetLSCard("raithal");

        Convert(scn, false);
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(raithal, "Raise converted system"));
    }
}
