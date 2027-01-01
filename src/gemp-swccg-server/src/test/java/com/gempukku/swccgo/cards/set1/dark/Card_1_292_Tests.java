package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

public class Card_1_292_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("ls_jawa", "1_12");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("camp", "1_292");
                    put("jawa", "1_182");
                    put("stormtrooper", "1_194");
                    put("cantina", "1_290");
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
    public void JawaCampStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("camp").getBlueprint();

        assertEquals("Tatooine: Jawa Camp", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.C1, card.getRarity());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals("All your Jawas are power and forfeit -1 here.", card.getLocationLightSideGameText());
        assertEquals("Your Jawas deploy here for 1 Force from you only.", card.getLocationDarkSideGameText());
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    @Test
    public void JawaCampLetsDarkSideJawasDeployForOneForceFromYouOnly() {
        var scn = GetScenario();
        var camp = scn.GetDSCard("camp");
        var jawa = scn.GetDSCard("jawa");

        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToDSHand(jawa);
        scn.LSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int dsForce = scn.GetDSForcePileCount();
        int lsForce = scn.GetLSForcePileCount();
        scn.DSDeployCard(jawa);
        scn.DSChooseCard(camp);
        scn.PassAllResponses();
        assertAtLocation(camp, jawa);
        assertEquals(dsForce - 1, scn.GetDSForcePileCount());
        assertEquals(lsForce, scn.GetLSForcePileCount());
    }

    @Test
    public void JawaCampMakesLightSideJawasHerePowerAndForfeitMinusOne() {
        var scn = GetScenario();
        var camp = scn.GetDSCard("camp");
        var jawa = scn.GetDSCard("jawa");
        var ls_jawa = scn.GetLSCard("ls_jawa");
        var trooper = scn.GetLSCard("trooper");

        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(camp, ls_jawa, trooper, jawa);
        assertEquals(0, scn.GetPower(ls_jawa));
        assertEquals(0, Forfeit(scn, ls_jawa), scn.epsilon);
        assertEquals(1, scn.GetPower(trooper));
        assertEquals(1, scn.GetPower(jawa));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ls_jawa);
        assertEquals(1, scn.GetPower(ls_jawa));
    }
}
