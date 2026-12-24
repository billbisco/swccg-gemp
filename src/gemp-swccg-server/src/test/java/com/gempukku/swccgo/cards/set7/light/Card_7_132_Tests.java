package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Tatooine: Jawa Canyon */
public class Card_7_132_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tatooineJawaCanyon", "7_132");
                    put("jawa", "1_12"); // Jawa
                    put("trooper", "1_28"); // Rebel Trooper
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("djawa", "1_182"); // Jawa
                    put("vader", "1_168"); // Darth Vader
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
    public void TatooineJawaCanyonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tatooineJawaCanyon").getBlueprint();
        
        assertEquals("Tatooine: Jawa Canyon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CANYON);
        }});
    }

    @Test
    public void TatooineJawaCanyonYourJawasArePowerPlusOneAndForfeitPlusTwoHere() {
        var scn = GetScenario();
        //test1: Light Side's Jawa here
        //test2: not a non-Jawa, not Dark Side's Jawa, not a Jawa elsewhere
        var tatooineJawaCanyon = scn.GetLSCard("tatooineJawaCanyon");
        var jawa = scn.GetLSCard("jawa");
        var trooper = scn.GetLSCard("trooper");
        var djawa = scn.GetDSCard("djawa");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(tatooineJawaCanyon);
        scn.MoveCardsToLocation(tatooineJawaCanyon, jawa, trooper, djawa);
        assertEquals(1 + 1, scn.GetPower(jawa)); //test1
        assertEquals(1 + 2, scn.GetForfeit(jawa));
        assertEquals(1, scn.GetPower(djawa)); //test2
        assertEquals(1, scn.GetForfeit(djawa));
        assertEquals(1, scn.GetPower(trooper));
        assertEquals(2, scn.GetForfeit(trooper));
        scn.MoveCardsToLocation(dstart, jawa);
        assertEquals(1, scn.GetPower(jawa));
        assertEquals(1, scn.GetForfeit(jawa));
    }

    @Test
    public void TatooineJawaCanyonDarkSideForceDrainMinusOneWithoutADarkSideJawa() {
        var scn = GetScenario();
        var tatooineJawaCanyon = scn.GetLSCard("tatooineJawaCanyon");
        var djawa = scn.GetDSCard("djawa");
        var vader = scn.GetDSCard("vader");
        var dstart = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(tatooineJawaCanyon);
        scn.MoveCardsToLocation(tatooineJawaCanyon, vader);
        scn.MoveCardsToLocation(dstart, djawa);
        scn.SkipToDSTurn(Phase.CONTROL);
        assertEquals(1, scn.GetLSIconsOnLocation(tatooineJawaCanyon));
        int lost = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(tatooineJawaCanyon);
        scn.PassAllResponses();
        assertFalse(scn.AwaitingLSForceLossPayment());
        assertEquals(lost, scn.GetLSLostPileCount());
    }

    @Test
    public void TatooineJawaCanyonDarkSideForceDrainIsNotReducedWithADarkSideJawaHere() {
        var scn = GetScenario();
        var tatooineJawaCanyon = scn.GetLSCard("tatooineJawaCanyon");
        var djawa = scn.GetDSCard("djawa");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(tatooineJawaCanyon);
        scn.MoveCardsToLocation(tatooineJawaCanyon, vader, djawa);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(tatooineJawaCanyon);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void TatooineJawaCanyonLightSideForceDrainIsNotReduced() {
        var scn = GetScenario();
        var tatooineJawaCanyon = scn.GetLSCard("tatooineJawaCanyon");
        var luke = scn.GetLSCard("luke");
        scn.StartGame();
        scn.MoveLocationToTable(tatooineJawaCanyon);
        scn.MoveCardsToLocation(tatooineJawaCanyon, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(tatooineJawaCanyon);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }
}
