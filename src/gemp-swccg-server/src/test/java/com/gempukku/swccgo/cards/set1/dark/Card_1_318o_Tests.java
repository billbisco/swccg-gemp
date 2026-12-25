package com.gempukku.swccgo.cards.set1.dark;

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

/** Ion Cannon (printed) */
public class Card_1_318o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                    put("luke", "1_19"); // Luke Skywalker
                    put("quad", "1_159"); // Quad Laser Cannon
                }},
                new HashMap<>() {{
                    put("card", "1_318o"); // ?
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("tie", "1_304"); // TIE Fighter
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IonCannonPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Ion Cannon", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARSHIP, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ION_CANNON);
            add(Keyword.STARSHIP_WEAPON_THAT_DEPLOYS_ON_CAPITALS);
        }});
    }

    @Test
    public void IonCannonPrintedUsesForceToDeployOnNamedStarship() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"), scn.GetDSCard("tie"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureDSForcePile(2);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("tie")));
        scn.DSChooseCard(scn.GetDSCard("destroyer"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("destroyer"), scn.GetDSCard("card")));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    /** The cannon has been fired at an armed starship, drawing the given destiny. */
    private VirtualTableScenario GetFired(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"), scn.GetLSCard("falcon"));
        scn.BoardAsPilot(scn.GetLSCard("falcon"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard("falcon"), scn.GetLSCard("quad"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSActivateForceCheat(4);
        scn.DSInitiateBattle(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("falcon"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void IonCannonPrintedRemovesWeaponsManeuverAndHyperspeedWhenDestinyIsHighEnough() {
        var scn = GetFired(3);
        assertTrue(scn.IsIonized(scn.GetLSCard("falcon")));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("quad"));
        assertEquals(0, scn.GetManeuver(scn.GetLSCard("falcon")));
        assertEquals(0, scn.GetHyperspeed(scn.GetLSCard("falcon")));
    }

    @Test
    public void IonCannonPrintedDoesNothingWhenDestinyIsTooLow() {
        var scn = GetFired(2);
        assertFalse(scn.IsIonized(scn.GetLSCard("falcon")));
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("falcon"), scn.GetLSCard("quad")));
    }
}
