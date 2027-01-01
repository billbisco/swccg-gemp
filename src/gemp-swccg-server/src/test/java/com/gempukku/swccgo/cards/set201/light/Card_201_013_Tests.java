package com.gempukku.swccgo.cards.set201.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Hear Me Baby, Hold Together (V) */
public class Card_201_013_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "201_13"); // Hear Me Baby, Hold Together
                    put("defense", "200_35"); // Anger, Fear, Aggression
                    put("shield", "13_50"); // Your Ship?
                    put("luke", "1_19"); // Luke Skywalker
                    put("rifle", "1_153"); // Blaster Rifle
                }},
                new HashMap<>() {{
                    put("overload", "1_263"); // Overload
                    put("ceasefire", "14_101"); // Cease Fire!
                    put("assault", "1_238"); // Counter Assault
                    put("vader", "1_168"); // Darth Vader
                    put("fire", "200_118"); // Defensive Fire
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void HearMeBabyHoldTogetherVStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Hear Me Baby, Hold Together", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void HearMeBabyHoldTogetherVUsedPlaysDefensiveShieldFromUnderStartingEffect() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToSideOfTable(scn.GetLSCard("defense"));
        scn.StackCardsFaceDownOn(scn.GetLSCard("defense"), scn.GetLSCard("shield"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(scn.GetLSCard("card"), "Play a Defensive Shield");
        scn.LSChooseCard(scn.GetLSCard("shield"));
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("shield"));
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void HearMeBabyHoldTogetherVUsedMakesOverloadDestinyOneHalf() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("overload"));
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(6);
        scn.DSPlayCard(scn.GetDSCard("overload"));
        scn.DSChooseCard(scn.GetLSCard("rifle"));
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Reset destiny to 1/2")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("card"), "Reset destiny to 1/2");
        scn.PassAllResponses();
        assertFalse(scn.IsAttachedTo(scn.GetLSCard("luke"), scn.GetLSCard("rifle"))); // 1/2 is less than the weapon's destiny number
    }

    @Test
    public void HearMeBabyHoldTogetherVLostCancelsCeaseFire() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("ceasefire"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("ceasefire"), "weapons");
        scn.PassAllResponsesUntil("Choose Force to lose");
        scn.DSPayRemainingForceLossFromReserveDeck();
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Cancel")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void HearMeBabyHoldTogetherVUsedCancelsCounterAssault() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("assault"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(1);
        scn.LSForceDrainAt(scn.GetDSStartingLocation());
        scn.DSPlayCard(scn.GetDSCard("assault"));
        for (int i = 0; i < 20 && !(scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(scn.GetLSCard("card"), "Cancel")); i++) scn.PlayerPass(scn.GetDecidingPlayer());
        scn.LSPlayCard(scn.GetLSCard("card"), "Cancel");
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("assault"));
    }
}
