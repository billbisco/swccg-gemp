package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_6_138_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("leia", "1_17");
                    put("entrance", "6_82");
                    put("audience", "6_81");
                    put("north", "3_62");
                }},
                new HashMap<>() {{
                    put("bubo", "6_138");
                    put("dengar", "4_100");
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
    public void BuboStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("bubo").getBlueprint();

        assertEquals("Bubo", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getFerocity(), scn.epsilon);
        assertEquals(0, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.CREATURE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CREATURE);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BuboDeploysToPlanetSitesExceptHoth() {
        var scn = GetScenario();
        var north = scn.GetLSCard("north");
        var bubo = scn.GetDSCard("bubo");

        scn.StartGame();
        scn.MoveLocationToTable(north);
        scn.MoveCardsToDSHand(bubo);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.EnsureDSForcePile(3);
        scn.DSDeployCard(bubo);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation()));
        assertTrue(scn.DSHasCardChoiceNotAvailable(north));
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), bubo);
    }

    @Test
    public void BuboKeepsOpponentsCharactersPresentAtJabbasPalaceSiteFromUsingLandspeed() {
        //test1: Luke, with Bubo, may not move
        //test2: characters at the adjacent site may
        //test3: your own character may
        var scn = GetScenario();
        var entrance = scn.GetLSCard("entrance");
        var audience = scn.GetLSCard("audience");
        var bubo = scn.GetDSCard("bubo");
        var dengar = scn.GetDSCard("dengar");
        var trooper = scn.GetLSCard("trooper");
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveLocationToTable(entrance);
        scn.MoveLocationToTable(audience);
        assertTrue(scn.IsAdjacentTo(entrance, audience));
        scn.MoveCardsToLocation(audience, bubo, dengar);
        scn.MoveCardsToLocation(entrance, trooper, leia);
        scn.SkipToPhase(Phase.MOVE);
        assertTrue(scn.DSMoveAvailable(dengar)); //test3
        scn.SkipToLSTurn(Phase.MOVE);
        scn.EnsureLSForcePile(3);
        scn.MoveCardsToLocation(audience, luke);
        scn.LSMoveCard(trooper, audience); //test2
        scn.PassAllResponses();
        scn.DSPass();
        assertTrue(scn.LSMoveAvailable(leia)); //test2
        assertFalse(scn.LSMoveAvailable(luke)); //test1
    }

    @Test
    public void BuboDoesNotAttackYourCharacters() {
        var scn = GetScenario();
        var bubo = scn.GetDSCard("bubo");
        var dengar = scn.GetDSCard("dengar");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bubo, dengar);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPass();
        scn.LSPass();

        assertTrue(scn.AwaitingDSMovePhaseActions());
    }

    @Test
    public void BuboAttacksOpponentsCharacters() {
        var scn = GetScenario();
        var bubo = scn.GetDSCard("bubo");
        var dengar = scn.GetDSCard("dengar");
        var luke = scn.GetLSCard("luke");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), bubo, dengar, luke);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSPass();
        scn.LSPass();
        scn.PassResponses("ATTACK_TARGET_SELECTED");

        assertTrue(scn.gameState().isDuringAttack());
        assertTrue(scn.gameState().getAttackState().getCardsDefending().contains(luke));
        assertFalse(scn.gameState().getAttackState().getCardsDefending().contains(dengar));
    }
}
