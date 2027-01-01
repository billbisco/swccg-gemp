package com.gempukku.swccgo.cards.set1105.light;

import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.JediTestStatus;
import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1105_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1105_21");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                }},
                10, 10,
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
    public void SonOfSkywalkerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luke").getBlueprint();

        assertEquals("Son Of Skywalker", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(5, card.getAbility(), scn.epsilon);
        assertEquals(8, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.DAGOBAH);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_5, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void SonOfSkywalkerDeploysToStartingLocation() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke);
        assertInZone(Zone.AT_LOCATION, luke);
        assertEquals(5, luke.getBlueprint().getPower(), scn.epsilon);
    }

    @Test
    public void SonOfSkywalkerLosesForceFromAnywhereToSubstituteDestinyUsingJediTestFive() {
        //test1: offered with an empty Force Pile; test2: 1 Force is lost; test3: the card on him is the destiny
        var scn = new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1105_21");
                    put("test5", "4_78");
                    put("hut", "4_89");
                    put("obiwan", "1_21");
                    put("friendly", "1_80");
                    put("stacked", "1_80");
                }},
                new HashMap<>() {{
                    put("guard1", "1_194");
                    put("guard2", "1_194");
                    put("rifle", "1_317");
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
        var luke = scn.GetLSCard("luke");
        var test5 = scn.GetLSCard("test5");
        var stacked = scn.GetLSCard("stacked");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hut"));
        scn.MoveCardsToLocation(scn.GetLSCard("hut"), luke);
        scn.AttachCardsTo(luke, test5);
        test5.setTargetedCard(TargetId.JEDI_TEST_APPRENTICE, null, luke, Filters.sameCardId(luke));
        test5.setJediTestStatus(JediTestStatus.COMPLETED);
        scn.StackCardsOn(luke, stacked);
        stacked.stackOn(luke, false, true);
        scn.MoveCardsToLocation(site, scn.GetLSCard("obiwan"), scn.GetDSCard("guard1"), scn.GetDSCard("guard2"));
        scn.AttachCardsTo(scn.GetDSCard("guard1"), scn.GetDSCard("rifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("friendly"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DrainLSForcePileTo(1);
        scn.LSUseCardAction(site, "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 6 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardPlayAvailable(scn.GetLSCard("friendly"))); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertEquals(0, scn.GetLSForcePileCount());
        int life = scn.GetPlayerLifeForceRemaining(scn.LS);
        scn.LSPlayCard(scn.GetLSCard("friendly"));
        for (int i = 0; i < 6 && !(scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("Substitute destiny")); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.LSCardActionAvailable(test5, "Substitute destiny")); //test1
        scn.LSUseCardAction(test5, "Substitute destiny");
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        assertEquals(life - 1, scn.GetPlayerLifeForceRemaining(scn.LS)); //test2
        scn.PassAllResponses();
        assertEquals(luke, stacked.getStackedOn()); //test3
        assertEquals(life - 1, scn.GetPlayerLifeForceRemaining(scn.LS));
    }
}
