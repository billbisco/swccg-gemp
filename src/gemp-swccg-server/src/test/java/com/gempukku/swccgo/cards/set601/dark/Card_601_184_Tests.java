package com.gempukku.swccgo.cards.set601.dark;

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

/** General Veers */
public class Card_601_184_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("card", "601_184"); // General Veers
                    put("walker", "3_157"); // Blizzard Walker
                    put("mtt", "14_122"); // Multi Troop Transport
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void GeneralVeersStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("General Veers", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.HOTH);
            add(Icon.LEGACY_BLOCK_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void GeneralVeersAddsThreeToPowerAndDrawsTwoBattleDestinyWhilePilotingATAT() {
        var scn = GetScenario();
        //test1: his ability of 3 draws none by itself; test2: a combat vehicle that is not an AT-AT
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("walker"), scn.GetLSCard("rebel"));
        scn.BoardAsPilot(scn.GetDSCard("walker"), scn.GetDSCard("card"));
        int power = scn.GetDSCard("walker").getBlueprint().getPower().intValue();
        assertEquals(power + 3, scn.GetPower(scn.GetDSCard("walker")));
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertEquals(2, scn.GetDSBattleDestinyCount()); //test1
        scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mtt"), scn.GetLSCard("rebel"));
        scn.BoardAsPilot(scn.GetDSCard("mtt"), scn.GetDSCard("card"));
        scn.EnsureDSForcePile(2);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertEquals(0, scn.GetDSBattleDestinyCount()); //test2
    }

    @Test
    public void GeneralVeersAddsTwoToImmunityToAttritionOfCombatVehicleHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("mtt"));
        scn.BoardAsPilot(scn.GetDSCard("mtt"), scn.GetDSCard("card"));
        assertEquals(3 + 2, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("mtt")), scn.epsilon);
    }
}
