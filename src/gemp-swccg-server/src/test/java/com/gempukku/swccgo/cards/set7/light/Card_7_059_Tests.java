package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_059_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("down", "7_59");
                    put("attack", "2_42");
                    put("trench", "2_62");
                    put("xwing", "1_146");
                    put("luke", "1_19");
                    put("torpedoes", "1_158");
                }},
                new HashMap<>() {{
                    put("deathstar", "2_143");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("isd", "1_302");
                    put("fett", "5_91");
                    put("slave", "5_177");
                    put("dantooine", "1_282");
                    put("djas", "1_171");
                    put("tarkin", "1_179");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void DownWithTheEmperorStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("down").getBlueprint();

        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
    }

    @Test
    public void DownWithTheEmperorDeploysOnDeathStarSystemIfNoDarkJediIsOnTable() {
        var scn = GetScenario();
        //test1: free, on the Death Star only
        var down = scn.GetLSCard("down");
        var deathstar = scn.GetDSCard("deathstar");
        var trooper = scn.GetDSCard("trooper");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(site, trooper);
        scn.MoveCardsToLSHand(down);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(down);
        assertFalse(scn.LSHasCardChoiceAvailable(dantooine));
        scn.LSChooseCard(deathstar);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(deathstar, down));
        assertEquals(force, scn.GetLSForcePileCount()); //test1
    }

    @Test
    public void DownWithTheEmperorCannotDeployWithADarkJediOnTable() {
        var scn = GetScenario();
        var down = scn.GetLSCard("down");
        var deathstar = scn.GetDSCard("deathstar");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(deathstar);
        scn.MoveCardsToLocation(site, vader);
        scn.MoveCardsToLSHand(down);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSDeployAvailable(down));
    }

    /** Luke's Attack Run succeeds with the Effect on the Death Star. */
    private void AttackRunBlowsAwayDeathStar(VirtualTableScenario scn) {
        var down = scn.GetLSCard("down");
        var attack = scn.GetLSCard("attack");
        var trench = scn.GetLSCard("trench");
        var xwing = scn.GetLSCard("xwing");
        var luke = scn.GetLSCard("luke");
        var torpedoes = scn.GetLSCard("torpedoes");
        var deathstar = scn.GetDSCard("deathstar");
        scn.MoveLocationToTable(deathstar);
        scn.MoveLocationToTable(trench);
        scn.AttachCardsTo(deathstar, down);
        scn.AttachCardsTo(trench, attack);
        scn.MoveCardsToLocation(deathstar, xwing);
        scn.BoardAsPilot(xwing, luke);
        scn.AttachCardsTo(xwing, torpedoes);
        scn.SkipToLSTurn(Phase.MOVE);
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(attack, "Attempt to 'blow away' Death Star");
        scn.PassResponses("MOVING_AT_START_OF_ATTACK_RUN");
        scn.PassResponses("MOVED_AT_START_OF_ATTACK_RUN");
        scn.LSExpectDecision("provide cover");
        scn.LSPass();
        scn.DSExpectDecision("provide cover");
        scn.DSPass();
        scn.PassAllResponsesUntil("");
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSDecided("temp0");
        scn.PassAllResponses();
        assertTrue(deathstar.isBlownAway());
    }

    @Test
    public void DownWithTheEmperorRelocatesToOpponentsSideOfTableWhenDeathStarIsBlownAway() {
        var scn = GetScenario();
        var down = scn.GetLSCard("down");

        scn.StartGame();
        AttackRunBlowsAwayDeathStar(scn);
        assertInZone(Zone.SIDE_OF_TABLE, down);
        assertEquals(scn.DS, down.getZoneOwner());
    }

    @Test
    public void DownWithTheEmperorMakesImperialsAndImperialStarshipsDeployForEightMoreAndLoseImmunityToAttritionOnceRelocated() {
        var scn = GetScenario();
        //test1: not before the Death Star is 'blown away'
        //test2: Tarkin 4 + 8, a Star Destroyer 8 + 8; Boba Fett and Slave I are not Imperial
        //test3: Vader on table loses his immunity to attrition < 5, Djas Puhr keeps his
        var vader = scn.GetDSCard("vader");
        var isd = scn.GetDSCard("isd");
        var fett = scn.GetDSCard("fett");
        var slave = scn.GetDSCard("slave");
        var djas = scn.GetDSCard("djas");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var chasm = scn.GetLSStartingLocation();
        var q = scn.game().getModifiersQuerying();
        scn.MoveCardsToDSHand(tarkin, isd, fett, slave);
        scn.MoveCardsToLocation(chasm, vader, djas);
        int tarkinCost = scn.GetDeployCost(tarkin);
        int isdCost = scn.GetDeployCost(isd);
        int fettCost = scn.GetDeployCost(fett);
        int slaveCost = scn.GetDeployCost(slave);
        assertEquals(5, q.getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon); //test1
        AttackRunBlowsAwayDeathStar(scn);
        assertEquals(tarkinCost + 8, scn.GetDeployCost(tarkin));
        assertEquals(isdCost + 8, scn.GetDeployCost(isd));
        assertEquals(fettCost, scn.GetDeployCost(fett));
        assertEquals(slaveCost, scn.GetDeployCost(slave));
        assertEquals(0, q.getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon); //test3
        assertEquals(3, q.getImmunityToAttritionLessThan(scn.gameState(), djas), scn.epsilon);
    }

    @Test
    public void DownWithTheEmperorIsCanceledIfADarkJediIsDeployed() {
        var scn = GetScenario();
        //test1: not by Tarkin
        var down = scn.GetLSCard("down");
        var deathstar = scn.GetDSCard("deathstar");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");

        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(deathstar);
        scn.AttachCardsTo(deathstar, down);
        scn.MoveCardsToDSHand(tarkin, vader);
        scn.EnsureDSForcePile(12);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCardAndPassResponses(tarkin, site);
        assertTrue(scn.IsAttachedTo(deathstar, down)); //test1
        scn.LSPass();
        scn.DSDeployCardAndPassResponses(vader, site);
        assertInZone(Zone.LOST_PILE, down);
    }
}
