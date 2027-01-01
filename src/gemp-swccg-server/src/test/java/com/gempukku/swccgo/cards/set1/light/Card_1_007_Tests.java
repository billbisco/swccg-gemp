package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Dice Ibegon */
public class Card_1_007_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "1_7"); // Dice Ibegon
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("blaster", "1_317"); // Imperial Blaster
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void DiceIbegonStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Dice Ibegon", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        assertEquals(Species.FLORN_LAMPROID, card.getSpecies());
    }

    private VirtualTableScenario GetFired(boolean present, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(present ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation(), scn.GetLSCard("card"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.EnsureLSForcePile(3);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(destiny);
        scn.PrepareDSDestiny(0);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("luke"));
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSActionAvailable("stinger")) && !scn.AwaitingLSWeaponsSegmentActions(); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        return scn;
    }

    @Test
    public void DiceIbegonHitsCharacterThatJustFiredWeaponIfDestinyEqualsItsAbility() {
        var scn = GetFired(true, 1);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetLSCard("card"), "stinger");
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.GetDSCard("trooper").isHit());
        assertEquals(force - 1, scn.GetLSForcePileCount());
        scn = GetFired(true, 2);
        scn.LSUseCardAction(scn.GetLSCard("card"), "stinger");
        scn.LSChooseCard(scn.GetDSCard("trooper"));
        scn.PassAllResponses();
        assertFalse(scn.GetDSCard("trooper").isHit());
    }

    @Test
    public void DiceIbegonMustBePresentWhereWeaponWasFired() {
        var scn = GetFired(false, 1);
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card")));
    }
}
