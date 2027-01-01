package com.gempukku.swccgo.cards.set2.light;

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
import static org.junit.Assert.assertTrue;

public class Card_2_062_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trench", "2_62");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("deathstar", "2_143");
                    put("tie", "1_304");
                    put("battery", "1_323");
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
    public void DeathStarTrenchStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("trench").getBlueprint();

        assertEquals("Death Star: Trench", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.A_NEW_HOPE, card.getExpansionSet());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(0, scn.GetLSIconsOnLocation(scn.GetLSCard("trench")));
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("trench")));
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.MOBILE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void Setup(VirtualTableScenario scn) {
        var trench = scn.GetLSCard("trench");
        var deathstar = scn.GetDSCard("deathstar");
        scn.StartGame();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(trench);
    }

    @Test
    public void DeathStarTrenchLightSideStarfightersAreManeuverMinusTwoHere() {
        var scn = GetScenario();
        //test1: X-wing
        //test2: not a TIE
        var trench = scn.GetLSCard("trench");
        var xwing = scn.GetLSCard("xwing");
        var tie = scn.GetDSCard("tie");
        Setup(scn);
        scn.MoveCardsToLocation(trench, xwing, tie);
        assertEquals(4 - 2, scn.GetManeuver(xwing)); //test1
        assertEquals(3, scn.GetManeuver(tie)); //test2
    }

    @Test
    public void DeathStarTrenchTurbolaserBatteryMayDeployHereAndDarkSideWeaponsFireFree() {
        var scn = GetScenario();
        var trench = scn.GetLSCard("trench");
        var xwing = scn.GetLSCard("xwing");
        var battery = scn.GetDSCard("battery");
        var tie = scn.GetDSCard("tie");
        Setup(scn);
        scn.MoveCardsToDSHand(battery);
        scn.MoveCardsToLocation(trench, xwing, tie);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(battery);
        scn.DSChooseCard(trench);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trench, battery));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(trench);
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(battery);
        scn.DSChooseCard(xwing);
        scn.PassAllResponses();
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void DeathStarTrenchTrenchRulesAreInEffect() {
        var scn = GetScenario();
        //test1: a starfighter may not be deployed directly to the trench
        var xwing = scn.GetLSCard("xwing");
        var trench = scn.GetLSCard("trench");
        Setup(scn);
        scn.MoveCardsToLSHand(xwing);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureLSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(xwing)); //test1
    }
}
