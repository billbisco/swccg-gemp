package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Droideka (Virtual Block 9) */
public class Card_601_183_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("speeder", "3_69"); // Snowspeeder
                }},
                new HashMap<>() {{
                    put("card", "601_183"); // Droideka
                    put("other", "12_104"); // Destroyer Droid
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DroidekaBlock9StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Droideka", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.EPISODE_I);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.PRESENCE);
            add(Icon.SEPARATIST);
            add(Icon.LEGACY_BLOCK_9);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.DESTROYER);
        }});
    }
    private VirtualTableScenario GetFired(PhysicalCardImpl target, VirtualTableScenario scn, int destiny) {
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), target);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(target);
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void DroidekaBlock9HitsCharacterWhenDestinyExceedsDefenseValueAndMayActivateOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        int force = scn.GetDSForcePileCount();
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("card"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("luke").isHit());
        scn.DSChooseYes();
        scn.PassAllResponses();
        assertEquals(force + 1, scn.GetDSForcePileCount());
    }

    @Test
    public void DroidekaBlock9DoesNotAddToDestinyAgainstCharacter() {
        var scn = GetScenario();
        GetFired(scn.GetLSCard("luke"), scn, 4);
        assertFalse(scn.GetLSCard("luke").isHit());
    }

    @Test
    public void DroidekaBlock9AddsTwoAgainstVehicle() {
        var scn = GetScenario();
        GetFired(scn.GetLSCard("speeder"), scn, 3);
        assertTrue(scn.GetLSCard("speeder").isHit());
    }

    @Test
    public void DroidekaBlock9AddsTwoOnlyAgainstVehicle() {
        var scn = GetScenario();
        GetFired(scn.GetLSCard("speeder"), scn, 2);
        assertFalse(scn.GetLSCard("speeder").isHit());
    }

    @Test
    public void DroidekaBlock9AddsOneBattleDestinyWithAnotherPresenceDroidAtSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"), scn.GetDSCard("other"), scn.GetLSCard("luke"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }
}
