package com.gempukku.swccgo.cards.set14.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Officer Perosei */
public class Card_14_022_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "14_22"); // Officer Perosei
                    put("palpatine", "12_30"); // Supreme Chancellor Valorum
                    put("leia", "1_17"); // Leia Organa
                    put("plains", "12_79"); // Naboo: Battle Plains
                    put("courtyard", "12_81"); // Naboo: Theed Palace Courtyard
                    put("swamp", "12_80"); // Naboo: Swamp
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void OfficerPeroseiStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Officer Perosei", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REPUBLIC);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REPUBLIC);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ROYAL_NABOO_SECURITY);
            add(Keyword.GUARD);
        }});
    }

    private VirtualTableScenario GetDeployPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("plains"));
        scn.MoveLocationToTable(scn.GetLSCard("courtyard"));
        assertTrue(scn.IsAdjacentTo(scn.GetLSCard("plains"), scn.GetLSCard("courtyard")));
        scn.MoveCardsToLocation(scn.GetLSCard("plains"), scn.GetLSCard("card"));
        return scn;
    }

    @Test
    public void OfficerPeroseiRelocatesToAdjacentNabooSiteForOneForceOncePerDeployPhase() {
        var scn = GetDeployPhase();
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "Relocate");
        scn.LSChooseCard(scn.GetLSCard("courtyard"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("courtyard"), scn.GetLSCard("card"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    @Test
    public void OfficerPeroseiMayNotRelocateDuringOpponentsDeployPhase() {
        var scn = GetDeployPhase();
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }

    private VirtualTableScenario GetBattle(String friend) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard(friend), scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void OfficerPeroseiMayBePlacedOutOfPlayToAddFiveToTotalPowerWithRepublicCharacter() {
        var scn = GetBattle("palpatine");
        assertEquals(1 + 2, scn.GetLSTotalPower());
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, scn.GetLSCard("card"));
        assertEquals(2 + 5, scn.GetLSTotalPower());
    }

    @Test
    public void OfficerPeroseiMayNotBePlacedOutOfPlayWithoutRepublicCharacter() {
        var scn = GetBattle("leia");
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
