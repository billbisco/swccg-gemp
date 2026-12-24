package com.gempukku.swccgo.cards.set1.light;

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

/** Ellorrs Madak */
public class Card_1_049_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_49"); // Ellorrs Madak
                    put("leia", "1_17"); // Leia Organa
                    put("pilot", "1_27"); // Rebel Pilot
                    put("r2", "2_14"); // R2-D2 (Artoo-Detoo)
                    put("falcon", "1_143"); // Millennium Falcon
                }},
                new HashMap<>() {{
                    put("motti", "1_164"); // Admiral Motti
                    put("alter", "1_234"); // Alter
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void EllorrsMadakStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ellorrs Madak", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    private VirtualTableScenario GetDeployed(String target) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetLSCard("r2"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("pilot"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        boolean pilot = target.equals("pilot");
        scn.LSUseCardAction(scn.GetLSCard("card"), pilot ? "Deploy on pilot" : "Deploy on non-pilot");
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetLSCard(target)));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("r2"), scn.GetLSCard(pilot ? "leia" : "pilot"), scn.GetDSCard("trooper")));
        scn.LSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard(target), scn.GetLSCard("card")));
        assertEquals(force, scn.GetLSForcePileCount());
        return scn;
    }
    @Test
    public void EllorrsMadakGivesNonPilotPilotSkillAndAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetDeployed("leia");
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("leia"), Icon.PILOT));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("leia"));
        assertEquals(3 + 2 + 2, scn.GetPower(scn.GetLSCard("falcon")));
    }
    @Test
    public void EllorrsMadakAddsOneToPowerOfAnythingYourPilotPilots() {
        var scn = GetDeployed("pilot");
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("pilot"), Icon.PILOT));
        assertEquals(3 + 2 + 1, scn.GetPower(scn.GetLSCard("falcon")));
    }
    @Test
    public void EllorrsMadakDoesNotAddPowerWhenCharacterIsOnlyPassenger() {
        var scn = GetDeployed("leia");
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("leia"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("falcon")));
    }
    @Test
    public void EllorrsMadakIsImmuneToAlter() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("leia"), scn.GetDSCard("motti"));
        scn.AttachCardsTo(scn.GetLSCard("leia"), scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("alter"));
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("alter")));
    }
}
