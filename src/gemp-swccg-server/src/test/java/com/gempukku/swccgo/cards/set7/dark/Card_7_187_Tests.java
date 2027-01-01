package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_187_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lightlobot", "5_6");
                    put("lightlando", "5_5");
                }},
                new HashMap<>() {{
                    put("lobot", "7_187");
                    put("lando", "5_99");
                    put("casino", "7_269");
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
    public void LobotStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("lobot").getBlueprint();

        assertEquals("Lobot", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LOBOT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void LobotDeploysOnlyOnCloudCity() {
        var scn = GetScenario();
        var lobot = scn.GetDSCard("lobot");

        scn.StartGame();
        scn.MoveCardsToDSHand(lobot);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(lobot);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
    }

    @Test
    public void LobotPowerIsPlusTwoWhenPresentAtScompLink() {
        var scn = GetScenario();
        //test1: Chasm Walkway has a Scomp link
        //test2: Marketplace has none
        var lobot = scn.GetDSCard("lobot");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lobot);
        assertEquals(4, scn.GetPower(lobot)); //test1
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), lobot);
        assertEquals(2, scn.GetPower(lobot)); //test2
    }

    @Test
    public void LobotCanBeReplacedByOpponentWithLightSideLobotWhilePresentAtSite() {
        var scn = GetScenario();
        //test1: the Light Side Lobot takes his place
        //test2: the Dark Side Lobot goes to his owner's Lost Pile
        var lightlobot = scn.GetLSCard("lightlobot");
        var lobot = scn.GetDSCard("lobot");

        scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, lobot);
        scn.MoveCardsToLSHand(lightlobot);
        scn.EnsureLSForcePile(3);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(lightlobot, "Convert Lobot");
        scn.LSChooseCard(lobot);
        scn.PassAllResponses();
        assertAtLocation(site, lightlobot); //test1
        assertInZone(Zone.TOP_OF_LOST_PILE, lobot); //test2
    }

    @Test
    public void LobotCannotBeReplacedWhilePresentOnCloudCityWithYourLando() {
        var scn = GetScenario();
        //test1: neither Lobot nor Lando
        var lightlobot = scn.GetLSCard("lightlobot");
        var lightlando = scn.GetLSCard("lightlando");
        var lobot = scn.GetDSCard("lobot");
        var lando = scn.GetDSCard("lando");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lobot, lando);
        scn.MoveCardsToLSHand(lightlobot, lightlando);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.AwaitingLSDeployPhaseActions());
        assertFalse(scn.LSCardActionAvailable(lightlobot, "Convert")); //test1
        assertFalse(scn.LSCardActionAvailable(lightlando, "Convert"));
    }

    @Test
    public void LobotDoesNotPreventReplacementOfLandoAtAnotherSite() {
        var scn = GetScenario();
        var lightlobot = scn.GetLSCard("lightlobot");
        var lightlando = scn.GetLSCard("lightlando");
        var lobot = scn.GetDSCard("lobot");
        var lando = scn.GetDSCard("lando");
        var casino = scn.GetDSCard("casino");

        scn.StartGame();
        scn.MoveLocationToTable(casino);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lobot);
        scn.MoveCardsToLocation(casino, lando);
        scn.MoveCardsToLSHand(lightlobot, lightlando);
        scn.EnsureLSForcePile(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertTrue(scn.LSCardActionAvailable(lightlobot, "Convert"));
        assertTrue(scn.LSCardActionAvailable(lightlando, "Convert"));
    }
}
