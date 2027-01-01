package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_104_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("speeder", "3_69");
                }},
                new HashMap<>() {{
                    put("droid", "12_104");
                    put("droid2", "12_104");
                    put("tk", "1_194");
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
    public void DestroyerDroidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("droid").getBlueprint();

        assertEquals("Destroyer Droid", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.PERMANENT_WEAPON);
            add(Icon.PRESENCE);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.DESTROYER);
        }});
    }

    /** Destroyer Droid fires Twin Cannons at a Rebel Trooper (defense value 1) or a Snowspeeder (maneuver 4). */
    private VirtualTableScenario Fire(String target, int destiny) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"), scn.GetLSCard(target));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareDSDestiny(destiny);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("droid"));
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertEquals(force - 1, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void DestroyerDroidHitsCharacterOrVehicleAndMakesOpponentLoseOneForceWhenDestinyIsGreater() {
        for (String target : new String[]{"rebel", "speeder"}) {
            var scn = Fire(target, 5);
            assertTrue(scn.GetLSCard(target).isHit());
            scn.LSPayForceLossFromReserveDeck();
            scn.PassAllResponses();
            assertFalse(scn.AwaitingLSForceLossPayment());
            assertEquals(1, scn.GetLSLostPileCount());
        }
    }

    @Test
    public void DestroyerDroidMissesWhenDestinyEqualsDefenseValue() {
        var scn = Fire("speeder", 4);
        assertFalse(scn.GetLSCard("speeder").isHit());
        assertFalse(scn.AwaitingLSForceLossPayment());
    }

    @Test
    public void DestroyerDroidDrawsBattleDestinyOnlyWithAnotherDestroyerDroid() {
        for (String other : new String[]{"droid2", "tk"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"), scn.GetDSCard(other), scn.GetLSCard("rebel"));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(other.equals("droid2") ? 1 : 0, scn.GetDSBattleDestinyCount());
        }
    }
}
