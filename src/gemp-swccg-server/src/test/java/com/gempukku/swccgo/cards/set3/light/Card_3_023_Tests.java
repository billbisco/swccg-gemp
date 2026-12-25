package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

/** Toryn Farr */
public class Card_3_023_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "3_23"); // Toryn Farr
                    put("red3", "1_145"); // Red 3
                    put("tatooine", "1_127"); // Tatooine
                    put("cannon", "3_78"); // Planet Defender Ion Cannon
                    put("center", "3_57"); // Echo Command Center
                    put("ridge", "3_62"); // North Ridge
                    put("hoth", "3_55"); // Hoth
                    put("xwing", "1_146"); // X-wing
                    put("trooper", "1_28"); // Rebel Trooper
                    put("power", "3_8"); // EG-4 (Eegee-Four)
                }},
                new HashMap<>() {{
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void TorynFarrStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Toryn Farr", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.PILOT);
            add(Icon.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void TorynFarrAddsTwoToPowerOfAnythingShePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("red3"));
        scn.BoardAsPilot(scn.GetLSCard("red3"), scn.GetLSCard("card"));
        assertEquals(3 + 2, scn.GetPower(scn.GetLSCard("red3")));
    }

    private boolean IonCannonMakesDestroyerLosePower(boolean atWarRoom) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("hoth"));
        scn.MoveLocationToTable(scn.GetLSCard("center"));
        scn.MoveLocationToTable(scn.GetLSCard("ridge"));
        scn.AttachCardsTo(scn.GetLSCard("ridge"), scn.GetLSCard("cannon"));
        scn.MoveCardsToLocation(scn.GetLSCard("ridge"), scn.GetLSCard("trooper"), scn.GetLSCard("power"));
        scn.MoveCardsToLocation(atWarRoom ? scn.GetLSCard("center") : scn.GetLSCard("ridge"), scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSCard("hoth"), scn.GetLSCard("xwing"), scn.GetDSCard("destroyer"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.LS, scn.GetLSCard("hoth"));
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("cannon"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("destroyer"));
        scn.PassAllResponses();
        return scn.GetPower(scn.GetDSCard("destroyer")) == 0;
    }

    @Test
    public void TorynFarrAddsOneToPlanetDefenderIonCannonDestinyWhenAtWarRoomOnSamePlanet() {
        assertTrue(IonCannonMakesDestroyerLosePower(true)); //3 + 1 + 3 is more than armor of 6
        assertFalse(IonCannonMakesDestroyerLosePower(false)); //3 + 3 is not
    }
}
