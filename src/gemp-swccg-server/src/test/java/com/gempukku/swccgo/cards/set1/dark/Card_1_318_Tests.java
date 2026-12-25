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

/** Ion Cannon */
public class Card_1_318_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                    put("torpedoes", "1_158"); // Proton Torpedoes
                }},
                new HashMap<>() {{
                    put("card", "1_318"); // Ion Cannon
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("dreadnaught", "106_13"); // Dreadnaught-Class Heavy Cruiser
                    put("tatooine", "1_289"); // Tatooine
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void IonCannonStatsAndKeywordsAreCorrect() {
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
    public void IonCannonDeploysOnYourStarDestroyerForTwoForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"), scn.GetDSCard("dreadnaught"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("dreadnaught")));
        scn.DSChooseCard(scn.GetDSCard("destroyer"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("destroyer"), scn.GetDSCard("card")));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    /** The Star Destroyer fires at an X-wing (maneuver 4) armed with Proton Torpedoes. */
    private VirtualTableScenario Fire(int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), scn.GetDSCard("destroyer"), scn.GetLSCard("xwing"));
        scn.AttachCardsTo(scn.GetDSCard("destroyer"), scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard("xwing"), scn.GetLSCard("torpedoes"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSCard("tatooine"));
        scn.PassAllResponses();
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void IonCannonMakesStarshipWeaponsLostAndManeuverAndHyperspeedZeroIfDestinyPlusTwoExceedsDefenseValue() {
        var scn = Fire(3);
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("torpedoes"));
        assertEquals(0, scn.GetManeuver(scn.GetLSCard("xwing")));
        assertEquals(0, scn.GetHyperspeed(scn.GetLSCard("xwing")));
        assertFalse(scn.GetLSCard("xwing").isHit());
    }

    @Test
    public void IonCannonHasNoEffectIfDestinyPlusTwoEqualsDefenseValue() {
        var scn = Fire(2);
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("xwing"), scn.GetLSCard("torpedoes")));
        assertEquals(4, scn.GetManeuver(scn.GetLSCard("xwing")));
        assertEquals(5, scn.GetHyperspeed(scn.GetLSCard("xwing")));
    }
}
