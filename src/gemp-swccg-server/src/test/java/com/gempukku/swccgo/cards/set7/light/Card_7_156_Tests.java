package com.gempukku.swccgo.cards.set7.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_156_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sandspeeder", "7_156");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("mos", "1_295");
                    put("forest", "8_161");
                    put("forest2", "8_158");
                    put("trooper", "1_194");
                }},
                40, 40,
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
    public void SandspeederStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sandspeeder").getBlueprint();

        assertEquals("Sandspeeder", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.PILOT);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
            add(Keyword.SANDSPEEDER);
        }});
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.F, card.getRarity());
    }

    private void battleNextToSandspeeder(VirtualTableScenario scn, PhysicalCardImpl battleSite, PhysicalCardImpl speederSite) {
        scn.StartGame();
        scn.MoveLocationToTable(battleSite);
        if (speederSite != scn.GetDSStartingLocation()) scn.MoveLocationToTable(speederSite);
        scn.MoveCardsToLocation(battleSite, scn.GetDSCard("trooper"), scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(speederSite, scn.GetLSCard("sandspeeder"));
        scn.LSActivateForceCheat(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(battleSite);
    }


    @Test
    public void SandspeederPermanentPilotProvidesAbilityOfOne() {
        var scn = GetScenario();
        var sandspeeder = scn.GetLSCard("sandspeeder");
        var mos = scn.GetDSCard("mos");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, sandspeeder);
        assertEquals(1, scn.GetLSAbilityAtLocation(mos));
        assertEquals(3, scn.GetPower(sandspeeder));
    }

    @Test
    public void SandspeederMayAddOnePilotOrPassenger() {
        var scn = GetScenario();
        var sandspeeder = scn.GetLSCard("sandspeeder");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var mos = scn.GetDSCard("mos");

        scn.StartGame();
        scn.MoveLocationToTable(mos);
        scn.MoveCardsToLocation(mos, sandspeeder);
        scn.MoveCardsToLSHand(luke, rebel);
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(luke);
        scn.LSChooseCard(sandspeeder);
        scn.LSChoose("Passenger");
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPassenger(sandspeeder, luke));
        scn.DSPass();
        scn.LSDeployCard(rebel);
        assertFalse(scn.LSHasCardChoiceAvailable(sandspeeder));
    }

    @Test
    public void SandspeederMayMoveAsAReactToATatooineSite() {
        var scn = GetScenario();
        var sandspeeder = scn.GetLSCard("sandspeeder");
        var mos = scn.GetDSCard("mos");
        battleNextToSandspeeder(scn, mos, scn.GetDSStartingLocation());
        scn.LSUseCardAction(sandspeeder, "as a 'react'");
        scn.LSChooseCard(mos);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(sandspeeder));
    }

    @Test
    public void SandspeederMayNotMoveAsAReactToAForest() {
        var scn = GetScenario();
        var sandspeeder = scn.GetLSCard("sandspeeder");
        var forest = scn.GetDSCard("forest");
        var forest2 = scn.GetDSCard("forest2");
        battleNextToSandspeeder(scn, forest, forest2);
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertFalse(scn.IsParticipatingInBattle(sandspeeder));
    }
}
