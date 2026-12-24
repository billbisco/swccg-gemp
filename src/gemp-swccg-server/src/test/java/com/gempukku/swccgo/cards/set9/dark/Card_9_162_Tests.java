package com.gempukku.swccgo.cards.set9.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Saber 1 */
public class Card_9_162_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("card", "9_162"); // Saber 1
                    put("fel", "9_99"); // Baron Soontir Fel
                    put("cannons", "7_324"); // SFS L-s9.3 Laser Cannons
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_282"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void Saber1StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Saber 1", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(3, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        assertEquals(3, card.getPower(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getManeuver(), VirtualTableScenario.epsilon);
        assertEquals(2, card.getDeployCost(), VirtualTableScenario.epsilon);
        assertEquals(4, card.getForfeit(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEATH_STAR_II);
            add(Icon.STARSHIP);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SABER_SQUADRON);
            add(Keyword.NO_HYPERDRIVE);
        }});
        scn.BlueprintModelTypeCheck(card, java.util.List.of(com.gempukku.swccgo.common.ModelType.TIE_INTERCEPTOR));
    }

    /** The Force used to deploy this pilot aboard Saber 1. */
    private int GetForceUsed(String pilot) {
        var scn = GetScenario();
        var saber = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), saber);
        scn.MoveCardsToDSHand(scn.GetDSCard(pilot));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard(pilot));
        scn.DSChooseCard(saber);
        scn.PassAllResponses();
        assertTrue(scn.IsAboardAsPilot(saber, scn.GetDSCard(pilot)));
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void Saber1FelDeploysMinusOneAboard() {
        assertEquals(3 - 1, GetForceUsed("fel"));
        assertEquals(6, GetForceUsed("vader"));
    }

    private float GetImmunityWith(String pilot) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.BoardAsPilot(scn.GetDSCard("card"), scn.GetDSCard(pilot));
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("card"));
    }

    @Test
    public void Saber1IsImmuneToAttritionLessThanFiveOnlyWhenFelIsPiloting() {
        assertEquals(5, GetImmunityWith("fel"), VirtualTableScenario.epsilon);
        assertEquals(0, GetImmunityWith("vader"), VirtualTableScenario.epsilon);
    }

    /** Saber 1 fires SFS L-s9.3 Laser Cannons with X = 0 at an X-wing (defense value 4) and draws a destiny of 2. */
    private VirtualTableScenario FireCannons(boolean makeXThree) {
        var scn = GetScenario();
        var system = scn.GetDSStartingLocation();
        var saber = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToLocation(system, saber, scn.GetLSCard("xwing"));
        scn.BoardAsPilot(saber, scn.GetDSCard("vader"));
        scn.AttachCardsTo(saber, scn.GetDSCard("cannons"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(system);
        scn.PassBattleStartResponses();
        scn.PrepareDSDestiny(2);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("cannons"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("xwing"));
        scn.DSDecided(0);
        for (int i = 0; i < 10 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(saber, "Make X = 3")); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        assertTrue(scn.DSCardActionAvailable(saber, "Make X = 3"));
        if (makeXThree)
            scn.DSUseCardAction(saber, "Make X = 3");
        scn.PassAllResponses();
        assertEquals(makeXThree ? force - 1 : force, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void Saber1MayUseOneForceToMakeXThreeWhenFiringItsLaserCannons() {
        var scn = FireCannons(true); // 2 + 3 > 4, and the target is lost since X = 3
        assertInZone(Zone.LOST_PILE, scn.GetLSCard("xwing"));
    }

    @Test
    public void Saber1NeedNotMakeXThree() {
        var scn = FireCannons(false); // 2 + 0 < 4
        assertFalse(scn.GetLSCard("xwing").isHit());
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("xwing"));
    }
}
