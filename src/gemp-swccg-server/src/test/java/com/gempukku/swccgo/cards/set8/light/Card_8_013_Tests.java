package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.cards.ResponseSteps;
import com.gempukku.swccgo.common.Icon;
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
import static org.junit.Assert.assertTrue;

/** Ewok Tribesman */
public class Card_8_013_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("forest", "8_74"); // Endor: Great Forest
                    put("chief", "8_3"); // Chief Chirpa
                    put("luke", "1_19"); // Luke Skywalker
                    put("card", "8_13"); // Ewok Tribesman
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("emperor", "9_109"); // Emperor Palpatine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EwokTribesmanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ewok Tribesman", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(0, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getAbility(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(1, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
        }});
    }

    @Test
    public void EwokTribesmanIsPowerAndForfeitPlusOneForEachLightSideIconAtAnEndorSite() {
        var scn = GetScenario();
        scn.StartGame();
        var ewok = scn.GetLSCard("card");
        var forest = scn.GetLSCard("forest");
        scn.MoveLocationToTable(forest);
        int icons = scn.GetLSIconsOnLocation(forest);
        assertTrue(icons > 0);
        scn.MoveCardsToLocation(forest, ewok);
        assertEquals(icons, scn.GetPower(ewok));
        assertEquals(1 + icons, scn.GetForfeit(ewok));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), ewok);
        assertEquals(0, scn.GetPower(ewok));
        assertEquals(1, scn.GetForfeit(ewok));
    }

    @Test
    public void EwokTribesmanDeploysOnlyOnEndor() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("forest"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard("forest")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
    }

    private VirtualTableScenario GetDamage(boolean withChief) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetDSCard("emperor"));
        if (withChief)
            scn.MoveCardsToLocation(site, scn.GetLSCard("chief"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PrepareDSDestiny(7);
        scn.SkipToDamageSegment(true);
        return scn;
    }

    @Test
    public void EwokTribesmanSatisfiesAllAttritionWithAnEwokOfAbilityMoreThanOne() {
        var scn = GetDamage(true);
        assertTrue(scn.GetUnpaidLSAttrition() > 1);
        scn.DSPass();
        ResponseSteps.passUntilOffered(scn, scn.GetLSCard("card"));
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(0, scn.GetUnpaidLSAttrition());
        assertFalse(scn.GetLSCard("card").getZone().isInPlay());
        var alone = GetDamage(false);
        assertFalse(ResponseSteps.isOfferedInResponses(alone, alone.GetLSCard("card")));
    }
}
