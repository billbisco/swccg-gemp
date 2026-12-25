package com.gempukku.swccgo.cards.set9.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Onyx 2 */
public class Card_9_161_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "109_2"); // Lando In Millennium Falcon
                }},
                new HashMap<>() {{
                    put("card", "9_161"); // Onyx 2
                    put("yorr", "9_103"); // Captain Yorr
                    put("tarkin", "1_179"); // Grand Moff Tarkin
                    put("deathStar", "2_143"); // Death Star
                    put("ion", "1_318"); // Ion Cannon
                    put("cannon", "9_181"); // SFS L-s7.2 TIE Cannon
                    put("droidCannons", "14_127"); // Droid Starfighter Laser Cannons
                    put("tie", "1_304"); // TIE Fighter
                    put("battery", "1_323"); // Turbolaser Battery
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Onyx2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Onyx 2", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getManeuver(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        assertEquals(3, card.getHyperspeed(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.NAV_COMPUTER);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ONYX_SQUADRON);
        }});
        scn.BlueprintModelTypeCheck(card, java.util.List.of(com.gempukku.swccgo.common.ModelType.TIE_DEFENDER));
    }

    /** The Force used to deploy Onyx 2 to this system with Yorr (deploy 2) aboard. */
    private int GetForceUsed(boolean mobileSystem) {
        var scn = GetScenario();
        var system = mobileSystem ? scn.GetDSCard("deathStar") : scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("deathStar"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("yorr"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("yorr"));
        scn.DSChooseCard(system);
        scn.PassAllResponses();
        assertAtLocation(system, scn.GetDSCard("card"));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void Onyx2DeploysForFreeToAnyMobileSystem() {
        assertEquals(0 + 2, GetForceUsed(true));
        assertEquals(3 + 2, GetForceUsed(false));
    }

    private float GetImmunityWith(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard(pilot));
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card"));
    }

    @Test
    public void Onyx2IsImmuneToAttritionLessThanFourOnlyWhenYorrIsPiloting() {
        assertEquals(4, GetImmunityWith("yorr"), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunityWith("tarkin"), VirtualTableScenario.epsilon);
    }

    /** Light Side initiates a battle against your TIE Fighter, with Onyx 2 and this pilot (or no pilot) in hand. */
    private VirtualTableScenario GetReactScenario(boolean withPilot) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(system, scn.GetDSCard("tie"), scn.GetLSCard("falcon"));
        scn.MoveCardsToBottomOfDSReserveDeck(scn.GetDSHand().toArray(new PhysicalCardImpl[0]));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        if (withPilot)
            scn.MoveCardsToDSHand(scn.GetDSCard("yorr"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.BATTLE);
        scn.LSInitiateBattle(system);
        scn.PassForceUseResponses();
        return scn;
    }

    @Test
    public void Onyx2MayDeployWithAPilotAsAReact() {
        var scn = GetReactScenario(true);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("yorr"));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("card"), scn.GetDSCard("yorr")));
        assertTrue(scn.IsAboardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("yorr")));
        assertEquals(force - 3 - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void Onyx2MayNotReactWithoutAPilot() {
        var scn = GetReactScenario(false);
        assertTrue(scn.IsActiveBattle());
        assertFalse(scn.DSDecisionAvailable("ptional responses") && scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    /** May this weapon deploy on Onyx 2? */
    private boolean MayDeployAboard(String weapon) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard("yorr"));
        scn.MoveCardsToDSHand(scn.GetDSCard(weapon));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        if (!scn.DSDeployAvailable(scn.GetDSCard(weapon)))
            return false;
        scn.DSDeployCard(scn.GetDSCard(weapon));
        return scn.DSHasCardChoiceAvailable(scn.GetDSCard("card"));
    }

    @Test
    public void Onyx2AnyStarshipCannonMayDeployAboard() {
        assertTrue(MayDeployAboard("cannon"));
        assertTrue(MayDeployAboard("ion")); // normally only on a capital starship
        assertTrue(MayDeployAboard("droidCannons")); // normally only on a droid starfighter
        assertFalse(MayDeployAboard("battery")); // not a cannon
    }
}
