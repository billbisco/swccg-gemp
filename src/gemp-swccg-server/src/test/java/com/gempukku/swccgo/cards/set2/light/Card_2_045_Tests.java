package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Blast The Door, Kid! */
public class Card_2_045_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_45"); // Blast The Door Kid
                    put("luke", "1_19"); // Luke Skywalker
                    put("commander", "2_17"); // Rebel Commander
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                    put("squad", "2_92"); // Imperial Squad Leader
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void BlastTheDoorKidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Blast The Door, Kid!", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private void SetUpBattle(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("commander"), scn.GetLSCard("trooper"), scn.GetDSCard("vader"), scn.GetDSCard("squad"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
    }

    @Test
    public void BlastTheDoorKidExcludesCharactersOfAbilityMoreThanTwoAndLeadersOnBothSides() {
        var scn = GetScenario();
        SetUpBattle(scn, scn.GetLSStartingLocation());
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("commander")));
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("vader")));
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("squad")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("trooper"), scn.GetDSCard("trooper")));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void BlastTheDoorKidRequiresInteriorSite() {
        var scn = GetScenario();
        SetUpBattle(scn, scn.GetDSStartingLocation());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card")));
    }
}
