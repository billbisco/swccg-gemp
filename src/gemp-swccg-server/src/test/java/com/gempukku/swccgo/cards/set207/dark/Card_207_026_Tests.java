package com.gempukku.swccgo.cards.set207.dark;

import com.gempukku.swccgo.common.CardType;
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

/** Security Precautions */
public class Card_207_026_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("torpedoes", "1_158"); // Proton Torpedoes
                    put("corellia", "2_61"); // Corellia
                    put("corporation", "7_56"); // Corellian Engineering Corporation
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "207_26"); // Security Precautions
                    put("tie", "1_304"); // TIE Fighter
                    put("system", "1_282"); // Dantooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SecurityPrecautionsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Security Precautions", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_7);
            add(Icon.EFFECT);
            add(Icon.ENDOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void SecurityPrecautionsDeploysOnLocationAndAddsOneToOwnersForceGenerationThere() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSStartingLocation(), scn.DS), scn.epsilon);
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(1 + 1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSStartingLocation(), scn.DS), scn.epsilon);
        assertEquals(1, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), scn.GetDSStartingLocation(), scn.LS), scn.epsilon);
    }

    @Test
    public void SecurityPrecautionsSuspendsCorellianEngineeringCorporationUnlessOpponentOccupiesBattlegroundSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("corellia"));
        scn.AttachCardsTo(scn.GetLSCard("corellia"), scn.GetLSCard("corporation"));
        assertTrue(scn.IsCardActive(scn.GetLSCard("corporation")));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.IsCardActive(scn.GetLSCard("corporation")));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.IsCardActive(scn.GetLSCard("corporation")));
    }

    @Test
    public void SecurityPrecautionsMayRestoreStarshipJustHitToNormal() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("system"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("system"), scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("torpedoes"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("system"));
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(scn.GetLSCard("torpedoes"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("tie"));
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.GetDSCard("tie").isHit());
        scn.DSUseCardAction(scn.GetDSCard("card"), "Restore");
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("tie").isHit());
    }
}
