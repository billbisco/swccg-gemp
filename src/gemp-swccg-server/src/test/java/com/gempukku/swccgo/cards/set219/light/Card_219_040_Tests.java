package com.gempukku.swccgo.cards.set219.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_219_040_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tower", "219_40");
                    put("ezra", "210_14");
                    put("trooper", "1_28");
                    put("capital", "219_39");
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
    public void LothalCommTowerE272StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("tower").getBlueprint();

        assertEquals("Lothal: Comm Tower E-272 (Ezra's Roost)", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_19, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("tower")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("tower")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_19);
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.DARK_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LothalCommTowerE272EzraDeploysForOneLessAndIsImmuneToAttritionHere() {
        var scn = GetScenario();
        var tower = scn.GetLSCard("tower");
        var ezra = scn.GetLSCard("ezra");
        var trooper = scn.GetLSCard("trooper");
        var capital = scn.GetLSCard("capital");

        scn.StartGame();
        scn.MoveLocationToTable(capital);
        scn.MoveLocationToTable(tower);
        scn.MoveCardsToLSHand(ezra);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(ezra, tower);
        assertEquals(force - 3, scn.GetLSForcePileCount());
        assertTrue(scn.IsImmuneToAttrition(ezra));
        scn.MoveCardsToLocation(tower, trooper);
        assertFalse(scn.IsImmuneToAttrition(trooper));
        scn.MoveCardsToLocation(capital, ezra);
        assertFalse(scn.IsImmuneToAttrition(ezra));
    }
}
