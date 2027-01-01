package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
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

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Blizzard 2 */
public class Card_200_139_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("generators", "3_61"); // Hoth: Main Power Generators (1st Marker)
                    put("cannon", "3_78"); // Planet Defender Ion Cannon
                }},
                new HashMap<>() {{
                    put("card", "200_139"); // Blizzard 2
                    put("trample", "3_138"); // Trample
                    put("barrage", "3_140"); // Walker Barrage
                    put("trooper", "1_194"); // Stormtrooper
                    put("hoth", "3_143"); // Hoth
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
    public void Blizzard2StatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Blizzard 2", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(8, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.PILOT);
            add(Icon.SCOMP_LINK);
            add(Icon.HOTH);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
    }

    @Test
    public void Blizzard2TakesTrampleOrWalkerBarrageIntoHandOncePerControlPhase() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var trample = scn.GetDSCard("trample");
        var barrage = scn.GetDSCard("barrage");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, card);
        assertEquals(2, scn.GetDSAbilityAtLocation(dsSite));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card), scn.epsilon);
        assertEquals(1, card.getBlueprint().getPilotCapacity());
        assertEquals(8, card.getBlueprint().getPassengerCapacity());
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(trample, barrage, trooper);
        scn.DSUseCardAction(card, "into hand");
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(barrage);
        scn.PassAllResponses();
        assertInHand(barrage);
        scn.LSPass();
        assertTrue(scn.AwaitingDSControlPhaseActions());
        assertFalse(scn.DSCardActionAvailable(card));
    }

    @Test
    public void Blizzard2AddsTwoToWalkerBarrageTotal() {
        var scn = GetScenario();
        var cannon = scn.GetLSCard("cannon");

        PlayWalkerBarrage(scn, 2);
        assertTrue(scn.GetLSLostPile().contains(cannon)); // 2 + 1 + 2 exceeds forfeit of 4
    }

    @Test
    public void Blizzard2WalkerBarrageStillFailsWhenTotalOnlyEqualsForfeit() {
        var scn = GetScenario();
        var generators = scn.GetLSCard("generators");
        var cannon = scn.GetLSCard("cannon");

        PlayWalkerBarrage(scn, 1);
        assertTrue(scn.IsAttachedTo(generators, cannon));
    }

    private void PlayWalkerBarrage(VirtualTableScenario scn, int destiny) {
        var generators = scn.GetLSCard("generators");
        var cannon = scn.GetLSCard("cannon");
        var barrage = scn.GetDSCard("barrage");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(generators);
        scn.MoveCardsToLocation(generators, scn.GetDSCard("card"));
        scn.AttachCardsTo(generators, cannon);
        scn.MoveCardsToDSHand(barrage);
        scn.SkipToPhase(Phase.CONTROL);
        scn.PrepareDSDestiny(destiny);
        scn.DSPlayCard(barrage);
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.DSChooseCard(cannon);
        scn.PassAllResponses();
    }
}
