package com.gempukku.swccgo.cards.set226.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_226_020_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("launching", "226_20"); // Launching The Assault (V)
                    put("homeOne", "9_74"); // Home One
                    put("falcon", "9_68"); // Gold Squadron 1, a [Death Star II] Falcon
                    put("oldFalcon", "1_143"); // Millennium Falcon
                    put("sullust", "9_60"); // Sullust
                    put("endor", "8_68"); // Endor
                    put("yavin", "1_135"); // Yavin 4
                    put("pilot", "9_31"); // Wedge Antilles, Red Squadron Leader
                    put("xwing", "1_146"); // X-wing
                }},
                new HashMap<>() {{
                    put("endor", "8_157"); // Endor
                    put("coming", "9_94"); // Fighters Coming In
                    put("destroyer", "1_302"); // Imperial-Class Star Destroyer
                    put("destroyer2", "1_302"); // Imperial-Class Star Destroyer
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LaunchingTheAssaultStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("launching").getBlueprint();
        assertEquals("Launching The Assault", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertTrue(card.isImmuneToCardTitle("Alter"));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
            add(Icon.DEATH_STAR_II);
            add(Icon.VIRTUAL_SET_26);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    /** May Light Side deploy the Effect while this location is on table? */
    private boolean MayDeployWith(boolean yours, String location) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(yours ? scn.GetLSCard(location) : scn.GetDSCard(location));
        scn.MoveCardsToLSHand(scn.GetLSCard("launching"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        return scn.LSCardPlayAvailable(scn.GetLSCard("launching"));
    }

    @Test
    public void LaunchingTheAssaultNeedsYourEndorOrRebelBaseLocation() {
        assertTrue(MayDeployWith(true, "endor"));
        assertTrue(MayDeployWith(true, "yavin"));
        assertFalse(MayDeployWith(false, "endor"));
        assertFalse(MayDeployWith(true, "sullust"));
    }

    private VirtualTableScenario GetPreparedScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("endor"));
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("launching"));
        return scn;
    }

    private float DeployCost(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl location) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), null, card, location, false, null, false, 0, null, false);
    }

    @Test
    public void LaunchingTheAssaultMakesHomeOneDeployForEightToEndorOrDeathStarTwoSystem() {
        var scn = GetPreparedScenario();
        var homeOne = scn.GetLSCard("homeOne");
        scn.MoveLocationToTable(scn.GetLSCard("sullust"));
        scn.MoveLocationToTable(scn.GetLSCard("yavin"));
        scn.MoveCardsToLSHand(homeOne);
        assertEquals(8, DeployCost(scn, homeOne, scn.GetLSCard("endor")), scn.epsilon);
        assertEquals(8, DeployCost(scn, homeOne, scn.GetLSCard("sullust")), scn.epsilon);
        assertEquals(12, DeployCost(scn, homeOne, scn.GetLSCard("yavin")), scn.epsilon);
    }

    @Test
    public void LaunchingTheAssaultProtectsPowerOfHomeOneOnly() {
        var scn = GetPreparedScenario();
        var homeOne = scn.GetLSCard("homeOne");
        var xwing = scn.GetLSCard("xwing");
        scn.MoveCardsToLocation(scn.GetLSCard("endor"), homeOne, xwing);
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("coming"));
        assertEquals(9, scn.GetPower(homeOne));
        assertEquals(1, scn.GetPower(xwing));
        scn.MoveOutOfPlay(scn.GetLSCard("launching"));
        assertEquals(7, scn.GetPower(homeOne));
    }

    /** May the pending Light Side choice from a card pile be made with this card? */
    private boolean LSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.LSGetADParamAsList("blueprintId");
        var selectable = scn.LSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void LaunchingTheAssaultDeploysHomeOneOrSullustFromReserveDeck() {
        var scn = GetPreparedScenario();
        //test1: only Home One or Sullust
        //test2: not limited to once per turn
        var launching = scn.GetLSCard("launching");
        var sullust = scn.GetLSCard("sullust");
        var homeOne = scn.GetLSCard("homeOne");
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToBottomOfLSReserveDeck(sullust, homeOne, scn.GetLSCard("falcon"), scn.GetLSCard("yavin"));
        scn.EnsureLSForcePile(10);
        scn.MoveCardsToBottomOfLSReserveDeck(sullust, homeOne, scn.GetLSCard("falcon"), scn.GetLSCard("yavin"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(launching, "Deploy a card from Reserve Deck");
        assertTrue(LSMayChoose(scn, sullust)); //test1
        assertTrue(LSMayChoose(scn, homeOne)); //test1
        assertFalse(LSMayChoose(scn, scn.GetLSCard("falcon"))); //test1
        assertFalse(LSMayChoose(scn, scn.GetLSCard("yavin"))); //test1
        scn.LSChooseCard(sullust);
        for (int i = 0; i < 3 && (scn.LSDecisionAvailable("On which side") || scn.LSDecisionAvailable("where to deploy")); ++i)
            scn.LSChooseAnyCard();
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, sullust);
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(launching, "Deploy a card from Reserve Deck"); //test2
        scn.LSChooseCard(homeOne);
        scn.LSChooseCard(scn.GetLSCard("endor"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("endor"), homeOne);
        assertEquals(force - 8, scn.GetLSForcePileCount());
    }

    /** Up to Light Side's responses to the battle just initiated. */
    private void InitiateBattleAtEndor(VirtualTableScenario scn) {
        scn.DSUseCardAction(scn.GetLSCard("endor"), "Initiate battle");
        scn.PassForceUseResponses();
        for (int i = 0; i < 4 && !scn.LSAnyDecisionsAvailable(); ++i)
            scn.DSPass();
        scn.LSExpectDecision("initiated");
    }

    /** Dark Side battles this starship at Endor while the other one is at Sullust. */
    private VirtualTableScenario BattleAtEndor(String there, String away) {
        var scn = GetPreparedScenario();
        scn.MoveLocationToTable(scn.GetLSCard("sullust"));
        scn.MoveCardsToLocation(scn.GetLSCard("endor"), scn.GetLSCard(there), scn.GetDSCard("destroyer"));
        scn.MoveCardsToLocation(scn.GetLSCard("sullust"), scn.GetLSCard(away));
        for (String falcon : new String[] {"falcon", "oldFalcon"}) {
            if (there.equals(falcon) || away.equals(falcon))
                scn.BoardAsPilot(scn.GetLSCard(falcon), scn.GetLSCard("pilot"));
        }
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        InitiateBattleAtEndor(scn);
        return scn;
    }

    private void React(VirtualTableScenario scn, String action, PhysicalCardImpl starship) {
        scn.LSUseCardAction(scn.GetLSCard("launching"), action);
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(starship))
            scn.LSChooseCard(starship);
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("endor"), starship);
        assertTrue(scn.IsParticipatingInBattle(starship));
    }

    @Test
    public void LaunchingTheAssaultMovesHomeOneAsReactToDeathStarTwoFalcon() {
        var scn = BattleAtEndor("falcon", "homeOne");
        React(scn, "Move Home One as 'react'", scn.GetLSCard("homeOne"));
    }

    @Test
    public void LaunchingTheAssaultMovesDeathStarTwoFalconAsReactToHomeOne() {
        var scn = BattleAtEndor("homeOne", "falcon");
        React(scn, "Move Falcon as 'react'", scn.GetLSCard("falcon"));
    }

    @Test
    public void LaunchingTheAssaultDoesNotReactToOrWithFalconWithoutDeathStarTwoIcon() {
        assertFalse(BattleAtEndor("oldFalcon", "homeOne").LSActionAvailable("Move Home One"));
        assertFalse(BattleAtEndor("homeOne", "oldFalcon").LSActionAvailable("Move Falcon"));
    }

    @Test
    public void LaunchingTheAssaultReactsToForceDrainOnlyOncePerGame() {
        var scn = GetPreparedScenario();
        //test1: opponent's Force drain where the Falcon is allows the 'react'
        //test2: once per game
        var launching = scn.GetLSCard("launching");
        var endor = scn.GetLSCard("endor");
        var sullust = scn.GetLSCard("sullust");
        var homeOne = scn.GetLSCard("homeOne");
        scn.MoveLocationToTable(sullust);
        scn.MoveCardsToLocation(endor, scn.GetLSCard("falcon"), scn.GetDSCard("destroyer"));
        scn.MoveCardsToLocation(sullust, homeOne);
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureLSForcePile(5);
        scn.DSForceDrainAt(endor);
        for (int i = 0; i < 4 && !scn.LSDecisionAvailable("Force drain initiated"); ++i)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(launching, "Move Home One as 'react'"); //test1
        if (scn.LSAnyDecisionsAvailable() && scn.LSHasCardChoiceAvailable(homeOne))
            scn.LSChooseCard(homeOne);
        scn.PassAllResponses();
        assertAtLocation(endor, homeOne);
        scn.MoveCardsToLocation(sullust, homeOne);
        scn.MoveCardsToLocation(endor, scn.GetLSCard("xwing"), scn.GetDSCard("destroyer2"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.EnsureLSForcePile(5);
        scn.SkipToPhase(Phase.BATTLE);
        InitiateBattleAtEndor(scn);
        assertFalse(scn.LSCardActionAvailable(launching)); //test2
    }
}
