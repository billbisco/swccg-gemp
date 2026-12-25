package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Tempest Scout 3 */
public class Card_8_174_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("card", "8_174");
                    put("backdoor", "8_159");
                    put("forest", "7_284");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TempestScout3StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Tempest Scout 3", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        assertEquals(1, card.getPilotOrPassengerCapacity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.ENDOR);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.AT_ST);
        }});
    }

    @Test
    public void TempestScout3PermanentPilotProvidesAbilityOfTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
    }

    /** Light Side battles a stormtrooper at this site with Tempest Scout 3 in Dark Side's hand; says whether it may deploy there as a 'react'. */
    private boolean IsReactOffered(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(site, "Initiate battle");
        for (int i = 0; i < 40 && scn.GetCurrentDecision().getText().contains("esponses"); i++) {
            boolean offeredNow = scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"));
            if (offeredNow)
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void TempestScout3DeploysAsReactOnlyToForestOrEndorSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("backdoor"));
        assertTrue(IsReactOffered(scn, scn.GetDSCard("backdoor")));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        for (int i = 0; i < 4 && !scn.GetDSCard("card").getZone().isInPlay(); i++) {
            if (scn.GetCurrentDecision().getText().contains("Choose where to deploy"))
                scn.DSChooseCard(scn.GetDSCard("backdoor"));
            scn.PassAllResponses();
        }
        assertAtLocation(scn.GetDSCard("backdoor"), scn.GetDSCard("card"));
        assertEquals(force - 3, scn.GetDSForcePileCount());
        scn = GetScenario();
        scn.StartGame();
        assertFalse(IsReactOffered(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void TempestScout3MovesAsReactToEndorSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("backdoor"));
        scn.MoveLocationToTable(scn.GetDSCard("forest"));
        scn.MoveCardsToLocation(scn.GetDSCard("forest"), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("backdoor"), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(scn.GetDSCard("backdoor"), "Initiate battle");
        for (int i = 0; i < 40 && !(scn.GetDecidingPlayer().equals(VirtualTableScenario.DS) && scn.DSCardActionAvailable(scn.GetDSCard("card"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(scn.GetDSCard("card"), "react");
        scn.DSChooseCard(scn.GetDSCard("backdoor"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("backdoor"), scn.GetDSCard("card"));
    }
}
