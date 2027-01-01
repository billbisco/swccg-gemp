package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;

public class Card_1_131_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("camp", "1_131");
                    put("jawa", "1_12");
                    put("crawler", "1_150");
                }},
                new HashMap<>() {{
                    put("dsJawa", "1_182");
                }},
                20,
                20,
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
    public void TatooineJawaCampStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("camp").getBlueprint();

        assertEquals("Tatooine: Jawa Camp", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        assertEquals(1, card.getIconCount(Icon.LIGHT_FORCE));
    }

    @Test
    public void TatooineJawaCampJawaDeploysForOneOfYourForceOnly() {
        var scn = GetScenario();
        var camp = scn.GetLSCard("camp");
        var jawa = scn.GetLSCard("jawa");

        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLSHand(jawa);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        int force = scn.GetLSForcePileCount();
        int dsForce = scn.GetDSForcePileCount();
        scn.LSDeployCardAndPassResponses(jawa, camp);
        assertAtLocation(camp, jawa);
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertEquals(dsForce, scn.GetDSForcePileCount());
    }

    @Test
    public void TatooineJawaCampJawaDeploysFreeIfSandcrawlerPresent() {
        var scn = GetScenario();
        var camp = scn.GetLSCard("camp");
        var jawa = scn.GetLSCard("jawa");
        var crawler = scn.GetLSCard("crawler");

        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(camp, crawler);
        scn.MoveCardsToLSHand(jawa);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        int dsForce = scn.GetDSForcePileCount();
        scn.LSDeployCard(jawa);
        scn.LSChooseCard(camp);
        scn.PassAllResponses();
        assertAtLocation(camp, jawa);
        assertEquals(force, scn.GetLSForcePileCount());
        assertEquals(dsForce, scn.GetDSForcePileCount());
    }

    @Test
    public void TatooineJawaCampDoesNotChangeTheCostOfDarkSidesJawas() {
        var scn = GetScenario();
        var camp = scn.GetLSCard("camp");
        var dsJawa = scn.GetDSCard("dsJawa");

        scn.StartGame();
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToDSHand(dsJawa);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        int lsForce = scn.GetLSForcePileCount();
        scn.DSDeployCardAndPassResponses(dsJawa, camp);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertEquals(lsForce - 1, scn.GetLSForcePileCount());
    }
}
