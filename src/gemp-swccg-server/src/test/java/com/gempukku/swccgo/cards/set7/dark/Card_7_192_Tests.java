package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_7_192_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("niado", "7_192");
                    put("comlink", "1_201");
                    put("vader", "1_168");
                    put("rifle", "1_312");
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
    public void NiadoDuegadStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("niado").getBlueprint();

        assertEquals("Niado Duegad", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MERCENARY);
        }});
    }

    private void AddToPower(VirtualTableScenario scn, int amount) {
        var niado = scn.GetDSCard("niado");
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(niado, "Add to power");
        scn.DSDecided(amount);
        scn.PassAllResponses();
        assertEquals(force - amount, scn.GetDSForcePileCount());
    }

    @Test
    public void NiadoDuegadMayNotCarryDevice() {
        var scn = GetScenario();
        var niado = scn.GetDSCard("niado");
        var comlink = scn.GetDSCard("comlink");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), niado, vader);
        scn.MoveCardsToDSHand(comlink);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(comlink);
        assertTrue(scn.DSHasCardChoiceAvailable(vader));
        assertTrue(scn.DSHasCardChoiceNotAvailable(niado));
    }

    @Test
    public void NiadoDuegadMayNotCarryOrUseWeaponsOrUseDevices() {
        var scn = GetScenario();
        var niado = scn.GetDSCard("niado");
        var vader = scn.GetDSCard("vader");
        var rifle = scn.GetDSCard("rifle");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), niado, vader);
        var query = scn.game().getModifiersQuerying();
        assertTrue(query.prohibitedFromCarrying(scn.gameState(), niado, rifle));
        assertFalse(query.prohibitedFromCarrying(scn.gameState(), vader, rifle));
        assertEquals(0, query.numWeaponsAllowedToUse(scn.gameState(), niado, false));
        assertEquals(0, query.numDevicesAllowedToUse(scn.gameState(), niado, false));
        assertEquals(1, query.numDevicesAllowedToUse(scn.gameState(), vader, false));
    }

    @Test
    public void NiadoDuegadAddsTwiceForceUsedToPowerForRemainderOfTurnOncePerTurn() {
        var scn = GetScenario();
        //test1: 3 Force: power +6
        //test2: once per turn
        //test3: until end of turn
        var niado = scn.GetDSCard("niado");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), niado);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.CONTROL);
        AddToPower(scn, 3);
        assertEquals(8, scn.GetPower(niado)); //test1
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(niado)); //test2
        scn.SkipToLSTurn();
        assertEquals(2, scn.GetPower(niado)); //test3
    }

    @Test
    public void NiadoDuegadAddsTwoToPowerForOneForce() {
        var scn = GetScenario();
        var niado = scn.GetDSCard("niado");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), niado);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.CONTROL);
        AddToPower(scn, 1);
        assertEquals(4, scn.GetPower(niado));
    }

    @Test
    public void NiadoDuegadCannotUseMoreThanThreeForce() {
        var scn = GetScenario();
        //test1: five Force available: 1 to 3
        var niado = scn.GetDSCard("niado");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), niado);
        scn.DSActivateForceCheat(6);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(niado, "Add to power");
        assertEquals("1", scn.DSGetFirstADParam("min")); //test1
        assertEquals("3", scn.DSGetFirstADParam("max"));
    }

    @Test
    public void NiadoDuegadCannotAddToPowerWithoutForce() {
        var scn = GetScenario();
        var niado = scn.GetDSCard("niado");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), niado);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.AwaitingDSDeployPhaseActions());
        assertFalse(scn.DSCardActionAvailable(niado));
    }
}
