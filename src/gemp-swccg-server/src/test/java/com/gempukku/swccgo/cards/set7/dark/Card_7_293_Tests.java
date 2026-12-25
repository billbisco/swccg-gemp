package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Tatooine: Jawa Canyon */
public class Card_7_293_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ljawa", "1_12"); // Jawa
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "7_293"); // Tatooine: Jawa Canyon
                    put("jawa", "1_182"); // Jawa
                    put("trooper", "1_194"); // Stormtrooper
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
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tatooine: Jawa Canyon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(1, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.CANYON);
        }});
    }

    @Test
    public void TatooineJawaCanyonAddsTwoToPowerOfDarkSideJawasHereOnly() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var ljawa = scn.GetLSCard("ljawa");
        var jawa = scn.GetDSCard("jawa");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, jawa, trooper, ljawa);
        int lightJawaPower = scn.GetPower(ljawa);
        scn.MoveCardsToLocation(lsSite, ljawa);
        assertEquals(lightJawaPower, scn.GetPower(ljawa));
        assertEquals(1 + 2, scn.GetPower(jawa));
        assertEquals(1, scn.GetPower(trooper));
        scn.MoveCardsToLocation(dsSite, jawa);
        assertEquals(1, scn.GetPower(jawa));
    }

    @Test
    public void TatooineJawaCanyonLowersLightSideForceDrainByOneWithoutJawaHere() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(card);
        scn.PassAllResponses();
        assertFalse(scn.AwaitingDSForceLossPayment());
        assertEquals(lost, scn.GetDSLostPileCount());
    }

    @Test
    public void TatooineJawaCanyonLetsLightSideDrainInFullWithJawaHere() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var ljawa = scn.GetLSCard("ljawa");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, luke, ljawa);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(card);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }

    @Test
    public void TatooineJawaCanyonDoesNotLowerDarkSideForceDrain() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, trooper);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSForceDrainAt(card);
        scn.PassForceDrainStartResponses();
        assertEquals(1, scn.GetForceDrainTotal());
    }
}
