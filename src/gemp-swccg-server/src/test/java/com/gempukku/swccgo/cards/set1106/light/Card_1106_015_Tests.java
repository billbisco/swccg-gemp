package com.gempukku.swccgo.cards.set1106.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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
import static org.junit.Assert.assertTrue;

public class Card_1106_015_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("lobot", "1106_15");
                    put("lando", "5_5");
                    put("boshek", "1_4");
                    put("construct", "5_13");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("bunker", "8_160");
                }},
                40, 40,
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
    public void LobotStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("lobot").getBlueprint();

        assertEquals("Lobot", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LOBOT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.ALIEN);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private int forceSpentDeployingLobot(VirtualTableScenario scn, PhysicalCardImpl site) {
        var lobot = scn.GetLSCard("lobot");

        scn.MoveCardsToLSHand(lobot);
        scn.LSActivateForceCheat(4);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCardAndPassResponses(lobot, site);
        assertAtLocation(site, lobot);
        return force - scn.GetLSForcePileCount();
    }

    private void opponentInitiatesBattleAtLobotsSite(VirtualTableScenario scn) {
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("lobot"), scn.GetDSCard("trooper"));
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("lando"), scn.GetLSCard("boshek"), scn.GetLSCard("luke"));
        scn.DSInitiateBattle(site);
    }


    @Test
    public void LobotDeploysFreeToCloudCity() {
        var scn = GetScenario();

        scn.StartGame();
        assertEquals(0, forceSpentDeployingLobot(scn, scn.GetLSStartingLocation()));
    }

    @Test
    public void LobotDeploysFreeToASiteWithAScompLinkElsewhere() {
        var scn = GetScenario();
        var bunker = scn.GetDSCard("bunker");

        scn.StartGame();
        scn.MoveLocationToTable(bunker);
        scn.MoveCardsToLocation(bunker, scn.GetLSCard("luke"));
        assertEquals(0, forceSpentDeployingLobot(scn, bunker));
    }

    @Test
    public void LobotDeploysForTwoToASiteWithoutAScompLinkElsewhere() {
        var scn = GetScenario();

        scn.StartGame();
        assertEquals(2, forceSpentDeployingLobot(scn, scn.GetDSStartingLocation()));
    }

    @Test
    public void LobotDeploysLandoFreeAsAReactWhenABattleIsInitiatedHere() {
        var scn = GetScenario();
        var lobot = scn.GetLSCard("lobot");
        var lando = scn.GetLSCard("lando");
        opponentInitiatesBattleAtLobotsSite(scn);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(lobot, "Deploy alien as a 'react' from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(2, scn.LSGetSelectableCount()); //the aliens, not Luke
        scn.LSChooseCard(lando);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(lando));
        assertEquals(force, scn.GetLSForcePileCount());
    }

    @Test
    public void LobotDeploysAnotherAlienAsAReactAtNormalCost() {
        var scn = GetScenario();
        var lobot = scn.GetLSCard("lobot");
        var boshek = scn.GetLSCard("boshek");
        opponentInitiatesBattleAtLobotsSite(scn);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(lobot, "Deploy alien as a 'react' from Reserve Deck");
        scn.PassAllResponses();
        scn.LSChooseCard(boshek);
        scn.PassAllResponses();
        assertTrue(scn.IsParticipatingInBattle(boshek));
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void LobotDeploysNoAlienWhenABattleIsInitiatedAtAnotherSite() {
        var scn = GetScenario();
        var lobot = scn.GetLSCard("lobot");
        var luke = scn.GetLSCard("luke");
        var trooper = scn.GetDSCard("trooper");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lobot);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper, luke);
        scn.LSActivateForceCheat(5);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
    }

    @Test
    public void LobotDeploysCyborgConstructOnHimselfFromReserveDeck() {
        var scn = GetScenario();
        var lobot = scn.GetLSCard("lobot");
        var construct = scn.GetLSCard("construct");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), lobot);
        scn.LSActivateForceCheat(5);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(construct);
        scn.LSUseCardAction(lobot, "Deploy Cyborg Construct from Reserve Deck");
        scn.PassAllResponses();
        scn.LSChooseCard(construct);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(lobot, construct));
    }
}
