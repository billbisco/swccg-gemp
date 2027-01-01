package com.gempukku.swccgo.cards.set8.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_8_177_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("scout6", "8_177");
                    put("trooper", "1_194");
                    put("landing", "11_92");
                    put("bossk", "4_92");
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
    public void TempestScout6StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scout6").getBlueprint();

        assertEquals("Tempest Scout 6", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.ENDOR, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getLandspeed(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{ add(ModelType.AT_ST); }});
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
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
    }

    @Test
    public void TempestScout6PermanentPilotsProvideTotalAbilityOfTwo() {
        var scn = GetScenario();
        var scout6 = scn.GetDSCard("scout6");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scout6);
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
        assertEquals(3, scn.GetPower(scout6));
    }

    @Test
    public void TempestScout6DeploysAsReactForTwoLess() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var scout6 = scn.GetDSCard("scout6");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, luke);
        scn.MoveCardsToDSHand(scout6);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(2);
        scn.DrainDSForcePileTo(1);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.DSPlayCard(scout6);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scout6);
        assertEquals(0, scn.GetDSForcePileCount());
        assertTrue(scn.IsParticipatingInBattle(scout6));
    }

    @Test
    public void TempestScout6MovesAsReactForFree() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var scout6 = scn.GetDSCard("scout6");
        var trooper = scn.GetDSCard("trooper");
        var landing = scn.GetDSCard("landing");

        scn.StartGame();
        scn.MoveLocationToTable(landing);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, luke);
        scn.MoveCardsToLocation(landing, scout6);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.DrainDSForcePileTo(0);
        scn.LSInitiateBattle(scn.GetDSStartingLocation());
        scn.DSUseCardAction(scout6);
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scout6);
        assertTrue(scn.IsParticipatingInBattle(scout6));
    }
}
