package com.gempukku.swccgo.cards.set2.light;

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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Kashyyyk */
public class Card_2_064_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_64"); // Kashyyyk
                    put("falcon", "1_143"); // Millennium Falcon
                    put("chewie", "2_3"); // Chewbacca
                    put("luke", "1_19"); // Luke Skywalker
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("black2", "1_299"); // Black 2
                    put("black3", "1_300"); // Black 3
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("motti", "1_164"); // Admiral Motti
                    put("pilot", "1_173"); // DS-61-2
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void KashyyykStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Kashyyyk", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SYSTEM, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.DARK_FORCE);
            add(Icon.LIGHT_FORCE);
            add(Icon.PLANET);
        }});
        assertEquals(2, card.getIconCount(Icon.LIGHT_FORCE));
        assertEquals(1, card.getIconCount(Icon.DARK_FORCE));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private int GetForceUsedToDeployAboard(String character) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("falcon"));
        scn.MoveCardsToLSHand(scn.GetLSCard(character));
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard(character));
        scn.LSChooseCard(scn.GetLSCard("falcon"));
        if (scn.LSDecisionAvailable("capacity"))
    scn.LSChoose("Pilot");
        scn.PassAllResponses();
        assertTrue(scn.IsAboard(scn.GetLSCard("falcon"), scn.GetLSCard(character)));
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void KashyyykYourWookieesAndSmugglersDeployForTwoLessHere() {
        assertEquals(4 - 2, GetForceUsedToDeployAboard("chewie"));
        assertEquals(3, GetForceUsedToDeployAboard("luke"));
    }

    private boolean MayDrawBattleDestiny(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetDSCard("black2"), scn.GetDSCard("black3"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetDSCard("black2"), scn.GetDSCard("tarkin"));
        scn.BoardAsPilot(scn.GetDSCard("black3"), scn.GetDSCard(pilot));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetLSCard("card"));
        scn.SkipToPowerSegment();
        return scn.DSDecisionAvailable("battle destiny?");
    }

    @Test
    public void KashyyykDarkSideRequiresTotalAbilityOfSixToDrawBattleDestinyHere() {
        assertTrue(MayDrawBattleDestiny("motti"));
        assertFalse(MayDrawBattleDestiny("pilot"));
    }
}
