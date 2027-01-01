package com.gempukku.swccgo.cards.set2.light;

import com.gempukku.swccgo.common.CardSubtype;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** SW-4 Ion Cannon (printed) */
public class Card_2_081o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "2_81o"); // ?
                    put("ywing", "1_147"); // Y-wing
                    put("xwing", "1_146"); // X-wing
                    put("tatooine", "1_127"); // Tatooine
                }},
                new HashMap<>() {{
                    put("tie", "1_304"); // TIE Fighter
                    put("laser", "2_158"); // Enhanced TIE Laser Cannon
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SW4IonCannonPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("SW-4 Ion Cannon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.A_NEW_HOPE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ION_CANNON);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_STARFIGHTERS);
        }});
    }

    @Test
    public void SW4IonCannonPrintedUsesForceToDeployOnNamedStarship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("ywing"), scn.GetLSCard("xwing"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(1);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSCard("xwing")));
        scn.LSChooseCard(scn.GetLSCard("ywing"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("ywing"), scn.GetLSCard("card")));
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    /** The cannon has been fired at an armed starship, drawing the given destiny. */
    private VirtualTableScenario GetFired(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetLSCard("ywing"), scn.GetDSCard("tie"));
        scn.AttachCardsTo(scn.GetLSCard("ywing"), scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("tie"), scn.GetDSCard("laser"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSActivateForceCheat(4);
        scn.LSInitiateBattle(scn.GetLSCard("tatooine"));
        scn.PassAllResponses();
        int force = scn.GetLSForcePileCount();
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Fire");
        scn.LSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetLSForcePileCount());
        return scn;
    }

    @Test
    public void SW4IonCannonPrintedRemovesWeaponsManeuverAndHyperspeedWhenDestinyIsHighEnough() {
        var scn = GetFired(4);
        assertTrue(scn.IsIonized(scn.GetDSCard("tie")));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("laser"));
        assertEquals(0, scn.GetManeuver(scn.GetDSCard("tie")));
    }

    @Test
    public void SW4IonCannonPrintedDoesNothingWhenDestinyIsTooLow() {
        var scn = GetFired(3);
        assertFalse(scn.IsIonized(scn.GetDSCard("tie")));
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("tie"), scn.GetDSCard("laser")));
    }
}
