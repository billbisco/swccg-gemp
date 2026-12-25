package com.gempukku.swccgo.cards.set208.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Corporal Delevar */
public class Card_208_004_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "208_4"); // Corporal Delevar
                    put("doctor", "3_1"); //  21B
                    put("luke", "1_19"); // Luke Skywalker
                    put("trooper", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void CorporalDelevarStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Corporal Delevar", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.REBEL);
            add(Icon.VIRTUAL_SET_8);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    @Test
    public void CorporalDelevarMayDeployTwoOneBeeHereOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToLSTurn();
        scn.LSActivateForceCheat(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("doctor"));
        scn.LSUseCardAction(scn.GetLSCard("card"), "Deploy 2-1B");
        scn.LSChooseCard(scn.GetLSCard("doctor"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetLSCard("doctor"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"), "Deploy 2-1B"));
    }

    private VirtualTableScenario GetTrooperHit(boolean present) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("stormtrooper"), scn.GetLSCard("trooper"));
        scn.MoveCardsToLocation(present ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("stormtrooper"), scn.GetDSCard("blaster"));
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("trooper"));
        while (!scn.GetLSCard("trooper").isHit())
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void CorporalDelevarMayOperateOnJustHitCharacterPresentWhichIsRestoredToNormal() {
        var scn = GetTrooperHit(true);
        while (!(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"))))
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSUseCardAction(scn.GetLSCard("card"), "Operate");
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("trooper").isHit());
        scn = GetTrooperHit(false);
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("trooper").isHit());
    }

    @Test
    public void CorporalDelevarMayOperateOnDisarmedCharacterPresent() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("luke"));
        scn.GetLSCard("luke").setDisarmed(true);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetLSCard("card"), "Disarmed");
        scn.LSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertFalse(scn.GetLSCard("luke").isDisarmed());
    }
}
