package com.gempukku.swccgo.cards.set5.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Lieutenant Cecius */
public class Card_5_100_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("falcon", "1_143"); // Millennium Falcon
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("holo", "4_161"); // Executor: Holotheatre
                    put("besieged", "2_117"); // Besieged
                    put("stun", "1_268"); // Set For Stun
                    put("vcsd", "2_155"); // Victory-Class Star Destroyer
                    put("launchbay", "4_165"); // Star Destroyer: Launch Bay
                    put("tractor", "2_115"); // Tractor Beam
                    put("card", "5_100"); // Lieutenant Cecius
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
    public void LieutenantCeciusStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Lieutenant Cecius", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.IMPERIAL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }
    @Test
    public void LieutenantCeciusDeploysFreeToExecutorSiteOnly() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("holo"));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("card"));
        scn.DSChooseCard(scn.GetDSCard("holo"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("holo"), scn.GetDSCard("card"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    @Test
    public void LieutenantCeciusTakesBesiegedOrSetForStunIntoHandForOneForceOncePerControlPhase() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetDSCard("besieged"), scn.GetDSCard("stun"), scn.GetDSCard("tractor"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Take card into hand");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard("stun"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("stun"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card"), "Take card into hand"));
    }

    @Test
    public void LieutenantCeciusIsPowerPlusThreeWhenParticipatingInBesiegedBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vcsd"), scn.GetLSCard("falcon"));
        scn.BoardAsPassenger(scn.GetLSCard("falcon"), scn.GetLSCard("han"));
        scn.AttachCardsTo(scn.GetDSCard("vcsd"), scn.GetDSCard("tractor"));
        scn.MoveCardsToDSHand(scn.GetDSCard("launchbay"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("launchbay"));
        scn.PassAllResponses();
        scn.gameState().captureStarship(scn.game(), scn.GetLSCard("falcon"), scn.GetDSCard("launchbay"));
        scn.MoveCardsToLocation(scn.GetDSCard("launchbay"), scn.GetDSCard("card"));
        scn.AttachCardsTo(scn.GetLSCard("falcon"), scn.GetDSCard("besieged"));
        assertEquals(1, scn.GetPower(scn.GetDSCard("card")));
        scn.SkipToPhase(Phase.BATTLE);
        scn.EnsureDSForcePile(2);
        scn.DSUseCardAction(scn.GetDSCard("besieged"), "Initiate Besieged battle");
        scn.DSChooseCards(scn.GetDSCard("card"));
        scn.PassForceUseResponses();
        scn.PassBattleStartResponses();
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("card")));
        assertEquals(4, scn.GetPower(scn.GetDSCard("card")));
    }
}
