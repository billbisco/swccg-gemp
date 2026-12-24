package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_308_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("awing", "9_62");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("defender", "7_308");
                    put("boosted", "1_313");
                    put("ion", "1_318");
                    put("destroyer", "1_302");
                    put("kessel", "1_288");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void TIEDefenderMarkIStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("defender").getBlueprint();

        assertEquals("TIE Defender Mark I", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getManeuver(), scn.epsilon);
        assertEquals(2, card.getHyperspeed(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.TIE_DEFENDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.SPECIAL_EDITION);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TIEDefenderMarkIHasPermanentPilotWithAbilityOfOne() {
        var scn = GetScenario();
        var defender = scn.GetDSCard("defender");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), defender);
        assertEquals(1, scn.GetDSAbilityAtLocation(scn.GetDSStartingLocation()));
    }

    @Test
    public void TIEDefenderMarkIPowerIsTwoLessWhileOpponentHasStarfighterPresentWithHigherManeuver() {
        var scn = GetScenario();
        //test1: equal maneuver changes nothing
        //test2: higher maneuver: power -2, once only
        var awing = scn.GetLSCard("awing");
        var xwing = scn.GetLSCard("xwing");
        var defender = scn.GetDSCard("defender");

        scn.StartGame();
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(system, defender, xwing);
        assertEquals(4, scn.GetManeuver(xwing));
        assertEquals(3, scn.GetPower(defender)); //test1
        scn.MoveCardsToLocation(system, awing);
        assertEquals(5, scn.GetManeuver(awing));
        assertEquals(1, scn.GetPower(defender)); //test2
    }

    @Test
    public void TIEDefenderMarkIPowerIsNotReducedByStarfighterAtAnotherSystem() {
        var scn = GetScenario();
        var awing = scn.GetLSCard("awing");
        var defender = scn.GetDSCard("defender");
        var kessel = scn.GetDSCard("kessel");

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), defender);
        scn.MoveCardsToLocation(kessel, awing);
        assertEquals(3, scn.GetPower(defender));
    }

    @Test
    public void TIEDefenderMarkIMayHaveStarfighterCannonDeployedAboardAndFireIt() {
        var scn = GetScenario();
        //test1: Boosted TIE Cannon, which names another starfighter, may deploy aboard
        //test2: and may be fired
        var awing = scn.GetLSCard("awing");
        var defender = scn.GetDSCard("defender");
        var boosted = scn.GetDSCard("boosted");

        scn.StartGame();
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(system, defender, awing);
        scn.MoveCardsToDSHand(boosted);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(boosted);
        scn.DSChooseCard(defender);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(defender, boosted)); //test1
        scn.DSStartBattleAndSkipToWeaponsSegment(system);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(boosted);
        scn.DSChooseCard(awing);
        scn.PassAllResponses();
        assertTrue(awing.isHit()); //test2
    }

    @Test
    public void TIEDefenderMarkIMayNotHaveCapitalStarshipCannonDeployedAboard() {
        var scn = GetScenario();
        var defender = scn.GetDSCard("defender");
        var ion = scn.GetDSCard("ion");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), defender, destroyer);
        scn.MoveCardsToDSHand(ion);
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(ion);
        assertTrue(scn.DSHasCardChoiceAvailable(destroyer));
        assertFalse(scn.DSHasCardChoiceAvailable(defender));
    }

    @Test
    public void TIEDefenderMarkIMayDeployAsReact() {
        var scn = GetScenario();
        //test1: it joins the battle and its deploy cost is paid
        var xwing = scn.GetLSCard("xwing");
        var defender = scn.GetDSCard("defender");
        var destroyer = scn.GetDSCard("destroyer");

        scn.StartGame();
        var system = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(system, destroyer, xwing);
        scn.MoveCardsToDSHand(defender);
        scn.EnsureDSForcePile(5);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSUseCardAction(system, "Initiate battle");
        scn.PassForceUseResponses();
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(defender, "react");
        scn.DSChooseCard(system);
        scn.PassAllResponses();
        assertAtLocation(system, defender); //test1
        assertTrue(scn.IsParticipatingInBattle(defender));
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }
}
